package com.ibm.mcp.demo.services;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.websearch.SearchResponse;
import com.ibm.mcp.demo.model.websearch.SearchResult;

import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchOrganicResult;
import dev.langchain4j.web.search.WebSearchRequest;
import dev.langchain4j.web.search.WebSearchResults;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.validation.executable.ValidateOnExecution;

/**
 * Service class for interacting with the Tavily Search API.
 * Provides methods to search the web using Tavily's AI-powered search engine.
 */
@ApplicationScoped
@ValidateOnExecution
public class WebSearchService {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchService.class);
    private static final String BASE_URL = "https://api.tavily.com/search";
    private static final int TIMEOUT_SECONDS = 30;

    private HttpClient httpClient;
    private Jsonb jsonb;
    private String apiKey;
    private WebSearchEngine webSearchEngine;

    @PostConstruct
    public void init() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .build();
        this.jsonb = JsonbBuilder.create();
        
        // Get API key from environment variable
        this.apiKey = System.getenv("TAVILY_API_KEY");
        if (this.apiKey == null || this.apiKey.isEmpty()) {
            logger.warn("TAVILY_API_KEY environment variable is not set. API calls will fail.");
        }

        this.webSearchEngine = TavilyWebSearchEngine.builder()
            .apiKey(this.apiKey)
            .build();
    }

    /**
     * Search the web using Tavily API.
     *
     * @param query The search query (required)
     * @param searchDepth The depth of the search - "basic" or "advanced" (optional, default: "basic")
     * @param maxResults Maximum number of results to return (optional, default: 5)
     * @param includeAnswer Whether to include an AI-generated answer (optional, default: false)
     * @param includeRawContent Whether to include raw HTML content (optional, default: false)
     * @param includeImages Whether to include related images (optional, default: false)
     * @param includeDomains List of domains to specifically include (optional, comma-separated)
     * @param excludeDomains List of domains to exclude (optional, comma-separated)
     * @return SearchResponse containing the search results
     * @throws IOException if the API call fails
     * @throws InterruptedException if the request is interrupted
     */
    public SearchResponse search(
        String query,
        String searchDepth,
        Integer maxResults,
        Boolean includeAnswer,
        Boolean includeRawContent,
        Boolean includeImages,
        String includeDomains,
        String excludeDomains
    ) throws IOException, InterruptedException {
        
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query parameter is required");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("api_key", apiKey);
        requestBody.put("query", query);
        
        if (searchDepth != null && !searchDepth.isEmpty()) {
            requestBody.put("search_depth", searchDepth);
        }
        if (maxResults != null) {
            requestBody.put("max_results", maxResults);
        }
        if (includeAnswer != null) {
            requestBody.put("include_answer", includeAnswer);
        }
        if (includeRawContent != null) {
            requestBody.put("include_raw_content", includeRawContent);
        }
        if (includeImages != null) {
            requestBody.put("include_images", includeImages);
        }
        if (includeDomains != null && !includeDomains.isEmpty()) {
            requestBody.put("include_domains", includeDomains.split(","));
        }
        if (excludeDomains != null && !excludeDomains.isEmpty()) {
            requestBody.put("exclude_domains", excludeDomains.split(","));
        }

        String requestBodyJson = jsonb.toJson(requestBody);
        logger.debug("Calling Tavily search API with query: {}", query);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL))
            .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBodyJson))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            logger.error(
                "Tavily API returned status code: {} with body: {}", 
                response.statusCode(),
                response.body()
            );
            throw new IOException("Tavily API request failed with status code: " + response.statusCode());
        }

        logger.debug("Tavily API response: {}", response.body());
        
        try {
            return jsonb.fromJson(response.body(), SearchResponse.class);
        } catch (Exception e) {
            logger.error("Failed to parse Tavily API response", e);
            throw new IOException("Failed to parse Tavily API response: " + e.getMessage(), e);
        }
    }

    public SearchResponse search2(
        String query,
        String searchDepth,
        Integer maxResults,
        Boolean includeAnswer,
        Boolean includeRawContent,
        Boolean includeImages,
        String includeDomains,
        String excludeDomains
    ) throws IOException, InterruptedException {
        WebSearchRequest request = WebSearchRequest.builder()
            .searchTerms(query)
            .maxResults(maxResults)
            .build();
        
        WebSearchResults results = webSearchEngine.search(request);

        SearchResponse response = new SearchResponse();

        logger.debug("Tavily search information: {}", results.searchInformation());
        logger.debug("Tavily search metadata: {}", results.searchMetadata());
                
        List<SearchResult> searchResults = new ArrayList<>();
        if (results.results() != null && !results.results().isEmpty()) {
            logger.debug("Found {} results", results.results().size());
            for (WebSearchOrganicResult result : results.results()) {
                SearchResult searchResult = new SearchResult();
                searchResult.setTitle(result.title());
                searchResult.setUrl(result.url().toString());
                searchResult.setContent(result.content());
                searchResult.setScore(Double.parseDouble(result.metadata().get("score")));
                searchResults.add(searchResult);
            }
        }

        response.setResults(searchResults);

        return response;
    }

    /**
     * Main method for testing the web search functionality.
     * Requires TAVILY_API_KEY environment variable to be set.
     *
     * Usage: java com.ibm.mcp.demo.tools.WebSearchTools
     */
    public static void main(String[] args) {
        System.out.println("=== Web Search Tools Test ===\n");
        
        // Check for API key
        String apiKey = System.getenv("TAVILY_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("ERROR: TAVILY_API_KEY environment variable is not set.");
            System.err.println("Please set it before running this test:");
            System.err.println("  export TAVILY_API_KEY=your_api_key_here");
            System.exit(1);
        }
        
        // Create service instance
        WebSearchService service = new WebSearchService();
        service.init();
        
        try {
            // Test 1: Basic search
            System.out.println("Test 1: Basic search for 'Java programming'");
            System.out.println("-------------------------------------------");
            SearchResponse response1 = service.search(
                "Java programming",
                "basic",
                3,
                false,
                false,
                false,
                null,
                null
            );
            printSearchResponse(response1);
            
            // Test 2: Advanced search with answer
            System.out.println("\nTest 2: Advanced search with AI answer");
            System.out.println("---------------------------------------");
            SearchResponse response2 = service.search(
                "What is Model Context Protocol?",
                "advanced",
                5,
                true,
                false,
                false,
                null,
                null
            );
            printSearchResponse(response2);
            
            // Test 3: Search with domain filtering
            System.out.println("\nTest 3: Search with domain filtering");
            System.out.println("------------------------------------");
            SearchResponse response3 = service.search(
                "OpenLiberty features",
                "basic",
                3,
                false,
                false,
                false,
                "openliberty.io,github.com",
                null
            );
            printSearchResponse(response3);
            
            System.out.println("\n=== All tests completed successfully ===");
            
        } catch (Exception e) {
            System.err.println("\nERROR during testing: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Helper method to print search response in a readable format.
     */
    private static void printSearchResponse(SearchResponse response) {
        System.out.println("Query: " + response.getQuery());
        
        if (response.getAnswer() != null && !response.getAnswer().isEmpty()) {
            System.out.println("\nAI Answer:");
            System.out.println(response.getAnswer());
        }
        
        if (response.getResults() != null && !response.getResults().isEmpty()) {
            System.out.println("\nResults (" + response.getResults().size() + " found):");
            int count = 1;
            for (var result : response.getResults()) {
                System.out.println("\n" + count + ". " + result.getTitle());
                System.out.println("   URL: " + result.getUrl());
                System.out.println("   Score: " + result.getScore());
                System.out.println("   Content: " +
                    (result.getContent().length() > 150
                        ? result.getContent().substring(0, 150) + "..."
                        : result.getContent()));
                count++;
            }
        }
        
        if (response.getResponseTime() != null) {
            System.out.println("\nResponse Time: " + response.getResponseTime() + "s");
        }
    }
}

// Made with Bob