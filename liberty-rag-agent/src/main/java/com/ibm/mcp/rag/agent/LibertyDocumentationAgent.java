package com.ibm.mcp.rag.agent;

import com.ibm.mcp.rag.model.DocumentChunk;
import com.ibm.mcp.rag.model.RagQueryRequest;
import com.ibm.mcp.rag.model.RagQueryResponse;
import com.ibm.mcp.rag.service.DocumentCrawlerService;
import com.ibm.mcp.rag.service.EmbeddingService;
import com.ibm.mcp.rag.service.RagService;
import com.ibm.mcp.tavily.TavilyException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * Main agent for WebSphere Liberty documentation assistance using RAG.
 * 
 * <p>This agent provides high-level operations for:</p>
 * <ul>
 *   <li>Indexing WebSphere Liberty documentation</li>
 *   <li>Querying the documentation using natural language</li>
 *   <li>Managing the documentation knowledge base</li>
 * </ul>
 * 
 * <p>The agent orchestrates multiple services to provide a complete
 * RAG-based documentation assistance system:</p>
 * <ul>
 *   <li>{@link DocumentCrawlerService} - Crawls and extracts documentation</li>
 *   <li>{@link EmbeddingService} - Generates and stores embeddings</li>
 *   <li>{@link RagService} - Handles query processing and answer generation</li>
 * </ul>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * LibertyDocumentationAgent agent;
 * 
 * // Index documentation (one-time setup)
 * agent.indexDocumentation("https://www.ibm.com/docs/en/was-liberty/core");
 * 
 * // Query the documentation
 * RagQueryResponse response = agent.askQuestion("How do I configure SSL?");
 * System.out.println(response.getAnswer());
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see RagService
 * @see DocumentCrawlerService
 * @see EmbeddingService
 */
