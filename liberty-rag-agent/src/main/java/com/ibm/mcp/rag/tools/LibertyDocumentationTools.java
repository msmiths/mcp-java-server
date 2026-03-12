package com.ibm.mcp.rag.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.rag.model.RagQueryRequest;
import com.ibm.mcp.rag.model.RagQueryResponse;
import com.ibm.mcp.rag.service.RagService;

import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * MCP Tools for accessing Tavily Search API functionality.
 * Provides tools for searching the web using AI-powered search.
 */
@ApplicationScoped
public class LibertyDocumentationTools {

    private static final Logger logger = LoggerFactory.getLogger(LibertyDocumentationTools.class);

    @Inject
    private RagService ragService;

    public LibertyDocumentationTools() {
        // Account for tests running outside of a JavaEE container
        if (ragService == null) {
        	ragService = new RagService();
        }
    }

    /**
     * Search the web using Tavily's AI-powered search engine.
     * 
     * @param query
     * 			The search query (required)
     * @param maxResults
     * 			Maximum number of results to return (optional, 1-20, default: 5)
     * @param includeSources
     * 			Whether to include the sources used to generate the answer(optional, default: true)
     * @param categoryFilter
     * 			Filter the source documents using the specified category
     * @return RagQueryResponse
     * 			Response containing the answer and sources, if requested
     */
//    @dev.langchain4j.agent.tool.Tool(
//        name = "liberty_documentation_search",
//        value = "Search the Liberty documentation using indices stored in a vector store. " +
//                "Returns the answer with the option to include the list of sources used to generate the answer. " +
//                "Source references will includes the title, URL, category and relevance score. " +
//                "Supports the ability to filter the source pages by category. "
//    )
    @Tool(
        name = "liberty_documentation_search",
        title = "Search the Liberty documentation",
        description = "Search the Liberty documentation using indices stored in a vector store. " +
                      "Returns the answer with the option to include the list of sources used to generate the answer. " +
                      "Source references will includes the title, URL, category and relevance score. " +
                      "Supports the ability to filter the source pages by category. "
    )
    public RagQueryResponse searchLiberyDocumentation(
        @ToolArg(
            name = "query",
            description = "The search query string. This is what you want to search for in the Liberty documentation. "
               			+ "Can be a question, keywords, or a phrase. The AI will find the most relevant results."
        )
        String query,
        @ToolArg(
            name = "maxResults",
            description = "Maximum number of search results to return. Must be between 1 and 20. " +
                          "Default is 5 if not specified. More results take longer to retrieve."
        )
        Integer maxResults,
        @ToolArg(
            name = "includeSources",
            description = "Whether to include the sources for the AI-generated answer in the response. "
            			+ "Default is true."
        )
        Boolean includeSources,
        @ToolArg(
            name = "categoryFilter",
            description = "The category to use when filtering the results."
        )
        String categoryFilter
    ) {
        
        logger.info(
            "Searching Liberty documentation with query: {}, maxResults: {}, category: {}", 
            query,
            maxResults,
            categoryFilter
        );
        
        try {
        	RagQueryRequest request = new RagQueryRequest(query);
        	RagQueryResponse response = ragService.query(request);

        	logger.info("Found {} sources for query: {}",
        		response.getSources() != null ? response.getSources().size() : 0,
                response.getQuery()
            );
        	logger.info("Answer: {}", response.getAnswer());
            return response;
        } catch (Exception e) {
            logger.error("Error searching web", e);
            throw new RuntimeException("Failed to search Liberty documentation: " + e.getMessage(), e);
        }
    }
}

// Made with Bob