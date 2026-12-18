package com.kosign.lrep.workspace;

/** No renewal workspace is open. Answered with 409 (source: lrep-web src/lib/server/guard.ts:28-31). */
public class NoWorkspaceException extends RuntimeException {

    /** source: guard.ts:30. */
    public static final String MESSAGE = "No workspace is open. Open or create one on the Setup page (/setup).";

    public NoWorkspaceException() {
        super(MESSAGE);
    }
}
