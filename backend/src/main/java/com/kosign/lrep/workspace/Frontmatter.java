package com.kosign.lrep.workspace;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal, strict YAML-frontmatter reader/writer for decision and job docs. Supported values: strings (bare or
 * quoted), numbers, true/false, null, and inline lists [a, b]. Anything else is reported as an error rather than
 * guessed.
 *
 * <p>A 1:1 port of lrep-web lrep/lib/frontmatter.mjs:1-76, so that documents written by the renewal are byte-identical
 * to those written by the legacy (decision D / AMB-006). JavaScript's whitespace class and number formatting are
 * reproduced where Java's differ.
 */
public final class Frontmatter {

    /** JavaScript's {@code \s}: Java's is ASCII-only. */
    private static final String JS_WS = "[\\t\\n\\x0B\\f\\r \\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF]";

    // source: frontmatter.mjs:10 — JS ^ and $ without the m flag are \A and \z
    private static final Pattern BLOCK = Pattern.compile("\\A---\\r?\\n([\\s\\S]*?)\\r?\\n---\\r?\\n?([\\s\\S]*)\\z");
    private static final Pattern LINE_SPLIT = Pattern.compile("\\r?\\n");
    // source: frontmatter.mjs:16
    private static final Pattern COMMENT = Pattern.compile(JS_WS + "+#.*$");
    // source: frontmatter.mjs:18
    private static final Pattern KEY_VALUE = Pattern.compile("^([A-Za-z_][\\w-]*)" + JS_WS + "*:" + JS_WS + "*(.*)$");
    private static final Pattern NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?$");
    private static final Pattern DOUBLE_QUOTED = Pattern.compile("^\".*\"$");
    private static final Pattern SINGLE_QUOTED = Pattern.compile("^'.*'$");
    private static final Pattern LIST = Pattern.compile("^\\[.*\\]$");
    // source: frontmatter.mjs:60
    private static final Pattern BARE = Pattern.compile("^[\\w./@:-][\\w ./@:()-]*$");
    private static final Pattern RESERVED = Pattern.compile("^(true|false|null|-?\\d+(\\.\\d+)?)$");

    private static final double MAX_SAFE_INTEGER = 9007199254740991d;

    /** The parsed document. {@code data} keeps the key order of the file. */
    public record Document(Map<String, Object> data, String body, List<String> errors) {
        public Document {
            data = Collections.unmodifiableMap(new LinkedHashMap<>(data));
            errors = List.copyOf(errors);
        }
    }

    private Frontmatter() {
    }

    /** source: frontmatter.mjs:9-23. */
    public static Document parse(String text) {
        Matcher m = BLOCK.matcher(text);
        if (!m.matches()) {
            return new Document(Map.of(), text, List.of("missing frontmatter block (--- ... ---)"));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        String[] lines = LINE_SPLIT.split(m.group(1), -1);
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i];
            String line = COMMENT.matcher(raw).replaceFirst("");
            if (jsTrim(line).isEmpty()) {
                continue;
            }
            Matcher kv = KEY_VALUE.matcher(line);
            if (!kv.matches()) {
                errors.add("line " + (i + 2) + ": cannot parse \"" + jsTrim(raw) + "\"");
                continue;
            }
            data.put(kv.group(1), parseValue(jsTrim(kv.group(2))));
        }
        return new Document(data, m.group(2), errors);
    }

    /** source: frontmatter.mjs:65-68. */
    public static String stringify(Map<String, ?> data, String body) {
        StringBuilder lines = new StringBuilder();
        boolean first = true;
        for (Map.Entry<String, ?> e : data.entrySet()) {
            if (!first) {
                lines.append('\n');
            }
            first = false;
            lines.append(e.getKey()).append(": ").append(fmt(e.getValue()));
        }
        return "---\n" + lines + "\n---\n" + (body.startsWith("\n") ? body : "\n" + body);
    }

    /** Replace one key, keeping the body untouched. source: frontmatter.mjs:71-76. */
    public static String setKey(String text, String key, Object value) {
        Document d = parse(text);
        if (!d.errors().isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", d.errors()));
        }
        Map<String, Object> data = new LinkedHashMap<>(d.data());
        data.put(key, value);
        return stringify(data, d.body());
    }

    /** source: frontmatter.mjs:26-39. */
    static Object parseValue(String v) {
        if (v.isEmpty() || "~".equals(v) || "null".equals(v)) {
            return null;
        }
        if ("true".equals(v)) {
            return Boolean.TRUE;
        }
        if ("false".equals(v)) {
            return Boolean.FALSE;
        }
        if (NUMBER.matcher(v).matches()) {
            return jsNumber(new BigDecimal(v));
        }
        if (DOUBLE_QUOTED.matcher(v).matches()) {
            return JsJson.parseString(v);
        }
        if (SINGLE_QUOTED.matcher(v).matches()) {
            return v.substring(1, v.length() - 1).replace("''", "'");
        }
        if (LIST.matcher(v).matches()) {
            String inner = jsTrim(v.substring(1, v.length() - 1));
            if (inner.isEmpty()) {
                return List.of();
            }
            List<Object> out = new ArrayList<>();
            for (String x : splitList(inner)) {
                out.add(parseValue(jsTrim(x)));
            }
            return Collections.unmodifiableList(out);
        }
        return v;
    }

    /** A JavaScript number: a Long when it is a safe integer, otherwise a Double. */
    private static Number jsNumber(BigDecimal d) {
        double dv = d.doubleValue();
        if (dv == Math.rint(dv) && Math.abs(dv) <= MAX_SAFE_INTEGER) {
            return (long) dv;
        }
        return dv;
    }

    /** Split on commas not inside quotes. source: frontmatter.mjs:42-54. */
    static List<String> splitList(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        char q = 0;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (q != 0) {
                cur.append(ch);
                if (ch == q) {
                    q = 0;
                }
                continue;
            }
            if (ch == '"' || ch == '\'') {
                q = ch;
                cur.append(ch);
                continue;
            }
            if (ch == ',') {
                out.add(cur.toString());
                cur.setLength(0);
                continue;
            }
            cur.append(ch);
        }
        if (!jsTrim(cur.toString()).isEmpty()) {
            out.add(cur.toString());
        }
        return out;
    }

    /** source: frontmatter.mjs:57-62. */
    static String fmt(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof List<?> list) {
            StringBuilder b = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    b.append(", ");
                }
                b.append(fmt(list.get(i)));
            }
            return b.append(']').toString();
        }
        if (v instanceof String s) {
            boolean bare = BARE.matcher(s).matches() && !RESERVED.matcher(s).matches() && !s.contains(": ");
            return bare ? s : JsJson.quote(s);
        }
        if (v instanceof Number n) {
            return JsJson.numberToString(n);
        }
        if (v instanceof Map<?, ?>) {
            return "[object Object]";
        }
        return String.valueOf(v);
    }

    /** JavaScript's {@code String.prototype.trim}. */
    static String jsTrim(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && isJsSpace(s.charAt(start))) {
            start++;
        }
        while (end > start && isJsSpace(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(start, end);
    }

    private static boolean isJsSpace(char c) {
        return c == '\t' || c == '\n' || c == 0x0B || c == '\f' || c == '\r' || c == ' ' || c == 0x00A0
                || c == 0x1680 || c >= 0x2000 && c <= 0x200A || c == 0x2028 || c == 0x2029 || c == 0x202F
                || c == 0x205F || c == 0x3000 || c == 0xFEFF;
    }
}
