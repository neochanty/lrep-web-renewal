package com.kosign.lrep.process;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * The only place that starts operating-system processes (ArchUnit rule; ADR-001 Decision 3, TM-003).
 *
 * <ul>
 *   <li>The command is an argument list; no shell is ever involved, so folder names, group ids and prompts with
 *       spaces or shell characters reach the child as given (REQ-NF-COMPAT-001).</li>
 *   <li>Standard input is closed, as the legacy's {@code stdio: ['ignore', ...]} (lrep-web src/lib/server/runs.ts:360).</li>
 *   <li>Every run has a time limit; a run can be cancelled; both stop the whole process tree.</li>
 *   <li>Output is read as UTF-8, line by line, while the child runs.</li>
 * </ul>
 *
 * <p>Logs carry the executable's file name and the argument count only (ADR-002 SC-02).
 */
@Component
public class ProcessGateway {

    private static final Logger log = LoggerFactory.getLogger(ProcessGateway.class);

    private final boolean windows;

    public ProcessGateway() {
        this(WindowsCommandLine.isWindows());
    }

    ProcessGateway(boolean windows) {
        this.windows = windows;
    }

    /** Runs to the end (or the time limit) and returns the result. */
    public ProcessResult run(ProcessSpec spec) throws InterruptedException {
        try {
            return start(spec, OutputListener.NONE).onExit().get();
        } catch (ExecutionException e) {
            throw new IllegalStateException("The process wait failed.", e.getCause());
        }
    }

    /** Starts the child and returns at once; output goes to {@code listener} line by line. */
    public RunningProcess start(ProcessSpec spec, OutputListener listener) {
        if (!Files.isDirectory(spec.workingDirectory())) {
            throw new ProcessStartException("The working folder does not exist.", null);
        }
        List<String> command = WindowsCommandLine.prepare(spec.command(), windows);
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(spec.workingDirectory().toFile());
        Map<String, String> env = pb.environment();
        spec.environment().forEach((k, v) -> {
            if (v == null) {
                env.remove(k);
            } else {
                env.put(k, v);
            }
        });
        Process p;
        try {
            p = pb.start();
        } catch (IOException e) {
            throw new ProcessStartException("Cannot start " + name(spec.executable()) + ".", e);
        }
        try {
            p.getOutputStream().close();
        } catch (IOException ignored) {
            // nothing to close
        }
        log.debug("started {} with {} argument(s), pid {}", name(spec.executable()), spec.command().size() - 1, p.pid());
        return new RunningProcess(p, spec, listener == null ? OutputListener.NONE : listener);
    }

    private static String name(String executable) {
        String s = executable.replace('\\', '/');
        return s.substring(s.lastIndexOf('/') + 1);
    }
}
