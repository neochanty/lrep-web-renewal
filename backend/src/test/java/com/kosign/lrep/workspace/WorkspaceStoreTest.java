package com.kosign.lrep.workspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** REQ-F-RUN-004 / TM-008 / ADR-002 SC-02: the workspace store. */
@ExtendWith(OutputCaptureExtension.class)
class WorkspaceStoreTest {

    @TempDir
    Path temp;

    Path ws;
    WorkspaceStore store;

    @BeforeEach
    void setUp() throws IOException {
        ws = Files.createDirectories(temp.resolve("my workspace"));
        Files.createDirectories(ws.resolve(".lrep"));
        Files.writeString(ws.resolve(".lrep/project.json"), "{\"name\":\"demo\"}\n");
        store = WorkspaceStore.open(ws);
    }

    // ---- opening ---------------------------------------------------------------------------------------------

    @Test
    void aFolderWithoutProjectJsonIsNoWorkspace() throws IOException {
        Path plain = Files.createDirectories(temp.resolve("plain"));
        assertThat(WorkspaceStore.isWorkspace(plain)).isFalse();
        assertThatThrownBy(() -> WorkspaceStore.open(plain))
                .isInstanceOf(NoWorkspaceException.class)
                .hasMessage("No workspace is open. Open or create one on the Setup page (/setup).");
        assertThatThrownBy(() -> WorkspaceStore.open(null)).isInstanceOf(NoWorkspaceException.class);
    }

    @Test
    void rootIsTheRealPath() throws IOException {
        assertThat(WorkspaceStore.isWorkspace(ws)).isTrue();
        assertThat(store.root()).isEqualTo(ws.toRealPath());
        assertThat(store.resolve("a/b.json")).isEqualTo(ws.toRealPath().resolve("a").resolve("b.json"));
        assertThat(store.exists(".lrep/project.json")).isTrue();
        assertThat(store.exists("missing.json")).isFalse();
    }

    // ---- JSON ------------------------------------------------------------------------------------------------

    @Test
    void writeJsonIsFormattedAsTheLegacyAndAtomic() throws IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("workspace", "C:/work");
        data.put("agentsEnabled", false);
        data.put("runBudgetUsd", 5.0);
        data.put("groups", List.of());

        store.writeJson(".lrep/settings-test.json", data);

