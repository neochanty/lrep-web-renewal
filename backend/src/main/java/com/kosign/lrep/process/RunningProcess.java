package com.kosign.lrep.process;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A started child: read line by line on two virtual threads, stopped at its time limit or on {@link #cancel()}.
 * Stopping ends the child's descendants too (an agent run starts its own tools).
 */
public final class RunningProcess {

    /** How long a polite stop may take before the process tree is killed. */
    static final Duration STOP_GRACE = Duration.ofSeconds(3);

    private final Process process;
    private final long startNanos;
    private final AtomicBoolean timedOut = new AtomicBoolean();
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final CompletableFuture<ProcessResult> result = new CompletableFuture<>();

    RunningProcess(Process process, ProcessSpec spec, OutputListener listener) {
        this.process = process;
        this.startNanos = System.nanoTime();
        Capture out = new Capture(spec.maxCapturedChars());
        Capture err = new Capture(spec.maxCapturedChars());
        Thread outReader = Thread.ofVirtual().name("proc-out-" + process.pid())
                .start(() -> pump(process.getInputStream(), out, OutputListener.Stream.STDOUT, listener));
        Thread errReader = Thread.ofVirtual().name("proc-err-" + process.pid())
                .start(() -> pump(process.getErrorStream(), err, OutputListener.Stream.STDERR, listener));
        Thread.ofVirtual().name("proc-wait-" + process.pid()).start(() -> {
            try {
                if (!process.waitFor(spec.timeout().toMillis(), TimeUnit.MILLISECONDS)) {
                    timedOut.set(true);
                    stopTree();
                }
                int code = process.waitFor();
                outReader.join();
                errReader.join();
                Duration took = Duration.ofNanos(System.nanoTime() - startNanos);
                result.complete(new ProcessResult(code, out.text(), err.text(), timedOut.get(), cancelled.get(),
                        out.truncated() || err.truncated(), took));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                stopTree();
                result.completeExceptionally(e);
            }
        });
    }

    /** The child's process id. */
    public long pid() {
        return process.pid();
    }

    public boolean isAlive() {
        return process.isAlive();
    }

    /** Completes when the child has exited and both streams are read to the end. */
    public CompletableFuture<ProcessResult> onExit() {
        return result;
    }

    /** Stops the child and its descendants; the result reports {@code cancelled}. Safe to call more than once. */
    public void cancel() {
        if (process.isAlive() && cancelled.compareAndSet(false, true)) {
            stopTree();
        }
    }

    private void stopTree() {
        ProcessHandle self = process.toHandle();
        var descendants = self.descendants().toList();
        descendants.forEach(ProcessHandle::destroy);
        self.destroy();
        try {
            if (!process.waitFor(STOP_GRACE.toMillis(), TimeUnit.MILLISECONDS)) {
                descendants.forEach(ProcessHandle::destroyForcibly);
                self.destroyForcibly();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            self.destroyForcibly();
        }
        descendants.stream().filter(ProcessHandle::isAlive).forEach(ProcessHandle::destroyForcibly);
    }

    private static void pump(InputStream in, Capture capture, OutputListener.Stream stream, OutputListener listener) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                capture.add(line);
                try {
                    listener.onLine(stream, line);
                } catch (RuntimeException e) {
                    // a failing listener must not stop the reading (the child would block on a full pipe)
                }
            }
        } catch (IOException e) {
            // the stream closed when the process was stopped
        }
    }

    /** Captured lines, up to a limit. */
    private static final class Capture {
        private final int max;
        private final StringBuilder text = new StringBuilder();
        private boolean truncated;

        Capture(int max) {
            this.max = max;
        }

        synchronized void add(String line) {
            int room = max - text.length();
            if (room <= 0) {
                truncated = true;
                return;
            }
            String withEnd = line + "\n";
            if (withEnd.length() > room) {
                text.append(withEnd, 0, room);
                truncated = true;
            } else {
                text.append(withEnd);
            }
        }

        synchronized String text() {
            return text.toString();
        }

        synchronized boolean truncated() {
            return truncated;
        }
    }
}
