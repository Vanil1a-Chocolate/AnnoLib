package io.anno.annolib.internal;

/**
 * Raised when AnnoLib cannot scan, validate, or register an annotated entry.
 * The message always includes the mod, class and member responsible.
 */
public class AnnoLibException extends RuntimeException {
    public AnnoLibException(String message) {
        super("[AnnoLib] " + message);
    }

    public AnnoLibException(String message, Throwable cause) {
        super("[AnnoLib] " + message, cause);
    }
}
