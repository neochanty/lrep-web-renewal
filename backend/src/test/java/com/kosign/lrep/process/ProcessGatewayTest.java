package com.kosign.lrep.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * TM-003 / REQ-NF-COMPAT-001: the child is a Java program started from a folder whose name has spaces and shell
 * characters, and every argument must reach it unchanged. Runs on Windows and macOS (CI matrix, S1-04).
 */
class ProcessGatewayTest {

    @TempDir
    static Path temp;

    static Path dir;
    static Path child;
    static String java;

    private final ProcessGateway gateway = new ProcessGateway();

    @BeforeAll
    static void copyChild() throws IOException {
        dir = Files.createDirectories(temp.resolve("folder with spaces & (shell) chars"));
        child = dir.resolve("Child.java");
        try (InputStream in = ProcessGatewayTest.class.getResourceAsStream("/process/Child.java")) {
            Files.copy(in, child);
        }
        boolean windows = System.getProperty("os.name").toLowerCase().startsWith("windows");
        java = Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java").toString();
    }

    private ProcessSpec.Builder childRun(String... args) {
        return ProcessSpec.of(java, child.toString()).args(args).in(dir).timeout(Duration.ofSeconds(60));
    }

    private static List<String> lines(String s) {
        return s.isEmpty() ? List.of() : List.of(s.split("\\r?\\n"));
    }

    @Test
    void argumentsWithSpacesQuotesAndShellCharactersArriveUnchanged() throws Exception {
        List<String> args = List.of("a b", "say \"hi\"", "\"quoted\"", "$(whoami)", "; echo pwned", "&& del x",
                "| more", "%PATH%", "`id`", "back\\slash\\", "ends with \\", "", "trailing space ", "'single'",
                "x\\\"y", "tab\there", "\\\\server\\share");
        List<String> cmd = new ArrayList<>(List.of("echo"));
        cmd.addAll(args);

        ProcessResult r = gateway.run(childRun(cmd.toArray(String[]::new)).build());

        assertThat(r.succeeded()).as(r.stderr()).isTrue();
        assertThat(lines(r.stdout())).containsExactlyElementsOf(args.stream().map(a -> "<" + a + ">").toList());
    }

    @Test
    void workingFolderWithSpacesIsUsed() throws Exception {
        ProcessResult r = gateway.run(childRun("cwd").build());

        assertThat(Path.of(r.stdout().strip()).toRealPath()).isEqualTo(dir.toRealPath());
    }

    @Test
    void environmentIsSetAndRemoved() throws Exception {
        ProcessResult set = gateway.run(childRun("env", "LREP_TEST_VAR").env("LREP_TEST_VAR", "v a l").build());
        assertThat(set.stdout().strip()).isEqualTo("v a l");

        String inherited = System.getenv().containsKey("PATH") ? "PATH" : "Path";
        ProcessResult removed = gateway.run(childRun("env", inherited).withoutEnv(inherited).withoutEnv("PATH")
                .withoutEnv("Path").build());
        assertThat(removed.stdout().strip()).isEqualTo("<unset>");
    }

    @Test
    void exitCodeAndBothStreamsAreCaptured() throws Exception {
        ProcessResult r = gateway.run(childRun("exit", "3").build());

        assertThat(r.exitCode()).isEqualTo(3);
        assertThat(r.succeeded()).isFalse();
        assertThat(r.stdout()).contains("out line");
        assertThat(r.stderr()).contains("err line");
        assertThat(r.timedOut()).isFalse();
        assertThat(r.cancelled()).isFalse();
    }

    @Test
    void timeoutStopsTheChild() throws Exception {
        ProcessResult r = gateway.run(childRun("sleep", "60000").timeout(Duration.ofSeconds(3)).build());

        assertThat(r.timedOut()).isTrue();
        assertThat(r.succeeded()).isFalse();
        assertThat(r.stdout()).doesNotContain("woke");
        assertThat(r.duration()).isLessThan(Duration.ofSeconds(30));
    }

    @Test
    void cancelStopsTheChildAndListenerSeesLinesWhileItRuns() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        RunningProcess p = gateway.start(childRun("sleep", "60000").build(), (stream, line) -> {
            if (stream == OutputListener.Stream.STDOUT && line.equals("started")) {
                started.countDown();
            }
        });
        assertThat(p.pid()).isPositive();
        assertThat(started.await(30, TimeUnit.SECONDS)).isTrue();
        assertThat(p.isAlive()).isTrue();

        p.cancel();
        p.cancel(); // twice is harmless
        ProcessResult r = p.onExit().get(30, TimeUnit.SECONDS);

        assertThat(r.cancelled()).isTrue();
        assertThat(r.timedOut()).isFalse();
        assertThat(p.isAlive()).isFalse();
    }

    @Test
    void outputBeyondTheLimitIsReadButNotKept() throws Exception {
        List<String> seen = Collections.synchronizedList(new ArrayList<>());
        RunningProcess p = gateway.start(childRun("spam", "2000").maxCapturedChars(100).build(), (s, l) -> {
            seen.add(l);
            throw new IllegalStateException("a failing listener must not stop the reading");
        });
        ProcessResult r = p.onExit().get(60, TimeUnit.SECONDS);

        assertThat(r.exitCode()).isZero();
        assertThat(r.truncated()).isTrue();
        assertThat(r.stdout()).hasSize(100).startsWith("line 0\nline 1\n");
        assertThat(seen).hasSize(2000).startsWith("line 0", "line 1").endsWith("line 1999");
    }

    @Test
    void missingExecutableIsReportedWithoutArguments() {
        ProcessSpec spec = ProcessSpec.of(dir.resolve("no-such-program").toString(), "secret-arg@example.com")
                .in(dir).build();

        assertThatThrownBy(() -> gateway.start(spec, null))
                .isInstanceOf(ProcessStartException.class)
                .hasMessage("Cannot start no-such-program.")
                .hasMessageNotContaining("secret-arg");
    }

    @Test
    void missingWorkingFolderIsRefused() {
        ProcessSpec spec = ProcessSpec.of(java, "-version").in(dir.resolve("missing")).build();

        assertThatThrownBy(() -> gateway.start(spec, OutputListener.NONE)).isInstanceOf(ProcessStartException.class);
    }

    @Test
    void specIsValidated() {
        Path here = Path.of(".");
        Duration t = Duration.ofSeconds(1);
        assertThatThrownBy(() -> new ProcessSpec(List.of(), here, null, t, 1)).hasMessageContaining("empty");
        assertThatThrownBy(() -> new ProcessSpec(Collections.singletonList(null), here, null, t, 1))
                .hasMessageContaining("NUL");
        assertThatThrownBy(() -> new ProcessSpec(List.of("git", "a\0b"), here, null, t, 1)).hasMessageContaining("NUL");
        assertThatThrownBy(() -> new ProcessSpec(List.of(" "), here, null, t, 1)).hasMessageContaining("blank");
        assertThatThrownBy(() -> new ProcessSpec(List.of("git"), here, null, Duration.ZERO, 1))
                .hasMessageContaining("timeout");
        assertThatThrownBy(() -> new ProcessSpec(List.of("git"), here, null, t, -1))
                .hasMessageContaining("maxCapturedChars");

        ProcessSpec ok = ProcessSpec.of(List.of("git", "status")).build();
        assertThat(ok.executable()).isEqualTo("git");
        assertThat(ok.environment()).isEmpty();
        assertThat(ok.maxCapturedChars()).isEqualTo(ProcessSpec.DEFAULT_MAX_CAPTURED_CHARS);
    }
}
