package dev.dev.service;

/**
 * Thrown when Dev's spam protection layer rejects an automated or duplicate lead submission.
 */
public class SpamSubmissionException extends RuntimeException {

    private final boolean rateLimited;

    public SpamSubmissionException(String message, boolean rateLimited) {
        super(message);
        this.rateLimited = rateLimited;
    }

    public boolean isRateLimited() {
        return rateLimited;
    }
}
