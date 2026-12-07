package com.genai.aiagent.exception;

public class SecurityReviewAgentException extends RuntimeException {
    public SecurityReviewAgentException(String message, Throwable cause) {
        super(message, cause);
    }

    public SecurityReviewAgentException(String message) {
        super(message);
    }
}
