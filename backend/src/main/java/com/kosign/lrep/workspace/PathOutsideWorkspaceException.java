package com.kosign.lrep.workspace;

/**
 * A path parameter points outside the workspace (through {@code ..}, an absolute path, a drive letter or a link).
 * TM-008, ADR-002 SC-08. The rejected value is not part of the message.
 */
public class PathOutsideWorkspaceException extends RuntimeException {

    public PathOutsideWorkspaceException() {
        super("The path is outside the workspace.");
    }
}
