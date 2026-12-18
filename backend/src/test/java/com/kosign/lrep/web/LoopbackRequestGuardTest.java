package com.kosign.lrep.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.kosign.lrep.web.LoopbackRequestGuard.Refusal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

/** The legacy guard's decisions (lrep-web src/lib/server/guard.ts:12-26), case by case. */
class LoopbackRequestGuardTest {

    private static final String JSON = "application/json";

    @ParameterizedTest
    @ValueSource(strings = {"localhost", "localhost:3000", "127.0.0.1", "127.0.0.1:8080", "[::1]", "[::1]:3000"})
    void loopbackHostsPass(String host) {
        assertThat(LoopbackRequestGuard.check(host, null, null, false)).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"evil.example", "evil.example:3000", "192.168.0.10", "0.0.0.0", "LOCALHOST",
        "localhost.evil.example", "127.0.0.2", "::1", ""})
    void otherHostsAreRefused(String host) {
        assertThat(LoopbackRequestGuard.check(host, null, null, false))
                .isEqualTo(new Refusal(403, "LREP only accepts requests on localhost."));
    }

    @Test
    void missingHostIsRefused() {
        assertThat(LoopbackRequestGuard.check(null, null, null, false).status()).isEqualTo(403);
    }

    @Test
    void sameOriginJsonWritePasses() {
        assertThat(LoopbackRequestGuard.check("localhost:3000", "http://localhost:3000", JSON, true)).isNull();
        assertThat(LoopbackRequestGuard.check("127.0.0.1:3000", "http://127.0.0.1:3000", "application/json; charset=utf-8", true)).isNull();
        assertThat(LoopbackRequestGuard.check("localhost", "http://localhost", JSON, true)).isNull();
        assertThat(LoopbackRequestGuard.check("localhost", "http://localhost:80", JSON, true)).isNull();
        assertThat(LoopbackRequestGuard.check("[::1]:3000", "http://[::1]:3000", JSON, true)).isNull();
    }

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
        "NULL", "''", "null", "http://evil.example", "http://localhost:3001", "http://127.0.0.1:3000", "not a url",
        "localhost:3000", "http://localhost:3000:99"})
    void crossOriginWritesAreRefused(String origin) {
        assertThat(LoopbackRequestGuard.check("localhost:3000", origin, JSON, true))
                .isEqualTo(new Refusal(403, "Cross-origin request refused."));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {"NULL", "text/plain", "multipart/form-data", "APPLICATION/JSON"})
    void nonJsonWritesAreRefused(String contentType) {
        assertThat(LoopbackRequestGuard.check("localhost:3000", "http://localhost:3000", contentType, true))
                .isEqualTo(new Refusal(415, "JSON body required."));
    }

    @Test
    void readsNeedNoOriginOrBody() {
        assertThat(LoopbackRequestGuard.check("localhost:3000", "http://evil.example", "text/plain", false)).isNull();
    }

    @ParameterizedTest
    @CsvSource({"GET,false", "HEAD,false", "OPTIONS,false", "TRACE,false", "POST,true", "PUT,true", "PATCH,true",
        "DELETE,true", "get,false"})
    void mutatingMethods(String method, boolean mutating) {
        assertThat(LoopbackRequestGuard.isMutating(method)).isEqualTo(mutating);
    }

    @Test
    void urlHostFollowsTheWhatwgRules() {
        assertThat(LoopbackRequestGuard.urlHost("HTTP://LocalHost:3000")).isEqualTo("localhost:3000");
        assertThat(LoopbackRequestGuard.urlHost("https://localhost:443")).isEqualTo("localhost");
        assertThat(LoopbackRequestGuard.urlHost("https://localhost:3000")).isEqualTo("localhost:3000");
        assertThat(LoopbackRequestGuard.urlHost("mailto:x")).isNull();
        assertThat(LoopbackRequestGuard.urlHost("%%")).isNull();
    }
}
