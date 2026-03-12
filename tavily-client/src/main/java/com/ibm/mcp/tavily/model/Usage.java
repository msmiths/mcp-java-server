package com.ibm.mcp.tavily.model;

/**
 * Represents credit usage information for Tavily API requests.
 */
public class Usage {
    private Integer credits;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public Usage() {
    }

    /**
     * Gets the number of API credits used for the request.
     *
     * @return the number of credits used
     */
    public Integer getCredits() {
        return credits;
    }

    /**
     * Sets the number of API credits used for the request.
     *
     * @param credits the number of credits used
     */
    public void setCredits(Integer credits) {
        this.credits = credits;
    }
}

// Made with Bob
