package com.kosign.lrep.process;

/**
 * The child could not be started (executable not found, folder missing ...). The message names the executable's file
 * name only, never the arguments: they can carry prompts and people's details (ADR-002 SC-02).
 */
public class ProcessStartException extends RuntimeException {

    public ProcessStartException(String message, Throwable cause) {
        super(message, cause);
    }
}
