package com.ibm.mcp.tavily.model.crawl;

import java.util.List;

/**
 * Request object for the Tavily Crawl API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/crawl">Tavily Crawl API</a>
 */
public class CrawlRequest {
    private String url;
    private String instructions;
    private Integer chunksPerSource;
    private Integer maxDepth;
    private Integer maxBreadth;
    private Integer limit;
    private List<String> selectPaths;
    private List<String> selectDomains;
    private List<String> excludePaths;
    private List<String> excludeDomains;
    private Boolean allowExternal;
    private Boolean includeImages;
    private String extractDepth;
    private String format;
    private Boolean includeFavicon;
    private Double timeout;
    private Boolean includeUsage;

    /**
     * Default constructor.
     */
    public CrawlRequest() {
    }

    /**
     * Constructor with required URL parameter.
     *
     * @param url the root URL to begin the crawl
     */
    public CrawlRequest(String url) {
        this.url = url;
    }

    /**
     * Gets the root URL to begin the crawl.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the root URL to begin the crawl.
     *
     * @param url the URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the natural language instructions for the crawler.
     *
     * @return the instructions
     */
    public String getInstructions() {
        return instructions;
    }

    /**
     * Sets natural language instructions for the crawler.
     * When specified, the mapping cost increases to 2 API credits per 10 successful pages.
     *
     * @param instructions the instructions
     */
    public void setInstructions(String instructions) {
        this.instructions = instructions;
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
     * Available only when instructions are provided. Must be between 1 and 5.
     *
     * @param chunksPerSource the chunks per source (1-5)
     */
    public void setChunksPerSource(Integer chunksPerSource) {
        this.chunksPerSource = chunksPerSource;
    }

    /**
     * Gets the maximum depth of the crawl.
     *
     * @return the max depth (1-5)
     */
    public Integer getMaxDepth() {
        return maxDepth;
    }

    /**
     * Sets the max depth of the crawl.
     * Defines how far from the base URL the crawler can explore.
     *
     * @param maxDepth the max depth (1-5)
     */
    public void setMaxDepth(Integer maxDepth) {
        this.maxDepth = maxDepth;
    }

    /**
     * Gets the maximum breadth per level.
     *
     * @return the max breadth (1-500)
     */
    public Integer getMaxBreadth() {
        return maxBreadth;
    }

    /**
     * Sets the max number of links to follow per level of the tree.
     *
     * @param maxBreadth the max breadth (1-500)
     */
    public void setMaxBreadth(Integer maxBreadth) {
        this.maxBreadth = maxBreadth;
    }

    /**
     * Gets the total limit of links to process.
     *
     * @return the limit
     */
    public Integer getLimit() {
        return limit;
    }

    /**
     * Sets the total number of links the crawler will process before stopping.
     *
     * @param limit the limit
     */
    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    /**
     * Gets the regex patterns to select specific URL paths.
     *
     * @return the select paths patterns
     */
    public List<String> getSelectPaths() {
        return selectPaths;
    }

    /**
     * Sets regex patterns to select only URLs with specific path patterns.
     *
     * @param selectPaths the select paths patterns
     */
    public void setSelectPaths(List<String> selectPaths) {
        this.selectPaths = selectPaths;
    }

    /**
     * Gets the regex patterns to select specific domains.
     *
     * @return the select domains patterns
     */
    public List<String> getSelectDomains() {
        return selectDomains;
    }

    /**
     * Sets regex patterns to select crawling to specific domains or subdomains.
     *
     * @param selectDomains the select domains patterns
     */
    public void setSelectDomains(List<String> selectDomains) {
        this.selectDomains = selectDomains;
    }

    /**
     * Gets the regex patterns to exclude specific URL paths.
     *
     * @return the exclude paths patterns
     */
    public List<String> getExcludePaths() {
        return excludePaths;
    }

    /**
     * Sets regex patterns to exclude URLs with specific path patterns.
     *
     * @param excludePaths the exclude paths patterns
     */
    public void setExcludePaths(List<String> excludePaths) {
        this.excludePaths = excludePaths;
    }

    /**
     * Gets the regex patterns to exclude specific domains.
     *
     * @return the exclude domains patterns
     */
    public List<String> getExcludeDomains() {
        return excludeDomains;
    }

    /**
     * Sets regex patterns to exclude specific domains or subdomains from crawling.
     *
     * @param excludeDomains the exclude domains patterns
     */
    public void setExcludeDomains(List<String> excludeDomains) {
        this.excludeDomains = excludeDomains;
    }

    /**
     * Gets whether to include external domain links.
     *
     * @return true if external links should be included
     */
    public Boolean getAllowExternal() {
        return allowExternal;
    }

    /**
     * Sets whether to include external domain links in the final results list.
     *
     * @param allowExternal true to include external links
     */
    public void setAllowExternal(Boolean allowExternal) {
        this.allowExternal = allowExternal;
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
     * Sets whether to include images in the crawl results.
     *
     * @param includeImages true to include images
     */
    public void setIncludeImages(Boolean includeImages) {
        this.includeImages = includeImages;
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
     * Options: "basic", "advanced"
     *
     * @param extractDepth the extraction depth
     */
    public void setExtractDepth(String extractDepth) {
        this.extractDepth = extractDepth;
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
     * Gets the timeout in seconds.
     *
     * @return the timeout (10-150 seconds)
     */
    public Double getTimeout() {
        return timeout;
    }

    /**
     * Sets the maximum time in seconds to wait for the crawl operation.
     * Must be between 10 and 150 seconds.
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
