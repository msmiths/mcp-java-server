package com.ibm.mcp.tavily.model.extract;

import java.util.List;

/**
 * Request object for the Tavily Extract API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/extract">Tavily Extract API</a>
 */
public class ExtractRequest {
    private Object urls;  // Can be String or List<String>
    private String query;
    private Integer chunksPerSource;
    private String extractDepth;
    private Boolean includeImages;
    private Boolean includeFavicon;
    private String format;
    private Double timeout;
    private Boolean includeUsage;

    /**
     * Default constructor.
     */
    public ExtractRequest() {
    }

    /**
     * Constructor with required URL parameter.
     *
     * @param url the URL to extract content from
     */
    public ExtractRequest(String url) {
        this.urls = url;
    }

    /**
     * Constructor with required URLs parameter.
     *
     * @param urls the list of URLs to extract content from
     */
    public ExtractRequest(List<String> urls) {
        this.urls = urls;
    }

    /**
     * Gets the URL(s) to extract content from.
     *
     * @return the URL or list of URLs
     */
    public Object getUrls() {
        return urls;
    }

    /**
     * Sets a single URL to extract content from.
     *
     * @param url the URL
     */
    public void setUrls(String url) {
        this.urls = url;
    }

    /**
     * Sets multiple URLs to extract content from.
     *
     * @param urls the list of URLs
     */
    public void setUrls(List<String> urls) {
        this.urls = urls;
    }

    /**
     * Gets the user intent query for reranking.
     *
     * @return the query
     */
    public String getQuery() {
        return query;
    }

    /**
     * Sets the user intent for reranking extracted content chunks.
     * When provided, chunks are reranked based on relevance to this query.
     *
     * @param query the query
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * Gets the maximum number of chunks per source.
     *
     * @return the chunks per source (1-5)
     */
    public Integer getChunksPerSource() {
        return chunksPerSource;
    }

    /**
     * Sets the maximum number of relevant chunks returned per source.
     * Available only when query is provided. Must be between 1 and 5.
     *
     * @param chunksPerSource the chunks per source (1-5)
     */
    public void setChunksPerSource(Integer chunksPerSource) {
        this.chunksPerSource = chunksPerSource;
    }

    /**
     * Gets the extraction depth.
     *
     * @return the extraction depth (basic, advanced)
     */
    public String getExtractDepth() {
        return extractDepth;
    }

    /**
     * Sets the depth of the extraction process.
     * "advanced" retrieves more data including tables and embedded content.
     * Options: "basic", "advanced"
     *
     * @param extractDepth the extraction depth
     */
    public void setExtractDepth(String extractDepth) {
        this.extractDepth = extractDepth;
    }

    /**
     * Gets whether to include images.
     *
     * @return true if images should be included
     */
    public Boolean getIncludeImages() {
        return includeImages;
    }

    /**
     * Sets whether to include a list of images extracted from the URLs.
     *
     * @param includeImages true to include images
     */
    public void setIncludeImages(Boolean includeImages) {
        this.includeImages = includeImages;
    }

    /**
     * Gets whether to include favicon URLs.
     *
     * @return true if favicons should be included
     */
    public Boolean getIncludeFavicon() {
        return includeFavicon;
    }

    /**
     * Sets whether to include the favicon URL for each result.
     *
     * @param includeFavicon true to include favicons
     */
    public void setIncludeFavicon(Boolean includeFavicon) {
        this.includeFavicon = includeFavicon;
    }

    /**
     * Gets the format of extracted content.
     *
     * @return the format (markdown, text)
     */
    public String getFormat() {
        return format;
    }

    /**
     * Sets the format of the extracted web page content.
     * Options: "markdown", "text"
     *
     * @param format the format
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * Gets the timeout in seconds.
     *
     * @return the timeout (1-60 seconds)
     */
    public Double getTimeout() {
        return timeout;
    }

    /**
     * Sets the maximum time in seconds to wait for URL extraction.
     * Must be between 1.0 and 60.0 seconds.
     *
     * @param timeout the timeout in seconds
     */
    public void setTimeout(Double timeout) {
        this.timeout = timeout;
    }

    /**
     * Gets whether to include usage information.
     *
     * @return true if usage information should be included
     */
    public Boolean getIncludeUsage() {
        return includeUsage;
    }

    /**
     * Sets whether to include credit usage information in the response.
     *
     * @param includeUsage true to include usage information
     */
    public void setIncludeUsage(Boolean includeUsage) {
        this.includeUsage = includeUsage;
    }
}

// Made with Bob
