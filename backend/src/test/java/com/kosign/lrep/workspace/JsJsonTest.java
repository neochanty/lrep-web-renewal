package com.kosign.lrep.workspace;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Output compared with what Node prints for the same value (JSON.stringify / String(n)). */
class JsJsonTest {

    @Test
    void prettyMatchesJsonStringifyWithTwoSpaces() throws Exception {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("name", "x");
        v.put("n", 2.0d);
        v.put("list", List.of(1, "a"));
        v.put("empty", List.of());
        v.put("obj", Map.of());
        v.put("nested", Map.of("k", true));
        v.put("none", null);
        // node -e 'console.log(JSON.stringify({name:"x",n:2,list:[1,"a"],empty:[],obj:{},nested:{k:true},none:null},null,2))'
        assertThat(JsJson.stringifyPretty(v)).isEqualTo("""
                {
                  "name": "x",
                  "n": 2,
                  "list": [
                    1,
                    "a"
                  ],
                  "empty": [],
                  "obj": {},
                  "nested": {
                    "k": true
                  },
                  "none": null
                }""");
    }

    @Test
    void compactMatchesJsonStringify() throws Exception {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("at", "2026-12-18T00:00:00.000Z");
        v.put("f", 1.5f);
        v.put("nan", Double.NaN);
        v.put("text", "é\"\n");
        assertThat(JsJson.stringify(v)).isEqualTo("{\"at\":\"2026-12-18T00:00:00.000Z\",\"f\":1.5,\"nan\":null,\"text\":\"é\\\"\\n\"}");
    }

    @Test
    void numbersPrintAsJavaScriptPrintsThem() {
        assertThat(JsJson.numberToString(3L)).isEqualTo("3");
        assertThat(JsJson.numberToString(3)).isEqualTo("3");
        assertThat(JsJson.numberToString(2.0d)).isEqualTo("2");
        assertThat(JsJson.numberToString(-0.0d)).isEqualTo("0");
        assertThat(JsJson.numberToString(0.1d)).isEqualTo("0.1");
        assertThat(JsJson.numberToString(1.5f)).isEqualTo("1.5");
        assertThat(JsJson.numberToString(new BigDecimal("2.50"))).isEqualTo("2.5");
        assertThat(JsJson.numberToString(123456789012.5d)).isEqualTo("123456789012.5");
        assertThat(JsJson.numberToString(1e21d)).isEqualTo("1e+21");
        assertThat(JsJson.numberToString(1.5e-7d)).isEqualTo("1.5e-7");
        assertThat(JsJson.numberToString(-2e-7d)).isEqualTo("-2e-7");
        assertThat(JsJson.numberToString(Double.NaN)).isEqualTo("NaN");
        assertThat(JsJson.numberToString(Double.POSITIVE_INFINITY)).isEqualTo("Infinity");
        assertThat(JsJson.numberToString(Double.NEGATIVE_INFINITY)).isEqualTo("-Infinity");
    }

    @Test
    void quoteEscapesAsJsonStringify() {
        assertThat(JsJson.quote("a\"b\\c\b\f\n\r\t\u0001é😀")).isEqualTo("\"a\\\"b\\\\c\\b\\f\\n\\r\\t\\u0001é😀\"");
        assertThat(JsJson.quote("\uD800x")).isEqualTo("\"\\ud800x\"");
        assertThat(JsJson.quote("x\uDC00")).isEqualTo("\"x\\udc00\"");
    }
}
