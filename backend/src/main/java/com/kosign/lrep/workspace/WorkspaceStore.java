package com.kosign.lrep.workspace;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads and writes one renewal workspace with lrep-web's file layout and formats (REQ-F-RUN-004, REQ-C-STRUCT-001):
 * JSON files (atomic write), JSONL ledgers (append only) and Markdown documents with YAML frontmatter.
 *
 * <p>Every path argument is workspace-relative and checked by {@link WorkspacePaths#resolveInside} (TM-008).
 *
 * <p>Logging (ADR-002 SC-02, REQ-NF-SEC-005): debug lines carry the operation and the masked workspace-relative path,
 * never file content. Content can hold team names and work e-mails (the only PII, ADR-002 S-01). Exceptions name the
 * path and the kind of failure only.
 */
public final class WorkspaceStore {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceStore.class);

    /** source: lrep-web src/lib/server/config.ts:15 ({@code isWorkspace}). */
    static final String PROJECT_FILE = ".lrep/project.json";

    private final Path root;
    private final Object writeLock = new Object();

    private WorkspaceStore(Path root) {
        this.root = root;
    }

    /**
     * Opens a workspace folder: it must contain {@code .lrep/project.json}.
     *
     * @throws NoWorkspaceException when it does not (409, as the legacy {@code requireWorkspace})
     */
    public static WorkspaceStore open(Path folder) {
        if (folder == null || !isWorkspace(folder)) {
            throw new NoWorkspaceException();
        }
        return new WorkspaceStore(WorkspacePaths.realRoot(folder));
    }

    /** source: lrep-web src/lib/server/config.ts:15. */
    public static boolean isWorkspace(Path folder) {
        return Files.isRegularFile(folder.toAbsolutePath().resolve(PROJECT_FILE));
    }

    /** The real path of the workspace root. */
    public Path root() {
        return root;
    }

    /** The absolute path of a workspace-relative path, after the containment check. */
    public Path resolve(String relative) {
        return WorkspacePaths.resolveInside(root, relative);
    }

    public boolean exists(String relative) {
        return Files.exists(resolve(relative));
    }

    // ---- JSON ------------------------------------------------------------------------------------------------

    /**
     * The parsed JSON file. source: lrep-web lrep/lib/fsutil.mjs:97-103 ({@code readJson} without fallback).
     *
     * @throws WorkspaceFileException when the file is missing or not valid JSON
     */
    public JsonNode readJson(String relative) {
        Path file = resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new WorkspaceFileException("Missing file: " + safe(relative));
        }
        return parseJson(file, relative);
    }

    /** source: fsutil.mjs:97-103 ({@code readJson(file, fallback)}): the fallback when the file does not exist. */
    public Optional<JsonNode> readJsonIfExists(String relative) {
        Path file = resolve(relative);
        return Files.isRegularFile(file) ? Optional.of(parseJson(file, relative)) : Optional.empty();
    }

    /** The JSON file as a Java type. */
    public <T> T readJson(String relative, Class<T> type) {
        try {
            return JsJson.mapper().treeToValue(readJson(relative), type);
        } catch (JacksonException e) {
            throw new WorkspaceFileException("The file does not have the expected fields: " + safe(relative));
        }
    }

    /**
     * Atomic JSON write (write a temp file, rename) so readers never see half a file; formatted as
     * {@code JSON.stringify(data, null, 2) + "\n"}. source: lrep-web lrep/lib/fsutil.mjs:59-65.
     */
    public void writeJson(String relative, Object data) {
        Path file = resolve(relative);
        String text;
        try {
            text = JsJson.stringifyPretty(data) + "\n";
        } catch (IOException e) {
            throw new WorkspaceFileException("The data cannot be written as JSON: " + safe(relative));
        }
        writeAtomic(file, relative, text);
        log.debug("write json {}", safe(relative));
    }

    // ---- JSONL (append only) ---------------------------------------------------------------------------------

    /**
     * Appends one line {@code JSON.stringify(entry) + "\n"}; never rewrites what is there.
     * source: lrep-web lrep/lib/history.mjs:39-45, lrep/lib/runlog.mjs:21, lrep/lib/reviews.mjs:146.
     */
    public void appendJsonl(String relative, Object entry) {
        Path file = resolve(relative);
        byte[] line;
        try {
            line = (JsJson.stringify(entry) + "\n").getBytes(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new WorkspaceFileException("The entry cannot be written as JSON: " + safe(relative));
        }
        synchronized (writeLock) {
            try {
                Files.createDirectories(file.getParent());
                // one write with O_APPEND: lines from other writers are never interleaved or overwritten
                Files.write(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
            } catch (IOException e) {
                throw new WorkspaceFileException("Cannot append to " + safe(relative), e);
            }
        }
        log.debug("append jsonl {}", safe(relative));
    }

    /**
     * Every JSON object line, in file order; blank and unreadable lines are skipped; a missing file is empty.
     * source: lrep-web lrep/lib/history.mjs:48-57 (the per-ledger type checks and sorting stay with each caller).
     */
    public List<JsonNode> readJsonl(String relative) {
        Path file = resolve(relative);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        String text = readString(file, relative);
        List<JsonNode> out = new ArrayList<>();
        for (String line : text.split("\n", -1)) {
            if (Frontmatter.jsTrim(line).isEmpty()) {
                continue;
            }
            try {
                JsonNode n = JsJson.mapper().readTree(line);
                if (n != null && n.isObject()) {
                    out.add(n);
                }
            } catch (JacksonException e) {
                // skip, as the legacy does
            }
        }
        return List.copyOf(out);
    }

    // ---- Markdown + frontmatter ------------------------------------------------------------------------------

    /** The document's frontmatter and body. source: lrep-web lrep/lib/frontmatter.mjs:9-23. */
    public Frontmatter.Document readMarkdown(String relative) {
        Path file = resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new WorkspaceFileException("Missing file: " + safe(relative));
        }
        return Frontmatter.parse(readString(file, relative));
    }

    /** Writes frontmatter + body. source: lrep-web lrep/lib/frontmatter.mjs:65-68. */
    public void writeMarkdown(String relative, Map<String, ?> data, String body) {
        Path file = resolve(relative);
        writeAtomic(file, relative, Frontmatter.stringify(data, body));
        log.debug("write markdown {}", safe(relative));
    }

    /** Replaces one frontmatter key, keeping the body. source: lrep-web lrep/lib/frontmatter.mjs:71-76. */
    public void setFrontmatterKey(String relative, String key, Object value) {
        Path file = resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new WorkspaceFileException("Missing file: " + safe(relative));
        }
        String updated;
        try {
            updated = Frontmatter.setKey(readString(file, relative), key, value);
        } catch (IllegalArgumentException e) {
            throw new WorkspaceFileException("The frontmatter cannot be read: " + safe(relative));
        }
        writeAtomic(file, relative, updated);
        log.debug("set frontmatter {} in {}", key, safe(relative));
    }

    // ---- text ------------------------------------------------------------------------------------------------

    /** The file as UTF-8 text. */
    public String readText(String relative) {
        Path file = resolve(relative);
        if (!Files.isRegularFile(file)) {
            throw new WorkspaceFileException("Missing file: " + safe(relative));
        }
        return readString(file, relative);
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    private JsonNode parseJson(Path file, String relative) {
        try {
            JsonNode n = JsJson.mapper().readTree(readString(file, relative));
            if (n == null || n.isMissingNode()) {
                // an empty file: JSON.parse("") throws in the legacy
                throw new WorkspaceFileException("The file is not valid JSON: " + safe(relative));
            }
            return n;
        } catch (JacksonException e) {
            // Jackson's message quotes the content; it is not passed on
            throw new WorkspaceFileException("The file is not valid JSON: " + safe(relative));
        }
    }

    private static String readString(Path file, String relative) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new WorkspaceFileException("Cannot read " + safe(relative), e);
        }
    }

    /** source: lrep-web lrep/lib/fsutil.mjs:60-65 (temp name {@code file.pid.tmp}, then rename). */
    private void writeAtomic(Path file, String relative, String text) {
        synchronized (writeLock) {
            Path tmp = file.resolveSibling(file.getFileName() + "." + ProcessHandle.current().pid() + ".tmp");
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(tmp, text, StandardCharsets.UTF_8);
                try {
                    Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                    // the temp file is left; the target is unchanged
                }
                throw new WorkspaceFileException("Cannot write " + safe(relative), e);
            }
        }
    }

    private static String safe(String relative) {
        return SensitiveText.mask(relative);
    }
}
