package com.ibm.mcp.tavily;

/**
 * Exception thrown when a Tavily API call fails.
 */
public class TavilyException extends Exception {
    private final int statusCode;
    private final String responseBody;

    /**
     * Constructs a new TavilyException with the specified message.
     *
     * @param message the detail message
     */
    public TavilyException(String message) {
        super(message);
        this.statusCode = -1;
        this.responseBody = null;
    }

    /**
     * Constructs a new TavilyException with the specified message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public TavilyException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = -1;
        this.responseBody = null;
    }

    /**
     * Constructs a new TavilyException with HTTP status code and response body.
     *
     * @param message the detail message
     * @param statusCode the HTTP status code
     * @param responseBody the response body
     */
    public TavilyException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * Gets the HTTP status code from the failed request.
     *
     * @return the HTTP status code, or -1 if not applicable
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Gets the response body from the failed request.
     *
     * @return the response body, or null if not available
     */
    public String getResponseBody() {
        return responseBody;
    }
}

// Made with Bob
