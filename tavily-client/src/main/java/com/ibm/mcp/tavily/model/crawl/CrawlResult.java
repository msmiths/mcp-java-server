package com.ibm.mcp.tavily.model.crawl;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * Represents a single crawl result from the Tavily Crawl API.
 */
public class CrawlResult {
    private String url;
    @JsonbProperty("raw_content")
    private String rawContent;
    private String favicon;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public CrawlResult() {
    }

    /**
     * Gets the URL that was crawled.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL that was crawled.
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
