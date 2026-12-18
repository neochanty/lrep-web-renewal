package com.kosign.lrep.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kosign.lrep.workspace.NoWorkspaceException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TM-001 (non-loopback Host), TM-002 (cross-origin write, non-JSON write), no open workspace, and error bodies without
 * stack traces (ADR-002 SC-02, SC-06). The routes below exist only in this test; real routes arrive in S1-08.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(LoopbackRequestFilterIT.Routes.class)
class LoopbackRequestFilterIT {

    private static final String HOST = "localhost:3000";
    private static final String ORIGIN = "http://localhost:3000";

    @Autowired
    MockMvc mvc;

    @TestConfiguration
    static class Routes {
        @RestController
        static class Probe {
            @GetMapping("/api/probe")
            Map<String, Boolean> read() {
                return Map.of("ok", true);
            }

            @PostMapping("/api/probe")
            Map<String, Boolean> write() {
                return Map.of("ok", true);
            }

            @GetMapping("/api/probe/no-workspace")
            Map<String, Boolean> noWorkspace() {
                throw new NoWorkspaceException();
            }

            @GetMapping("/api/probe/boom")
            Map<String, Boolean> boom() {
                throw new IllegalStateException("secret detail lee@example.com at C:/Users/x");
            }
        }
    }

    private static void assertNoTrace(ResultActions r) throws Exception {
        r.andExpect(content().string(not(containsString("Exception"))))
                .andExpect(content().string(not(containsString("at com."))))
                .andExpect(content().string(not(containsString("trace"))))
                .andExpect(content().string(not(containsString("@example.com"))));
    }

    @Test
    void localReadPasses() throws Exception {
        mvc.perform(get("/api/probe").header("Host", HOST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    @Test
    void readFromAnotherHostIsRefused() throws Exception {
        assertNoTrace(mvc.perform(get("/api/probe").header("Host", "evil.example"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"error\":\"LREP only accepts requests on localhost.\"}", JsonCompareMode.STRICT)));
    }

    @Test
    void actuatorIsGuardedToo() throws Exception {
        mvc.perform(get("/actuator/health").header("Host", "evil.example")).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/health").header("Host", HOST))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"status\":\"UP\"}", JsonCompareMode.STRICT));
    }

    @Test
    void onlyHealthIsExposed() throws Exception {
        for (String path : new String[] {"/actuator/env", "/actuator/beans", "/actuator/info", "/actuator/heapdump"}) {
            assertNoTrace(mvc.perform(get(path).header("Host", HOST)).andExpect(status().isNotFound()));
        }
    }

    @Test
    void sameOriginJsonWritePasses() throws Exception {
        mvc.perform(post("/api/probe").header("Host", HOST).header("Origin", ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    void writeFromAnotherHostIsRefusedFirst() throws Exception {
        mvc.perform(post("/api/probe").header("Host", "evil.example").header("Origin", "http://evil.example")
                        .contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("LREP only accepts requests on localhost."));
    }

    @Test
    void crossOriginWriteIsRefused() throws Exception {
        mvc.perform(post("/api/probe").header("Host", HOST).header("Origin", "http://evil.example")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(content().json("{\"error\":\"Cross-origin request refused.\"}", JsonCompareMode.STRICT));
    }

    @Test
    void writeWithoutOriginIsRefused() throws Exception {
        mvc.perform(post("/api/probe").header("Host", HOST).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Cross-origin request refused."));
    }

    @Test
    void nonJsonWriteIsRefused() throws Exception {
        mvc.perform(post("/api/probe").header("Host", HOST).header("Origin", ORIGIN)
                        .contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().json("{\"error\":\"JSON body required.\"}", JsonCompareMode.STRICT));
    }

    @Test
    void noOpenWorkspaceIs409WithTheLegacyMessage() throws Exception {
        mvc.perform(get("/api/probe/no-workspace").header("Host", HOST))
                .andExpect(status().isConflict())
                .andExpect(content().json(
                        "{\"error\":\"No workspace is open. Open or create one on the Setup page (/setup).\"}", JsonCompareMode.STRICT));
    }

    @Test
    void unexpectedErrorsCarryNoDetail() throws Exception {
        assertNoTrace(mvc.perform(get("/api/probe/boom").header("Host", HOST))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("{\"error\":\"Internal server error.\"}", JsonCompareMode.STRICT))
                .andExpect(content().string(not(containsString("secret")))));
    }

    @Test
    void frameworkErrorsKeepTheirStatusWithoutDetail() throws Exception {
        assertNoTrace(mvc.perform(get("/api/no-such-route").header("Host", HOST))
                .andExpect(status().isNotFound())
                .andExpect(content().json("{\"error\":\"Not Found.\"}", JsonCompareMode.STRICT)));
        assertNoTrace(mvc.perform(post("/api/probe/boom").header("Host", HOST).header("Origin", ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().json("{\"error\":\"Method Not Allowed.\"}", JsonCompareMode.STRICT)));
    }
}
