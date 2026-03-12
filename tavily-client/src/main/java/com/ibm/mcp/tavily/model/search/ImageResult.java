package com.ibm.mcp.tavily.model.search;

/**
 * Represents an image result from the Tavily Search API.
 */
public class ImageResult {
    private String url;
    private String description;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public ImageResult() {
    }

    /**
     * Gets the URL of the image.
     *
     * @return the image URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL of the image.
     *
     * @param url the image URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the description of the image (if requested).
     *
     * @return the image description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the image.
     *
     * @param description the image description
     */
    public void setDescription(String description) {
        this.description = description;
    }
}

// Made with Bob
