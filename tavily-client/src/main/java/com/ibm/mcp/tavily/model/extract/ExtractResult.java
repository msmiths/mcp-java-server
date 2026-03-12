package com.ibm.mcp.tavily.model.extract;

import java.util.List;

/**
 * Represents a single extraction result from the Tavily Extract API.
 */
public class ExtractResult {
    private String url;
    private String rawContent;
    private List<String> images;
    private String favicon;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public ExtractResult() {
    }

    /**
     * Gets the URL that was extracted.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL that was extracted.
     *
     * @param url the URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the extracted raw content from the URL.
     *
     * @return the raw content
     */
    public String getRawContent() {
        return rawContent;
    }

    /**
     * Sets the extracted raw content from the URL.
     *
     * @param rawContent the raw content
     */
    public void setRawContent(String rawContent) {
        this.rawContent = rawContent;
    }

    /**
     * Gets the list of image URLs extracted from the page (if requested).
     *
     * @return the list of image URLs
     */
    public List<String> getImages() {
        return images;
    }

    /**
     * Sets the list of image URLs extracted from the page.
     *
     * @param images the list of image URLs
     */
    public void setImages(List<String> images) {
        this.images = images;
    }

    /**
     * Gets the favicon URL (if requested).
     *
     * @return the favicon URL
     */
    public String getFavicon() {
        return favicon;
    }

    /**
     * Sets the favicon URL.
     *
     * @param favicon the favicon URL
     */
    public void setFavicon(String favicon) {
        this.favicon = favicon;
    }
}

// Made with Bob
