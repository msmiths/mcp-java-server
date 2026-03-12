package com.ibm.mcp.tavily.model.search;

/**
 * Represents a single search result from the Tavily Search API.
 */
public class SearchResult {
    private String title;
    private String url;
    private String content;
    private Double score;
    private String rawContent;
    private String favicon;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public SearchResult() {
    }

    /**
     * Gets the title of the search result.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the search result.
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the URL of the search result.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL of the search result.
     *
     * @param url the URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the content snippet of the search result.
     *
     * @return the content snippet
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the content snippet of the search result.
     *
     * @param content the content snippet
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets the relevance score of the search result.
     *
     * @return the relevance score
     */
    public Double getScore() {
        return score;
    }

    /**
     * Sets the relevance score of the search result.
     *
     * @param score the relevance score
     */
    public void setScore(Double score) {
        this.score = score;
    }

    /**
     * Gets the raw content of the page (if requested).
     *
     * @return the raw content
     */
    public String getRawContent() {
        return rawContent;
    }

    /**
     * Sets the raw content of the page.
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
