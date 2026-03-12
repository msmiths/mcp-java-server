package com.ibm.mcp.tavily.model.search;

import java.util.List;
import java.util.Map;

/**
 * Request object for the Tavily Search API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/search">Tavily Search API</a>
 */
public class SearchRequest {
    private String query;
    private String searchDepth;
    private Integer chunksPerSource;
    private Integer maxResults;
    private String topic;
    private String timeRange;
    private String startDate;
    private String endDate;
    private Object includeAnswer;
    private Object includeRawContent;
    private Boolean includeImages;
    private Boolean includeImageDescriptions;
    private Boolean includeFavicon;
    private List<String> includeDomains;
    private List<String> excludeDomains;
    private String country;
    private Boolean autoParameters;
    private Boolean exactMatch;
    private Boolean includeUsage;

    /**
     * Default constructor.
     */
    public SearchRequest() {
    }

    /**
     * Constructor with required query parameter.
     *
     * @param query the search query to execute
     */
    public SearchRequest(String query) {
        this.query = query;
    }

    // Getters and Setters

    /**
     * Gets the search query.
     *
     * @return the search query
     */
    public String getQuery() {
        return query;
    }

    /**
     * Sets the search query.
     *
     * @param query the search query to execute
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * Gets the search depth.
     *
     * @return the search depth (advanced, basic, fast, ultra-fast)
     */
    public String getSearchDepth() {
        return searchDepth;
    }

    /**
     * Sets the search depth. Controls the latency vs. relevance tradeoff.
     * Options: "advanced", "basic", "fast", "ultra-fast"
     *
     * @param searchDepth the search depth
     */
    public void setSearchDepth(String searchDepth) {
        this.searchDepth = searchDepth;
    }

    /**
     * Gets the maximum number of chunks per source.
     *
     * @return the chunks per source (1-3)
     */
    public Integer getChunksPerSource() {
        return chunksPerSource;
    }

    /**
     * Sets the maximum number of relevant chunks returned per source.
     * Available only when searchDepth is "advanced".
     *
     * @param chunksPerSource the chunks per source (1-3)
     */
    public void setChunksPerSource(Integer chunksPerSource) {
        this.chunksPerSource = chunksPerSource;
    }

    /**
     * Gets the maximum number of search results.
     *
     * @return the maximum results (0-20)
     */
    public Integer getMaxResults() {
        return maxResults;
    }

    /**
     * Sets the maximum number of search results to return.
     *
     * @param maxResults the maximum results (0-20)
     */
    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }

    /**
     * Gets the search topic category.
     *
     * @return the topic (general, news, finance)
     */
    public String getTopic() {
        return topic;
    }

    /**
     * Sets the category of the search.
     * Options: "general", "news", "finance"
     *
     * @param topic the search topic
     */
    public void setTopic(String topic) {
        this.topic = topic;
    }

    /**
     * Gets the time range filter.
     *
     * @return the time range (day, week, month, year)
     */
    public String getTimeRange() {
        return timeRange;
    }

    /**
     * Sets the time range back from current date to filter results.
     * Options: "day", "week", "month", "year", "d", "w", "m", "y"
     *
     * @param timeRange the time range
     */
    public void setTimeRange(String timeRange) {
        this.timeRange = timeRange;
    }

    /**
     * Gets the start date filter.
     *
     * @return the start date in YYYY-MM-DD format
     */
    public String getStartDate() {
        return startDate;
    }

    /**
     * Sets the start date filter. Returns all results after this date.
     * Format: YYYY-MM-DD
     *
     * @param startDate the start date
     */
    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    /**
     * Gets the end date filter.
     *
     * @return the end date in YYYY-MM-DD format
     */
    public String getEndDate() {
        return endDate;
    }

    /**
     * Sets the end date filter. Returns all results before this date.
     * Format: YYYY-MM-DD
     *
     * @param endDate the end date
     */
    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    /**
     * Gets the include answer setting.
     *
     * @return true/false or "basic"/"advanced"
     */
    public Object getIncludeAnswer() {
        return includeAnswer;
    }

    /**
     * Sets whether to include an LLM-generated answer.
     * Can be Boolean (true/false) or String ("basic"/"advanced")
     *
     * @param includeAnswer the include answer setting
     */
    public void setIncludeAnswer(Object includeAnswer) {
        this.includeAnswer = includeAnswer;
    }

    /**
     * Gets the include raw content setting.
     *
     * @return true/false or "markdown"/"text"
     */
    public Object getIncludeRawContent() {
        return includeRawContent;
    }

    /**
     * Sets whether to include raw content from search results.
     * Can be Boolean (true/false) or String ("markdown"/"text")
     *
     * @param includeRawContent the include raw content setting
     */
    public void setIncludeRawContent(Object includeRawContent) {
        this.includeRawContent = includeRawContent;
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
     * Sets whether to perform an image search and include results.
     *
     * @param includeImages true to include images
     */
    public void setIncludeImages(Boolean includeImages) {
        this.includeImages = includeImages;
    }

    /**
     * Gets whether to include image descriptions.
     *
     * @return true if image descriptions should be included
     */
    public Boolean getIncludeImageDescriptions() {
        return includeImageDescriptions;
    }

    /**
     * Sets whether to add descriptive text for each image.
     * Only applies when includeImages is true.
     *
     * @param includeImageDescriptions true to include image descriptions
     */
    public void setIncludeImageDescriptions(Boolean includeImageDescriptions) {
        this.includeImageDescriptions = includeImageDescriptions;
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
     * Gets the list of domains to include.
     *
     * @return list of domains to include
     */
    public List<String> getIncludeDomains() {
        return includeDomains;
    }

    /**
     * Sets domains to specifically include in search results.
     * Maximum 300 domains.
     *
     * @param includeDomains list of domains to include
     */
    public void setIncludeDomains(List<String> includeDomains) {
        this.includeDomains = includeDomains;
    }

    /**
     * Gets the list of domains to exclude.
     *
     * @return list of domains to exclude
     */
    public List<String> getExcludeDomains() {
        return excludeDomains;
    }

    /**
     * Sets domains to specifically exclude from search results.
     * Maximum 150 domains.
     *
     * @param excludeDomains list of domains to exclude
     */
    public void setExcludeDomains(List<String> excludeDomains) {
        this.excludeDomains = excludeDomains;
    }

    /**
     * Gets the country to boost results from.
     *
     * @return the country name
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets the country to boost search results from.
     * Available only if topic is "general".
     *
     * @param country the country name
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Gets whether auto parameters is enabled.
     *
     * @return true if auto parameters is enabled
     */
    public Boolean getAutoParameters() {
        return autoParameters;
    }

    /**
     * Sets whether Tavily should automatically configure search parameters.
     *
     * @param autoParameters true to enable auto parameters
     */
    public void setAutoParameters(Boolean autoParameters) {
        this.autoParameters = autoParameters;
    }

    /**
     * Gets whether exact match is enabled.
     *
     * @return true if exact match is enabled
     */
    public Boolean getExactMatch() {
        return exactMatch;
    }

    /**
     * Sets whether to ensure only results containing exact quoted phrases are returned.
     *
     * @param exactMatch true to enable exact match
     */
    public void setExactMatch(Boolean exactMatch) {
        this.exactMatch = exactMatch;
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
