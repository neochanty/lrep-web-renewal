package com.kosign.lrep.workspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The port of lrep-web lrep/lib/frontmatter.mjs; the first three tests are lrep/test/frontmatter.test.mjs:5-20. */
class FrontmatterTest {

    @Test
    void parsesScalarsBooleansNullAndInlineLists() {
        Frontmatter.Document d = Frontmatter.parse(
                "---\nid: DEC-001\nblocking: true\nresolved: null\naffects: [JOB-002, \"a, b\"]\nn: 3 # comment\n---\nbody");
        assertThat(d.errors()).isEmpty();
        assertThat(d.data()).containsExactly(
                Map.entry("id", "DEC-001"), Map.entry("blocking", true), entry("resolved", null),
                Map.entry("affects", List.of("JOB-002", "a, b")), Map.entry("n", 3L));
        assertThat(d.body()).isEqualTo("body");
    }

    @Test
    void reportsWhatItCannotParseInsteadOfGuessing() {
        assertThat(Frontmatter.parse("no frontmatter").errors().get(0)).contains("missing");
        assertThat(Frontmatter.parse("no frontmatter").body()).isEqualTo("no frontmatter");
        assertThat(Frontmatter.parse("---\n- item\n---\n").errors()).containsExactly("line 2: cannot parse \"- item\"");
    }

    @Test
    void roundTripsAndEditsOneKeyWithoutTouchingTheBody() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", "JOB-001");
        data.put("title", "Customer: list & search");
        data.put("status", "discovered");
        data.put("routes", List.of("GET /customer/list"));
        String text = Frontmatter.stringify(data, "\n## Body\n");

        assertThat(text).isEqualTo("---\nid: JOB-001\ntitle: \"Customer: list & search\"\nstatus: discovered\n"
                + "routes: [GET /customer/list]\n---\n\n## Body\n");

        String edited = Frontmatter.setKey(text, "status", "specified");
        Frontmatter.Document d = Frontmatter.parse(edited);
        assertThat(d.data()).containsEntry("title", "Customer: list & search").containsEntry("status", "specified")
                .containsEntry("routes", List.of("GET /customer/list"));
        assertThat(d.body()).isEqualTo("\n## Body\n");
    }

    @Test
    void valuesParseAsJavaScriptWould() {
        assertThat(Frontmatter.parseValue("")).isNull();
        assertThat(Frontmatter.parseValue("~")).isNull();
        assertThat(Frontmatter.parseValue("false")).isEqualTo(false);
        assertThat(Frontmatter.parseValue("-12")).isEqualTo(-12L);
        assertThat(Frontmatter.parseValue("007")).isEqualTo(7L);
        assertThat(Frontmatter.parseValue("1.0")).isEqualTo(1L);
        assertThat(Frontmatter.parseValue("1.5")).isEqualTo(1.5d);
        assertThat(Frontmatter.parseValue("99999999999999999")).isEqualTo(1.0e17d);
        assertThat(Frontmatter.parseValue("\"a \\\"b\\\" \\u00e9\"")).isEqualTo("a \"b\" é");
        assertThat(Frontmatter.parseValue("'it''s'")).isEqualTo("it's");
        assertThat(Frontmatter.parseValue("[]")).isEqualTo(List.of());
        assertThat(Frontmatter.parseValue("[ ]")).isEqualTo(List.of());
        assertThat(Frontmatter.parseValue("[1, true, 'x,y', , null]")).isEqualTo(Arrays.asList(1L, true, "x,y", null, null));
        assertThat(Frontmatter.parseValue("plain text")).isEqualTo("plain text");
        assertThatThrownBy(() -> Frontmatter.parseValue("\"a\"b\"")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void crlfCommentsAndUnicodeSpaces() {
        Frontmatter.Document d = Frontmatter.parse("---\r\nowner:\u00A0Kim # who\r\n\r\ntags: [a,b]\t# x\r\n---\r\nbody\r\n");
        assertThat(d.errors()).isEmpty();
        assertThat(d.data()).containsEntry("owner", "Kim").containsEntry("tags", List.of("a", "b"));
        assertThat(d.body()).isEqualTo("body\r\n");
    }

    @Test
    void emptyFrontmatterRoundTrips() {
        String text = Frontmatter.stringify(Map.of(), "body");
        assertThat(text).isEqualTo("---\n\n---\n\nbody");
        Frontmatter.Document d = Frontmatter.parse(text);
        assertThat(d.errors()).isEmpty();
        assertThat(d.data()).isEmpty();
        assertThat(d.body()).isEqualTo("\nbody");
    }

    @Test
    void valuesFormatAsTheLegacyWrites() {
        assertThat(Frontmatter.fmt(null)).isEmpty();
        assertThat(Frontmatter.fmt("DEC-001")).isEqualTo("DEC-001");
        assertThat(Frontmatter.fmt("a b (c)")).isEqualTo("a b (c)");
        assertThat(Frontmatter.fmt("true")).isEqualTo("\"true\"");
        assertThat(Frontmatter.fmt("12")).isEqualTo("\"12\"");
        assertThat(Frontmatter.fmt("a: b")).isEqualTo("\"a: b\"");
        assertThat(Frontmatter.fmt(" lead")).isEqualTo("\" lead\"");
        assertThat(Frontmatter.fmt("한글")).isEqualTo("\"한글\"");
        assertThat(Frontmatter.fmt("")).isEqualTo("\"\"");
        assertThat(Frontmatter.fmt(true)).isEqualTo("true");
        assertThat(Frontmatter.fmt(3L)).isEqualTo("3");
        assertThat(Frontmatter.fmt(2.0d)).isEqualTo("2");
        assertThat(Frontmatter.fmt(0.5d)).isEqualTo("0.5");
        assertThat(Frontmatter.fmt(List.of("a", 1L, List.of()))).isEqualTo("[a, 1, []]");
        assertThat(Frontmatter.fmt(Map.of("k", "v"))).isEqualTo("[object Object]");
    }

    @Test
    void setKeyRefusesABrokenDocument() {
        assertThatThrownBy(() -> Frontmatter.setKey("no frontmatter", "k", "v"))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("missing");
    }

    @Test
    void jsTrimUsesJavaScriptWhitespace() {
        assertThat(Frontmatter.jsTrim("\uFEFF\u3000 x \u2028")).isEqualTo("x");
        assertThat(Frontmatter.jsTrim("   ")).isEmpty();
    }

    private static Map.Entry<String, Object> entry(String k, Object v) {
        return new java.util.AbstractMap.SimpleEntry<>(k, v);
    }
}
