package com.ibm.mcp.demo.tools;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.websearch.SearchResponse;
import com.ibm.mcp.demo.services.WebSearchService;

import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * MCP Tools for accessing Tavily Search API functionality.
 * Provides tools for searching the web using AI-powered search.
 */
@ApplicationScoped
public class WebSearchTools {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchTools.class);

    @Inject
    private WebSearchService webSearchService;

    public WebSearchTools() {
        // Account for tests running outside of a JavaEE container
        if (webSearchService == null) {
            webSearchService = new WebSearchService();
            webSearchService.init();
        }
    }

    /**
     * Search the web using Tavily's AI-powered search engine.
     * 
     * @param query The search query (required)
     * @param searchDepth The depth of the search - "basic" for quick results or "advanced" for comprehensive search (optional, default: "basic")
     * @param maxResults Maximum number of results to return (optional, 1-20, default: 5)
     * @param includeAnswer Whether to include an AI-generated answer to the query (optional, default: false)
     * @param includeRawContent Whether to include raw HTML content from pages (optional, default: false)
     * @param includeImages Whether to include related images in results (optional, default: false)
     * @param includeDomains Comma-separated list of domains to specifically include in search (optional, e.g., "wikipedia.org,github.com")
     * @param excludeDomains Comma-separated list of domains to exclude from search (optional, e.g., "example.com,spam.com")
     * @return SearchResponse containing search results, optional answer, and metadata
     */
    @dev.langchain4j.agent.tool.Tool(
        name = "web_search",
        value = "Search the internet using Tavily's AI-powered search engine. " +
                "Returns relevant web pages with titles, URLs, content snippets, and relevance scores. " +
                "Supports advanced filtering by domain, search depth control, and optional AI-generated answers. " +
                "Use 'basic' search depth for quick results or 'advanced' for comprehensive research. " +
                "Can optionally include images and raw HTML content from pages."
    )
    @Tool(
        name = "web_search",
        title = "Search the web",
        description = "Search the internet using Tavily's AI-powered search engine. " +
                      "Returns relevant web pages with titles, URLs, content snippets, and relevance scores. " +
                      "Supports advanced filtering by domain, search depth control, and optional AI-generated answers. " +
                      "Use 'basic' search depth for quick results or 'advanced' for comprehensive research. " +
                      "Can optionally include images and raw HTML content from pages."
    )
    public SearchResponse webSearch(
        @ToolArg(
            name = "query",
            description = "The search query string. This is what you want to search for on the internet. " +
                          "Can be a question, keywords, or a phrase. The AI will find the most relevant results."
        )
        String query,
        @ToolArg(
            name = "searchDepth",
            description = "The depth of the search. Options:\n" +
                          "- 'basic': Quick search with top results (faster, less comprehensive)\n" +
                          "- 'advanced': Deep search with more thorough results (slower, more comprehensive)\n" +
                          "Default is 'basic' if not specified."
        )
        String searchDepth,
        @ToolArg(
            name = "maxResults",
            description = "Maximum number of search results to return. Must be between 1 and 20. " +
                          "Default is 5 if not specified. More results take longer to retrieve."
        )
        Integer maxResults,
        @ToolArg(
            name = "includeAnswer",
            description = "Whether to include an AI-generated answer to your query based on the search results. " +
                          "Set to true to get a direct answer along with the search results. " +
                          "Default is false."
        )
        Boolean includeAnswer,
        @ToolArg(
            name = "includeRawContent",
            description = "Whether to include the raw HTML content from the web pages in the results. " +
                          "Useful if you need to parse or analyze the full page content. " +
                          "Default is false as it significantly increases response size."
        )
        Boolean includeRawContent,
        @ToolArg(
            name = "includeImages",
            description = "Whether to include related images in the search results. " +
                          "Set to true to get image URLs related to your query. " +
                          "Default is false."
        )
        Boolean includeImages,
        @ToolArg(
            name = "includeDomains",
            description = "Comma-separated list of domains to specifically include in the search. " +
                          "Only results from these domains will be returned. " +
                          "Example: 'wikipedia.org,github.com,stackoverflow.com'. " +
                          "Leave empty to search all domains."
        )
        String includeDomains,
        @ToolArg(
            name = "excludeDomains",
            description = "Comma-separated list of domains to exclude from the search. " +
                          "Results from these domains will be filtered out. " +
                          "Example: 'example.com,spam.com'. " +
                          "Leave empty to not exclude any domains."
        )
        String excludeDomains
    ) {
        
        logger.info(
            "Searching web with query: {}, depth: {}, maxResults: {}", 
            query,
            searchDepth,
            maxResults
        );
        
        try {
            SearchResponse response = webSearchService.search(
                query,
                searchDepth,
                maxResults,
                includeAnswer,
                includeRawContent,
                includeImages,
                includeDomains,
                excludeDomains
            );
            logger.info("Found {} results for query: {}", 
                response.getResults() != null ? response.getResults().size() : 0,
                query
            );
            return response;
        } catch (IOException | InterruptedException e) {
            logger.error("Error searching web", e);
            throw new RuntimeException("Failed to search web: " + e.getMessage(), e);
        }
    }
}

// Made with Bob