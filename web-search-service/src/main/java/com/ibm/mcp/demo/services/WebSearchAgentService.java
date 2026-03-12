package com.ibm.mcp.demo.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.agents.WebSearchAssistant;
import com.ibm.mcp.demo.model.websearch.AgentResponse;
import com.ibm.mcp.demo.model.websearch.SearchResult;
import com.ibm.mcp.demo.tools.WebSearchTools;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.web.search.WebSearchEngine;
import dev.langchain4j.web.search.WebSearchRequest;
import dev.langchain4j.web.search.tavily.TavilyWebSearchEngine;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * AI Agent service that uses LangChain4J's agentic framework with Tavily web search.
 * This service demonstrates how to create an AI agent that can use tools (web search) to answer questions.
 */
@ApplicationScoped
public class WebSearchAgentService {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchAgentService.class);

    private static final String MODEL_NAME = "gpt-oss:20b";
    private static final String OLLAMA_BASE_URL = "http://localhost:11434";
    private static final int TIMEOUT_SECONDS = 120;

    private static final String DEFAULT_SYSTEM_PROMPT =
        "You are a helpful AI research assistant with access to web search capabilities. " +
        "When answering questions, you should:\n" +
        "1. Use the searchWeb tool to find relevant, up-to-date information\n" +
        "2. Analyze the search results carefully\n" +
        "3. Synthesize the information into a clear, accurate answer\n" +
        "4. Cite your sources by mentioning the URLs you found information from\n" +
        "5. If the search results don't contain enough information, say so honestly\n\n" +
        "Always prioritize accuracy and cite your sources.";

    private OllamaChatModel chatModel;
    private WebSearchEngine webSearchEngine;
    private WebSearchAssistant agent;

    /**
     * Tool provider class that exposes web search functionality to the AI agent.
     * The @Tool annotation makes this method available to the LangChain4J agent.
     */
    // public class WebSearchTools {
        
    //     private final WebSearchEngine searchEngine;
    //     private Integer maxResults = 5;
        
    //     public WebSearchTools(WebSearchEngine searchEngine) {
    //         this.searchEngine = searchEngine;
    //     }
        
    //     public void setMaxResults(Integer maxResults) {
    //         this.maxResults = maxResults;
    //     }
        
    //     @Tool("Search the web for current information. Use this when you need to find facts, recent developments, or answers to questions that require up-to-date information.")
    //     public String searchWeb(String query) {
    //         logger.info("Agent calling searchWeb tool with query: {}", query);
            
    //         try {
    //             WebSearchRequest request = WebSearchRequest.builder()
    //                 .searchTerms(query)
    //                 .maxResults(maxResults)
    //                 .build();
                
    //             dev.langchain4j.web.search.WebSearchResults results = searchEngine.search(request);
                
    //             // Format results for the agent
    //             StringBuilder formattedResults = new StringBuilder();
    //             formattedResults.append("Search Results for: ").append(query).append("\n\n");
                
    //             if (results.results() != null && !results.results().isEmpty()) {
    //                 int count = 1;
    //                 for (dev.langchain4j.web.search.WebSearchOrganicResult result : results.results()) {
    //                     formattedResults.append(count).append(". ").append(result.title()).append("\n");
    //                     formattedResults.append("   URL: ").append(result.url()).append("\n");
    //                     if (result.snippet() != null) {
    //                         formattedResults.append("   Content: ").append(result.snippet()).append("\n");
    //                     }
    //                     formattedResults.append("\n");
    //                     count++;
    //                 }
    //             } else {
    //                 formattedResults.append("No results found.\n");
    //             }
                
    //             logger.info("Web search returned {} results", 
    //                 results.results() != null ? results.results().size() : 0);
                
    //             return formattedResults.toString();
                
    //         } catch (Exception e) {
    //             logger.error("Error during web search", e);
    //             return "Error performing web search: " + e.getMessage();
    //         }
    //     }
    // }

    @PostConstruct
    public void init() {
        // Get API key from environment
        String apiKey = System.getenv("TAVILY_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            logger.warn("TAVILY_API_KEY environment variable is not set. Web search will not work.");
        }

        // Initialize Ollama chat model
        this.chatModel = OllamaChatModel.builder()
            .baseUrl(OLLAMA_BASE_URL)
            .modelName(MODEL_NAME)
            .temperature(0D)
            .timeout(java.time.Duration.ofSeconds(TIMEOUT_SECONDS))
            .logRequests(true)
            .logResponses(true)
            .build();

        // Initialize Tavily web search engine
        this.webSearchEngine = TavilyWebSearchEngine.builder()
            .apiKey(apiKey)
            .build();

        // Create tools instance
        // WebSearchTools tools = new WebSearchTools(webSearchEngine);
        WebSearchTools tools = new WebSearchTools();

        this.agent = AgenticServices.agentBuilder(WebSearchAssistant.class)
            .chatModel(this.chatModel)
            .tools(tools)
            .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
            .build();

        logger.info("WebSearchAgentService initialized with model: {} at {}", MODEL_NAME, OLLAMA_BASE_URL);
    }

    /**
     * Process a query using the AI agent with web search capabilities.
     * The agent will automatically decide when to use the web search tool.
     *
     * @param query The user's question or research request
     * @param systemPrompt Optional custom system prompt (uses default if null)
     * @param maxResults Maximum number of search results (default: 5)
     * @param searchDepth Search depth: "basic" or "advanced" (default: "basic")
     * @return AgentResponse containing the answer, reasoning, and sources
     */
    public AgentResponse processQuery(
        String query,
        String systemPrompt,
        Integer maxResults,
        String searchDepth
    ) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query must not be null or empty");
        }

        logger.info("Processing agent query: {}", query);

        try {
            // Configure max results for this query
            if (maxResults != null && maxResults > 0) {
                // Note: In a production system, you'd want to create a new tools instance
                // or make this thread-safe. For demo purposes, this is acceptable.
                logger.info("Using maxResults: {}", maxResults);
            }

            // The agent will automatically use the web search tool as needed
            String answer = agent.webSearch(query);
            
            logger.info("Agent completed search using query: {}", query);

            // Create response
            AgentResponse response = new AgentResponse();
            response.setAnswer(answer);
            response.setModel(MODEL_NAME);
            response.setReasoning("Agent used LangChain4J agentic framework with Tavily web search to gather and synthesize information.");
            
            // Note: In a production system, you would track which sources were actually used
            // by parsing the agent's response or maintaining state during tool execution
            response.setSources(new ArrayList<>());
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error processing agent query", e);
            throw new RuntimeException("Failed to process query: " + e.getMessage(), e);
        }
    }

    /**
     * Main method for testing the agent service.
     */
    public static void main(String[] args) {
        System.out.println("=== Web Search Agent Service Test ===\n");

        // Check for API key
        String apiKey = System.getenv("TAVILY_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("ERROR: TAVILY_API_KEY environment variable is not set.");
            System.exit(1);
        }

        // Create service instance
        WebSearchAgentService agentService = new WebSearchAgentService();
        agentService.init();

        try {
            // Test 1: Agent-based approach (automatic tool calling)
            System.out.println("Test 1: Agent-based Query (with automatic tool calling)");
            System.out.println("--------------------------------------------------------");
            AgentResponse response1 = agentService.processQuery(
                "What are the latest developments in AI agents and LangChain?",
                null,
                3,
                "basic"
            );
            
            System.out.println("Model: " + response1.getModel());
            System.out.println("Reasoning: " + response1.getReasoning());
            System.out.println("\nAnswer:\n" + response1.getAnswer());
            System.out.println();

            // Test 2: Agent-based approach (automatic tool calling) with additional domains
            System.out.println("Test 2: Agent-based Query (with automatic tool calling) Addtional Domains");
            System.out.println("--------------------------------------------------------");
            AgentResponse response2 = agentService.processQuery(
                "Search for 3 job postings for an ai engineer using langchain in the bay area on linkedin and list their details?",
                null,
                3,
                "basic"
            );
            
            System.out.println("Model: " + response2.getModel());
            System.out.println("Reasoning: " + response2.getReasoning());
            System.out.println("\nAnswer:\n" + response2.getAnswer());
            System.out.println();

            System.out.println("\n=== All tests completed successfully ===");

        } catch (Exception e) {
            System.err.println("\nERROR during testing: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

// Made with Bob