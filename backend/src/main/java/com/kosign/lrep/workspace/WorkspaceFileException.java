package com.kosign.lrep.workspace;

/**
 * A workspace file could not be read or written. The message names the workspace-relative path and the kind of
 * problem only, never the file's content (ADR-002 SC-02: content can hold team names and e-mails).
 */
public class WorkspaceFileException extends RuntimeException {

    public WorkspaceFileException(String message) {
        super(message);
    }

    public WorkspaceFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
