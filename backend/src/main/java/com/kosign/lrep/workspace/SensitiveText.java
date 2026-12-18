package com.kosign.lrep.workspace;

import java.util.regex.Pattern;

/**
 * Masking for anything that goes to a log (ADR-002 SC-02): e-mail addresses never appear in logs, reports or error
 * responses. Team names are kept out by never logging file content at all; this mask is the second line of defence
 * for identifiers such as paths and keys.
 */
public final class SensitiveText {

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    /** What an e-mail address is replaced with. */
    public static final String EMAIL_MASK = "<e-mail>";

    private SensitiveText() {
    }

    /** The text with every e-mail address replaced by {@link #EMAIL_MASK}; null stays null. */
    public static String mask(String text) {
        return text == null ? null : EMAIL.matcher(text).replaceAll(EMAIL_MASK);
    }
}
