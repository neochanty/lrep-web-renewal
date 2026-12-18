package com.kosign.lrep.workspace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;

/**
 * Path containment for every path parameter (TM-008, ADR-002 SC-08).
 *
 * <p>A relative path is resolved against the workspace root and accepted only when it stays inside, both as written
 * (no {@code ..} escape, no absolute path or drive letter) and on disk (no symbolic link, on the file or on a folder
 * above it, that leads outside). The final file itself must not be a link, as in the legacy file route.
 *
 * <p>source: lrep-web src/app/api/files/route.ts:15-17 (a link is refused; the real path must start with the
 * workspace root plus a separator).
 */
public final class WorkspacePaths {

    private WorkspacePaths() {
    }

    /**
     * @param root the workspace root; must exist
     * @param relative a workspace-relative path with {@code /} or {@code \} separators
     * @return the absolute, normalised path inside {@code root}
     * @throws PathOutsideWorkspaceException when the path is empty, absolute or leaves the root
     */
    public static Path resolveInside(Path root, String relative) {
        if (relative == null || relative.isEmpty() || relative.indexOf('\0') >= 0) {
            throw new PathOutsideWorkspaceException();
        }
        String rel = relative.replace('\\', '/');
        // a leading slash, a UNC prefix or a drive letter ("C:x" is drive-relative on Windows) is never relative
        if (rel.startsWith("/") || rel.matches("^[A-Za-z]:.*")) {
            throw new PathOutsideWorkspaceException();
        }
        Path top = realRoot(root);
        Path candidate;
        try {
            Path p = Path.of(rel);
            if (p.isAbsolute() || p.getRoot() != null) {
                throw new PathOutsideWorkspaceException();
            }
            candidate = top.resolve(p).normalize();
        } catch (InvalidPathException e) {
            throw new PathOutsideWorkspaceException();
        }
        if (candidate.equals(top) || !candidate.startsWith(top)) {
            throw new PathOutsideWorkspaceException();
        }
        if (Files.isSymbolicLink(candidate)) {
            throw new PathOutsideWorkspaceException();
        }
        // the deepest part that exists must really be inside (a folder above may be a link that leads out)
        Path existing = candidate;
        while (existing != null && !Files.exists(existing, LinkOption.NOFOLLOW_LINKS)) {
            existing = existing.getParent();
        }
        if (existing != null && !existing.equals(top)) {
            Path real;
            try {
                real = existing.toRealPath();
            } catch (IOException e) {
                throw new PathOutsideWorkspaceException();
            }
            if (!real.startsWith(top) || real.equals(top)) {
                throw new PathOutsideWorkspaceException();
            }
        }
        return candidate;
    }

    /** The workspace-relative form of an absolute path inside {@code root}, with {@code /} separators. */
    public static String relativize(Path root, Path inside) {
        return realRoot(root).relativize(inside).toString().replace('\\', '/');
    }

    static Path realRoot(Path root) {
        try {
            return root.toRealPath();
        } catch (IOException e) {
            throw new WorkspaceFileException("The workspace folder does not exist.", e);
        }
    }
}
