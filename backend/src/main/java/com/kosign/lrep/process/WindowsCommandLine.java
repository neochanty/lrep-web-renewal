package com.kosign.lrep.process;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Argument quoting for Windows, where a child receives one command line and splits it itself (the Microsoft C runtime
 * rules).
 *
 * <p>Java's {@code ProcessBuilder} only wraps an argument in quotes when it has a space; it does not escape quotes
 * inside it, so {@code say "hi"} reached the child as {@code say hi}. Node's {@code spawn} (used by the legacy, e.g.
 * lrep-web src/lib/server/runs.ts:360, {@code shell: false}) escapes them (libuv {@code quote_cmd_arg}). This class
 * does the same, so every argument reaches the child exactly as given. Java passes an argument that already starts and
 * ends with a quote through unchanged.
 *
 * <p>Batch files ({@code .cmd}, {@code .bat}) are run by {@code cmd.exe}, which reads {@code & | < > ^ %} and quotes
 * in its own way; an argument with any of those is refused for them (CVE-2024-24576 class, TM-003).
 */
final class WindowsCommandLine {

    private static final Pattern BATCH = Pattern.compile("(?i).*\\.(cmd|bat)$");
    private static final Pattern CMD_META = Pattern.compile("[&|<>^%!\"\\r\\n]");

    private WindowsCommandLine() {
    }

    static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
    }

    /** The list to give {@code ProcessBuilder}: on Windows the arguments quoted, elsewhere unchanged. */
    static List<String> prepare(List<String> command, boolean windows) {
        if (!windows) {
            return command;
        }
        boolean batch = BATCH.matcher(command.get(0)).matches();
        List<String> out = new ArrayList<>(command.size());
        out.add(command.get(0));
        for (int i = 1; i < command.size(); i++) {
            String arg = command.get(i);
            if (batch) {
                if (CMD_META.matcher(arg).find()) {
                    throw new IllegalArgumentException(
                            "An argument to a batch file contains a character cmd.exe would interpret.");
                }
                out.add(arg);
            } else {
                out.add(quote(arg));
            }
        }
        return out;
    }

    /** One argument in the Microsoft C runtime's quoting. */
    static String quote(String arg) {
        if (!arg.isEmpty() && arg.chars().noneMatch(c -> c == ' ' || c == '\t' || c == '"' || c == '\n' || c == 0x0B)) {
            return arg;
        }
        StringBuilder b = new StringBuilder("\"");
        int backslashes = 0;
        for (int i = 0; i < arg.length(); i++) {
            char c = arg.charAt(i);
            if (c == '\\') {
                backslashes++;
            } else if (c == '"') {
                b.append("\\".repeat(backslashes * 2 + 1)).append('"');
                backslashes = 0;
            } else {
                b.append("\\".repeat(backslashes)).append(c);
                backslashes = 0;
            }
        }
        b.append("\\".repeat(backslashes * 2)).append('"');
        return b.toString();
    }
}