        // JSON.stringify(data, null, 2) + "\n" (lrep/lib/fsutil.mjs:63)
        assertThat(Files.readString(ws.resolve(".lrep/settings-test.json"))).isEqualTo(
                "{\n  \"workspace\": \"C:/work\",\n  \"agentsEnabled\": false,\n  \"runBudgetUsd\": 5,\n  \"groups\": []\n}\n");
        try (var files = Files.list(ws.resolve(".lrep"))) {
            assertThat(files.map(p -> p.getFileName().toString())).noneMatch(n -> n.endsWith(".tmp"));
        }
    }

    @Test
    void writeJsonCreatesFoldersAndReplaces() {
        store.writeJson("deep/new/folder/x.json", Map.of("v", 1));
        store.writeJson("deep/new/folder/x.json", Map.of("v", 2));
        assertThat(store.readJson("deep/new/folder/x.json").get("v").asInt()).isEqualTo(2);
    }

    @Test
    void readJsonVariants() {
        assertThat(store.readJson(".lrep/project.json").get("name").asText()).isEqualTo("demo");
        assertThat(store.readJsonIfExists(".lrep/project.json")).isPresent();
        assertThat(store.readJsonIfExists("nope.json")).isEmpty();
        Project p = store.readJson(".lrep/project.json", Project.class);
        assertThat(p.name()).isEqualTo("demo");
        assertThatThrownBy(() -> store.readJson("nope.json"))
                .isInstanceOf(WorkspaceFileException.class).hasMessage("Missing file: nope.json");
    }

    record Project(String name) {
    }

    record Strict(int count) {
    }

    @Test
    void invalidJsonIsReportedWithoutItsContent() throws IOException {
        Files.writeString(ws.resolve("bad.json"), "{\"owner\": \"kim@example.com\", oops}");
        Files.writeString(ws.resolve("empty.json"), "");

        assertThatThrownBy(() -> store.readJson("bad.json"))
                .isInstanceOf(WorkspaceFileException.class)
                .hasMessage("The file is not valid JSON: bad.json")
                .hasNoCause();
        assertThatThrownBy(() -> store.readJson("empty.json")).hasMessage("The file is not valid JSON: empty.json");
        Files.writeString(ws.resolve("typed.json"), "{\"count\": \"kim@example.com\"}");
        assertThatThrownBy(() -> store.readJson("typed.json", Strict.class))
                .isInstanceOf(WorkspaceFileException.class)
                .hasMessage("The file does not have the expected fields: typed.json");
    }

    @Test
    void valuesThatCannotBeJsonAreRefused() {
        Object unserialisable = new Object();
        assertThatThrownBy(() -> store.writeJson("x.json", unserialisable))
                .isInstanceOf(WorkspaceFileException.class);
        assertThatThrownBy(() -> store.appendJsonl("x.jsonl", unserialisable))
                .isInstanceOf(WorkspaceFileException.class);
        assertThat(store.exists("x.json")).isFalse();
        assertThat(store.exists("x.jsonl")).isFalse();
    }

    @Test
    void writingWhereAFolderIsFailsCleanly() throws IOException {
        Files.createDirectories(ws.resolve("taken.json/inner"));
        assertThatThrownBy(() -> store.writeJson("taken.json", Map.of()))
                .isInstanceOf(WorkspaceFileException.class).hasMessage("Cannot write taken.json");
        Files.createDirectories(ws.resolve("taken.jsonl"));
        assertThatThrownBy(() -> store.appendJsonl("taken.jsonl", Map.of()))
                .isInstanceOf(WorkspaceFileException.class).hasMessage("Cannot append to taken.jsonl");
    }

    // ---- JSONL -----------------------------------------------------------------------------------------------

    @Test
    void appendJsonlOnlyAddsLines() throws IOException {
        Path f = ws.resolve(".lrep/history.jsonl");
        store.appendJsonl(".lrep/history.jsonl", ordered("at", "2026-12-18T00:00:00.000Z", "type", "decision"));
        byte[] first = Files.readAllBytes(f);
        store.appendJsonl(".lrep/history.jsonl", ordered("at", "2026-12-18T00:00:01.000Z", "type", "scope"));
        byte[] both = Files.readAllBytes(f);

        assertThat(both).startsWith(first);
        assertThat(new String(both, StandardCharsets.UTF_8)).isEqualTo(
                "{\"at\":\"2026-12-18T00:00:00.000Z\",\"type\":\"decision\"}\n"
                        + "{\"at\":\"2026-12-18T00:00:01.000Z\",\"type\":\"scope\"}\n");
    }

    @Test
    void readJsonlSkipsBlankBrokenAndNonObjectLines() throws IOException {
        Files.writeString(ws.resolve("log.jsonl"), "{\"a\":1}\n\n  \nnot json\n[1,2]\n{\"b\":2}\r\n{\"c\":");
        List<JsonNode> rows = store.readJsonl("log.jsonl");
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).get("a").asInt()).isEqualTo(1);
        assertThat(rows.get(1).get("b").asInt()).isEqualTo(2);
        assertThat(store.readJsonl("missing.jsonl")).isEmpty();
    }

    @Test
    void concurrentAppendsKeepEveryLineWhole() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<?>> jobs = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                int n = i;
                jobs.add(pool.submit(() -> store.appendJsonl("runs/claims.jsonl", Map.of("n", n, "pad", "x".repeat(500)))));
            }
            for (Future<?> j : jobs) {
                j.get();
            }
        } finally {
            pool.shutdown();
        }
        List<JsonNode> rows = store.readJsonl("runs/claims.jsonl");
        assertThat(rows).hasSize(200);
        assertThat(rows.stream().map(r -> r.get("n").asInt()).distinct().count()).isEqualTo(200);
    }

    // ---- Markdown --------------------------------------------------------------------------------------------

    @Test
    void markdownRoundTripAndKeyUpdate() throws IOException {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", "DEC-001");
        data.put("status", "open");
        data.put("affects", List.of("JOB-002"));
        store.writeMarkdown("decisions/DEC-001.md", data, "# Title\n\nBody text.\n");

        assertThat(Files.readString(ws.resolve("decisions/DEC-001.md")))
                .isEqualTo("---\nid: DEC-001\nstatus: open\naffects: [JOB-002]\n---\n\n# Title\n\nBody text.\n");

        store.setFrontmatterKey("decisions/DEC-001.md", "status", "resolved");
        Frontmatter.Document d = store.readMarkdown("decisions/DEC-001.md");
        assertThat(d.errors()).isEmpty();
        assertThat(d.data()).containsEntry("status", "resolved").containsEntry("affects", List.of("JOB-002"));
        assertThat(d.body()).isEqualTo("\n# Title\n\nBody text.\n");
        assertThat(store.readText("decisions/DEC-001.md")).contains("status: resolved");
    }

    @Test
    void markdownErrors() throws IOException {
        assertThatThrownBy(() -> store.readMarkdown("missing.md")).hasMessage("Missing file: missing.md");
        assertThatThrownBy(() -> store.readText("missing.md")).hasMessage("Missing file: missing.md");
        assertThatThrownBy(() -> store.setFrontmatterKey("missing.md", "k", "v")).hasMessage("Missing file: missing.md");
        Files.writeString(ws.resolve("plain.md"), "no frontmatter here");
        assertThat(store.readMarkdown("plain.md").errors()).isNotEmpty();
        assertThatThrownBy(() -> store.setFrontmatterKey("plain.md", "k", "v"))
                .isInstanceOf(WorkspaceFileException.class)
                .hasMessage("The frontmatter cannot be read: plain.md");
    }

    @Test
    void aFolderWhereAFileShouldBeCannotBeRead() throws IOException {
        Files.createDirectories(ws.resolve("folder.md"));
        assertThatThrownBy(() -> store.readText("folder.md")).hasMessage("Missing file: folder.md");
    }

    // ---- containment and logging -----------------------------------------------------------------------------

    @Test
    void everyOperationChecksThePath() {
        String evil = "../outside.json";
        assertThatThrownBy(() -> store.readJson(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.readJsonIfExists(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.writeJson(evil, Map.of())).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.appendJsonl(evil, Map.of())).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.readJsonl(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.readMarkdown(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.writeMarkdown(evil, Map.of(), "")).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.setFrontmatterKey(evil, "k", "v")).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.readText(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> store.exists(evil)).isInstanceOf(PathOutsideWorkspaceException.class);
        assertThat(Files.exists(temp.resolve("outside.json"))).isFalse();
    }

    @Test
    void logsNeverCarryContentOrEmailAddresses(CapturedOutput output) {
        ((ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(WorkspaceStore.class))
                .setLevel(ch.qos.logback.classic.Level.DEBUG);
        Map<String, Object> member = ordered("name", "Kim Minji", "email", "minji.kim@example.com");
        store.writeJson(".lrep/team.json", member);
        store.appendJsonl(".lrep/history.jsonl", member);
        store.writeMarkdown("people/lee@example.com.md", member, "Contact lee@example.com");
        store.setFrontmatterKey("people/lee@example.com.md", "name", "Lee");

        assertThat(output.getAll())
                .contains("write markdown people/<e-mail>")
                .contains("append jsonl .lrep/history.jsonl")
                .doesNotContain("Kim Minji")
                .doesNotContain("minji.kim@example.com")
                .doesNotContain("lee@example.com");
        assertThatThrownBy(() -> store.readJson("people/lee@example.com.json"))
                .hasMessage("Missing file: people/<e-mail>");
    }

    private static Map<String, Object> ordered(String... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }
}
