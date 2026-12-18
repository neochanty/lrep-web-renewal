package com.kosign.lrep.archfixture;

import java.io.IOException;

/** Never run: proves the ArchUnit rules catch a violation (ArchitectureTest). */
public final class ForbiddenProcessUse {

    private ForbiddenProcessUse() {
    }

    static Process viaBuilder() throws IOException {
        return new ProcessBuilder("sh", "-c", "echo").start();
    }

    @SuppressWarnings("deprecation")
    static Process viaRuntime() throws IOException {
        return Runtime.getRuntime().exec("echo");
    }
}
