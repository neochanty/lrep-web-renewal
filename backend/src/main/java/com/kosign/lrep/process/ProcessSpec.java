package com.kosign.lrep.process;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * What to run: an executable and its arguments as a list (never a shell command line), a working folder, environment
 * changes and a time limit. TM-003, ADR-002 SC-07.
 *
 * @param command the executable followed by its arguments; each element reaches the child as one argument
 * @param workingDirectory the child's working folder
 * @param environment variables to set; a {@code null} value removes the variable from the inherited environment
 * @param timeout the child is stopped (with its descendants) after this long
 * @param maxCapturedChars the most characters kept per stream; the rest is still read (and passed to listeners)
 */
public record ProcessSpec(
        List<String> command,
        Path workingDirectory,
        Map<String, String> environment,
        Duration timeout,
        int maxCapturedChars) {

    /** 4 MiB, as the legacy's {@code maxBuffer} for git diffs (lrep-web src/lib/server/diff.ts:9). */
    public static final int DEFAULT_MAX_CAPTURED_CHARS = 4 * 1024 * 1024;

    public ProcessSpec {
        Objects.requireNonNull(command, "command");
        Objects.requireNonNull(workingDirectory, "workingDirectory");
        Objects.requireNonNull(timeout, "timeout");
        if (command.isEmpty()) {
            throw new IllegalArgumentException("The command is empty.");
        }
        for (String part : command) {
            if (part == null || part.indexOf('\0') >= 0) {
                throw new IllegalArgumentException("A command argument is null or contains a NUL character.");
            }
        }
        if (command.get(0).isBlank()) {
            throw new IllegalArgumentException("The executable is blank.");
        }
        if (timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("The timeout must be positive.");
        }
        if (maxCapturedChars < 0) {
            throw new IllegalArgumentException("maxCapturedChars must not be negative.");
        }
        command = List.copyOf(command);
        environment = environment == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(environment));
    }

    /** A spec builder: {@code ProcessSpec.of("git", "-C", dir, "status").in(dir).timeout(...).build()}. */
    public static Builder of(String executable, String... args) {
        List<String> cmd = new ArrayList<>();
        cmd.add(executable);
        Collections.addAll(cmd, args);
        return new Builder(cmd);
    }

    /** A spec builder from a ready argument list. */
    public static Builder of(List<String> command) {
        return new Builder(new ArrayList<>(command));
    }

    /** The executable (first element). */
    public String executable() {
        return command.get(0);
    }

    /** Builder with defaults: current folder, inherited environment, 60 s, 4 MiB per stream. */
    public static final class Builder {
        private final List<String> command;
        private Path dir = Path.of("").toAbsolutePath();
        private final Map<String, String> env = new LinkedHashMap<>();
        private Duration timeout = Duration.ofSeconds(60);
        private int maxChars = DEFAULT_MAX_CAPTURED_CHARS;

        private Builder(List<String> command) {
            this.command = command;
        }

        public Builder args(String... more) {
            Collections.addAll(command, more);
            return this;
        }

        public Builder in(Path workingDirectory) {
            this.dir = workingDirectory;
            return this;
        }

        public Builder env(String name, String value) {
            env.put(name, value);
            return this;
        }

        public Builder withoutEnv(String name) {
            env.put(name, null);
            return this;
        }

        public Builder timeout(Duration t) {
            this.timeout = t;
            return this;
        }

        public Builder maxCapturedChars(int n) {
            this.maxChars = n;
            return this;
        }

        public ProcessSpec build() {
            return new ProcessSpec(command, dir, env, timeout, maxChars);
        }
    }
}
