package com.kosign.lrep.workspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** TM-008: every path parameter stays inside the workspace. */
class WorkspacePathsTest {

    @TempDir
    Path temp;

    Path root;
    Path outside;

    @BeforeEach
    void setUp() throws IOException {
        root = Files.createDirectories(temp.resolve("work space"));
        outside = Files.createDirectories(temp.resolve("outside"));
        Files.writeString(outside.resolve("secret.txt"), "x");
        Files.createDirectories(root.resolve("docs"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"docs/a.md", "docs\\a.md", "./docs/a.md", "docs/../docs/a.md", "new/folder/file.json",
        ".lrep/project.json", "file with spaces.md"})
    void insidePathsResolve(String rel) throws IOException {
        Path p = WorkspacePaths.resolveInside(root, rel);
        // Path.startsWith, not AssertJ's (which needs the file to exist)
        assertThat(p.startsWith(root.toRealPath())).isTrue();
        assertThat(WorkspacePaths.relativize(root, p)).doesNotContain("\\").doesNotStartWith("..");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"..", "../outside/secret.txt", "docs/../../outside/secret.txt", "..\\outside\\secret.txt",
        "/etc/passwd", "\\Windows\\win.ini", "\\\\server\\share\\x", "C:\\Windows\\win.ini", "c:x", "C:/x", ".",
        "docs/..", "a\0b"})
    void escapingPathsAreRefused(String rel) {
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, rel))
                .isInstanceOf(PathOutsideWorkspaceException.class)
                .hasMessage("The path is outside the workspace.");
    }

    @Test
    void anAbsolutePathToTheWorkspaceItselfIsRefused() {
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, root.toString()))
                .isInstanceOf(PathOutsideWorkspaceException.class);
    }

    @Test
    void aLinkedFileIsRefused() throws IOException {
        Path link = root.resolve("docs/link.txt");
        assumeTrue(trySymlink(link, outside.resolve("secret.txt")), "symbolic links are not allowed here");
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, "docs/link.txt"))
                .isInstanceOf(PathOutsideWorkspaceException.class);
    }

    @Test
    void aLinkedFolderThatLeadsOutIsRefused() throws IOException {
        Path link = root.resolve("escape");
        assumeTrue(trySymlink(link, outside), "symbolic links are not allowed here");
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, "escape/secret.txt"))
                .isInstanceOf(PathOutsideWorkspaceException.class);
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, "escape/new/file.json"))
                .isInstanceOf(PathOutsideWorkspaceException.class);
    }

    @Test
    void aMissingRootIsReported() {
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(temp.resolve("missing"), "a.json"))
                .isInstanceOf(WorkspaceFileException.class);
    }

    @Test
    void aBrokenLinkInsideIsRefused() throws IOException {
        Path link = root.resolve("dangling");
        assumeTrue(trySymlink(link, temp.resolve("does-not-exist")), "symbolic links are not allowed here");
        assertThatThrownBy(() -> WorkspacePaths.resolveInside(root, "dangling/x.json"))
                .isInstanceOf(PathOutsideWorkspaceException.class);
    }

    static boolean trySymlink(Path link, Path target) {
        try {
            Files.createSymbolicLink(link, target);
            return true;
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            return false;
        }
    }
}
