package com.kosign.lrep.process;

/** Receives a child's output line by line while it runs (on a reader thread; keep it quick). */
@FunctionalInterface
public interface OutputListener {

    /** Which stream a line came from. */
    enum Stream { STDOUT, STDERR }

    /** One line, without its line end. */
    void onLine(Stream stream, String line);

    /** A listener that ignores everything. */
    OutputListener NONE = (s, l) -> { };
}
