package com.kosign.lrep.process;

import java.time.Duration;

/**
 * How a child process ended.
 *
 * @param exitCode the exit code (when stopped, whatever the OS reports for a killed process)
 * @param stdout captured standard output, up to the spec's limit
 * @param stderr captured standard error, up to the spec's limit
 * @param timedOut true when the gateway stopped it at the time limit
 * @param cancelled true when {@link RunningProcess#cancel()} stopped it
 * @param truncated true when a stream produced more than the limit
 * @param duration wall time from start to exit
 */
public record ProcessResult(
        int exitCode,
        String stdout,
        String stderr,
        boolean timedOut,
        boolean cancelled,
        boolean truncated,
        Duration duration) {

    /** Exited by itself with code 0. */
    public boolean succeeded() {
        return exitCode == 0 && !timedOut && !cancelled;
    }
}
