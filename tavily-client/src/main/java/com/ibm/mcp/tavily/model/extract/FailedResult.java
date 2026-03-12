package com.ibm.mcp.tavily.model.extract;

/**
 * Represents a failed extraction result from the Tavily Extract API.
 */
public class FailedResult {
    private String url;
    private String error;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public FailedResult() {
    }

    /**
     * Gets the URL that failed to extract.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL that failed to extract.
     *
     * @param url the URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the error message explaining why extraction failed.
     *
     * @return the error message
     */
    public String getError() {
        return error;
    }

    /**
     * Sets the error message explaining why extraction failed.
     *
     * @param error the error message
     */
    public void setError(String error) {
        this.error = error;
    }
}

// Made with Bob
