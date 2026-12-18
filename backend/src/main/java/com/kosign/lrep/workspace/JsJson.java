package com.kosign.lrep.workspace;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.JsonGeneratorDelegate;
import com.fasterxml.jackson.core.util.Separators;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * JSON written exactly as JavaScript writes it, so workspace files stay byte-identical to lrep-web's (decision D /
 * AMB-006): {@code JSON.stringify(v)} for JSONL lines and {@code JSON.stringify(v, null, 2)} for JSON files
 * (source: lrep-web lrep/lib/fsutil.mjs:63, lrep/lib/history.mjs:43).
 */
public final class JsJson {

    private static final ObjectMapper MAPPER = createMapper();
    private static final ObjectWriter COMPACT = MAPPER.writer();
    private static final ObjectWriter PRETTY = MAPPER.writer(prettyPrinter());

    private JsJson() {
    }

    /** The mapper the workspace store reads and writes with. */
    public static ObjectMapper mapper() {
        return MAPPER;
    }

    /** {@code JSON.stringify(value)}. */
    public static String stringify(Object value) throws IOException {
        return COMPACT.writeValueAsString(value);
    }

    /** {@code JSON.stringify(value, null, 2)}. */
    public static String stringifyPretty(Object value) throws IOException {
        return PRETTY.writeValueAsString(value);
    }

    private static ObjectMapper createMapper() {
        JsonFactory factory = JsonFactory.builder()
                .addDecorator((f, gen) -> new JsNumberGenerator(gen))
                .build();
        return new ObjectMapper(factory)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    /** Two-space indent, {@code "key": value}, {@code []} and {@code {}} when empty, LF line ends on every OS. */
    private static DefaultPrettyPrinter prettyPrinter() {
        DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
        Separators separators = Separators.createDefaultInstance()
                .withObjectFieldValueSpacing(Separators.Spacing.AFTER)
                .withObjectEmptySeparator("")
                .withArrayEmptySeparator("");
        return new DefaultPrettyPrinter(separators)
                .withObjectIndenter(indenter)
                .withArrayIndenter(indenter);
    }

    /** Doubles as JavaScript prints them (2.0 is {@code 2}); NaN and infinities become {@code null}. */
    private static final class JsNumberGenerator extends JsonGeneratorDelegate {

        JsNumberGenerator(JsonGenerator d) {
            super(d, false);
        }

        @Override
        public void writeNumber(double v) throws IOException {
            if (Double.isFinite(v)) {
                delegate.writeNumber(numberToString(v));
            } else {
                delegate.writeNull();
            }
        }

        @Override
        public void writeNumber(float v) throws IOException {
            writeNumber(Double.parseDouble(Float.toString(v)));
        }
    }

    /** JavaScript's {@code String(number)}. */
    public static String numberToString(Number n) {
        if (n instanceof Double || n instanceof Float || n instanceof BigDecimal) {
            return doubleToString(n.doubleValue());
        }
        return n.toString();
    }

    static String doubleToString(double d) {
        if (Double.isNaN(d)) {
            return "NaN";
        }
        if (Double.isInfinite(d)) {
            return d > 0 ? "Infinity" : "-Infinity";
        }
        if (d == 0) {
            return "0";
        }
        String shortest = Double.toString(d); // shortest round-trip digits (JDK 19+)
        BigDecimal exact = new BigDecimal(shortest);
        double abs = Math.abs(d);
        if (abs >= 1e-6 && abs < 1e21) {
            return exact.stripTrailingZeros().toPlainString();
        }
        BigDecimal unscaled = exact.stripTrailingZeros();
        String digits = unscaled.unscaledValue().abs().toString();
        int exponent = digits.length() - 1 - unscaled.scale();
        String mantissa = digits.length() == 1 ? digits : digits.charAt(0) + "." + digits.substring(1);
        return (d < 0 ? "-" : "") + mantissa + "e" + (exponent >= 0 ? "+" : "-") + Math.abs(exponent);
    }

    /** {@code JSON.parse} of a quoted string; invalid input throws, as in JavaScript. */
    public static String parseString(String quoted) {
        try {
            return MAPPER.readValue(quoted, String.class);
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid quoted string in frontmatter.");
        }
    }

    /** {@code JSON.stringify(string)}: lower-case {@code \\u} escapes, lone surrogates escaped. */
    public static String quote(String s) {
        StringBuilder b = new StringBuilder(s.length() + 2).append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\b' -> b.append("\\b");
                case '\f' -> b.append("\\f");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (c < 0x20) {
                        b.append(String.format("\\u%04x", (int) c));
                    } else if (Character.isHighSurrogate(c) && i + 1 < s.length()
                            && Character.isLowSurrogate(s.charAt(i + 1))) {
                        b.append(c).append(s.charAt(++i));
                    } else if (Character.isSurrogate(c)) {
                        b.append(String.format("\\u%04x", (int) c));
                    } else {
                        b.append(c);
                    }
                }
            }
        }
        return b.append('"').toString();
    }
}
