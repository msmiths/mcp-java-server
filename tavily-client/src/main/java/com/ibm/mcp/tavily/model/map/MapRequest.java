package com.ibm.mcp.tavily.model.map;

import java.util.List;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * Request object for the Tavily Map API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/map">Tavily Map API</a>
 */
public class MapRequest {
    private String url;
    private String instructions;
    @JsonbProperty("max_depth")
    private Integer maxDepth;
    @JsonbProperty("max_breadth")
    private Integer maxBreadth;
    private Integer limit;
    @JsonbProperty("select_paths")
    private List<String> selectPaths;
    @JsonbProperty("select_domains")
    private List<String> selectDomains;
    @JsonbProperty("exclude_paths")
    private List<String> excludePaths;
    @JsonbProperty("exclude_domains")
    private List<String> excludeDomains;
    @JsonbProperty("allow_external")
    private Boolean allowExternal;
    private Double timeout;
    @JsonbProperty("include_usage")
    private Boolean includeUsage;

    /**
     * Default constructor.
     */
    public MapRequest() {
    }

    /**
     * Constructor with required URL parameter.
     *
     * @param url the root URL to begin the mapping
     */
    public MapRequest(String url) {
        this.url = url;
    }

    /**
     * Gets the root URL to begin the mapping.
     *
     * @return the URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the root URL to begin the mapping.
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
     * When specified, the cost increases to 2 API credits per 10 successful pages.
     *
     * @param instructions the instructions
     */
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    /**
     * Gets the maximum depth of the mapping.
     *
     * @return the max depth (1-5)
     */
    public Integer getMaxDepth() {
        return maxDepth;
    }

    /**
     * Sets the max depth of the mapping.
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
     * Gets the timeout in seconds.
     *
     * @return the timeout (10-150 seconds)
     */
    public Double getTimeout() {
        return timeout;
    }

    /**
     * Sets the maximum time in seconds to wait for the map operation.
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