@ApplicationScoped
public class LibertyDocumentationAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(LibertyDocumentationAgent.class);
    
    /**
     * Default base URL for WebSphere Liberty Core documentation.
     */
    private static final String DEFAULT_LIBERTY_DOCS_URL = "https://www.ibm.com/docs/en/was-liberty/core";

    private static final String DEFAULT_LIBERTY_DOCS_PATH = "/docs/en/was-liberty/core.*";

    @Inject
    private RagService ragService;
    
    @Inject
    private DocumentCrawlerService crawlerService;
    
    @Inject
    private EmbeddingService embeddingService;
    
    /**
     * Default constructor for CDI.
     */
    public LibertyDocumentationAgent() {
    }
    
    /**
     * Constructor for testing with dependency injection.
     * 
     * @param ragService the RAG service
     * @param crawlerService the document crawler service
     * @param embeddingService the embedding service
     */
    public LibertyDocumentationAgent(RagService ragService,
                                    DocumentCrawlerService crawlerService,
                                    EmbeddingService embeddingService) {
        this.ragService = ragService;
        this.crawlerService = crawlerService;
        this.embeddingService = embeddingService;
    }
    
    /**
     * Indexes the WebSphere Liberty documentation by crawling, extracting,
     * and storing embeddings.
     * 
     * <p>This is a potentially long-running operation that should typically
     * be run once during initial setup or when documentation needs to be
     * refreshed.</p>
     * 
     * <p>The indexing process:</p>
     * <ol>
     *   <li>Crawls the documentation website</li>
     *   <li>Extracts and chunks the content</li>
     *   <li>Generates embeddings for each chunk</li>
     *   <li>Stores embeddings in the vector database</li>
     * </ol>
     * 
     * @return the number of document chunks indexed
     * @throws TavilyException if crawling fails
     * @throws IllegalStateException if required services are not available
     */
    public int indexDocumentation() throws TavilyException {
        return indexDocumentation(DEFAULT_LIBERTY_DOCS_URL, DEFAULT_LIBERTY_DOCS_PATH);
    }
    
    /**
     * Indexes documentation from a specific base URL.
     * 
     * @param baseUrl the base URL to start crawling from
     * @return the number of document chunks indexed
     * @throws TavilyException if crawling fails
     * @throws IllegalArgumentException if baseUrl is null or empty
     * @throws IllegalStateException if required services are not available
     */
    public int indexDocumentation(String baseUrl, String basePath) throws TavilyException {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be null or empty");
        }
        
        logger.info("Starting documentation indexing from: {}", baseUrl);
        long startTime = System.currentTimeMillis();
        
        try {
            // Step 1: Crawl and extract documentation
            logger.info("Crawling documentation...");
//            List<DocumentChunk> chunks = crawlerService.crawlDocumentation(baseUrl, basePath);
            Map<String, List<DocumentChunk>> chunksByUrl = crawlerService.crawlDocumentation(baseUrl, basePath);
            int numChunks = chunksByUrl.values().stream()
            	.mapToInt(chunks -> chunks.size())
            	.sum();
            logger.info("Extracted {} document chunks", numChunks);
            
            if (chunksByUrl.isEmpty()) {
                logger.warn("No document chunks extracted from {}", baseUrl);
                return 0;
            }
            
            // Step 2: Generate and store embeddings
            logger.info("Generating and storing embeddings...");
            for (String url : chunksByUrl.keySet()) {
            	List<DocumentChunk> chunks = chunksByUrl.get(url);
            	embeddingService.generateAndStoreEmbeddings(chunks);
            } // FOR

            
            long duration = System.currentTimeMillis() - startTime;
            logger.info(
            	"Documentation indexing completed: {} chunks in {} ms", 
                numChunks,
                duration
            );
            
            return numChunks;
            
        } catch (TavilyException e) {
            logger.error("Failed to crawl documentation: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Failed to index documentation: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to index documentation: " + e.getMessage(), e);
        }
    }
    
    /**
     * Asks a question about WebSphere Liberty and returns an answer based
     * on the indexed documentation.
     * 
     * <p>This method uses the RAG pipeline to retrieve relevant documentation
     * and generate a comprehensive answer.</p>
     * 
     * @param question the question to ask
     * @return the response containing the answer and sources
     * @throws IllegalArgumentException if question is null or empty
     * @throws IllegalStateException if the RAG service is not ready
     */
    public RagQueryResponse askQuestion(String question) {
        if (question == null || question.trim().isEmpty()) {
            throw new IllegalArgumentException("Question cannot be null or empty");
        }
        
        RagQueryRequest request = new RagQueryRequest(question);
        return askQuestion(request);
    }
    
    /**
     * Asks a question with custom query parameters.
     * 
     * @param request the query request with parameters
     * @return the response containing the answer and sources
     * @throws IllegalArgumentException if request is invalid
     * @throws IllegalStateException if the RAG service is not ready
     */
    public RagQueryResponse askQuestion(RagQueryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        if (!ragService.isReady()) {
            throw new IllegalStateException(
                "RAG service is not ready. Please ensure documentation is indexed " +
                "and all required services are configured."
            );
        }
        
        logger.info("Processing question: {}", request.getQuery());
        return ragService.query(request);
    }
    
    /**
     * Searches for documentation chunks similar to the given query without
     * generating an answer.
     * 
     * <p>This method is useful for exploring what documentation is available
     * or debugging the retrieval process.</p>
     * 
     * @param query the search query
     * @param maxResults the maximum number of results to return
     * @return a list of similar document chunks
     * @throws IllegalArgumentException if query is null or empty, or maxResults is less than 1
     */
    public List<DocumentChunk> searchDocumentation(String query, int maxResults) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be null or empty");
        }
        
        if (maxResults < 1) {
            throw new IllegalArgumentException("maxResults must be at least 1");
        }
        
        logger.debug("Searching documentation: query='{}', maxResults={}", query, maxResults);
        return embeddingService.findSimilar(query, maxResults);
    }
    
    /**
     * Checks if the agent is ready to answer questions.
     * 
     * <p>The agent is ready when:</p>
     * <ul>
     *   <li>The RAG service is initialized</li>
     *   <li>The vector store is available</li>
     *   <li>The chat model is configured</li>
     *   <li>Documentation has been indexed</li>
     * </ul>
     * 
     * @return true if the agent is ready to answer questions
     */
    public boolean isReady() {
        return ragService.isReady();
    }
    
    /**
     * Gets the status of the agent and its dependencies.
     * 
     * @return a status message describing the agent's state
     */
    public String getStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Liberty Documentation Agent Status:\n");
        status.append("  Ready: ").append(isReady()).append("\n");
        status.append("  ").append(ragService.getStatus()).append("\n");
        
        return status.toString();
    }
    
    /**
     * Gets information about the agent's capabilities and configuration.
     * 
     * @return an information message
     */
    public String getInfo() {
        return String.format(
            "WebSphere Liberty Documentation Agent\n" +
            "Version: 1.0.0\n" +
            "Default Documentation URL: %s\n" +
            "Max Chunk Size: %d characters\n" +
            "Chunk Overlap: %d characters\n" +
            "Status: %s",
            DEFAULT_LIBERTY_DOCS_URL,
            crawlerService.getMaxChunkSize(),
            crawlerService.getChunkOverlap(),
            isReady() ? "Ready" : "Not Ready"
        );
    }
}

// Made with Bob