package com.ibm.mcp.rag.startup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.rag.agent.LibertyDocumentationAgent;
import com.ibm.mcp.rag.model.DocumentChunk;
import com.ibm.mcp.rag.service.DocumentCrawlerService;
import com.ibm.mcp.rag.service.EmbeddingService;
import com.ibm.mcp.tavily.TavilyException;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;


/**
 * Startup singleton that automatically indexes WebSphere Liberty documentation when the application starts.
 * 
 * <p>This service runs once during application initialization to crawl the Liberty documentation website and populate
 * the vector store with embeddings. This ensures the RAG agent is ready to answer questions immediately after
 * startup.</p>
 * 
 * <p>The indexing process:</p>
 * <ol>
 *   <li>Checks if indexing is enabled via environment variable</li>
 *   <li>Crawls the Liberty documentation website</li>
 *   <li>Generates embeddings for all documentation chunks</li>
 *   <li>Stores embeddings in Pinecone vector database</li>
 * </ol>
 * 
 * <p>Configuration:</p>
 * <ul>
 *   <li>{@code LIBERTY_DOCS_AUTO_INDEX} - Set to "true" to enable auto-indexing (default: true)</li>
 *   <li>{@code LIBERTY_DOCS_BASE_URL} - Custom documentation URL (optional)</li>
 * </ul>
 * 
 * <p>Example configuration in server.env:</p>
 * <pre>
 * LIBERTY_DOCS_AUTO_INDEX=true
 * LIBERTY_DOCS_BASE_URL=https://www.ibm.com/docs/en/was-liberty/core
 * </pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see LibertyDocumentationAgent
 */
@Singleton
@Startup
public class DocumentationIndexingStartup {
    
    private static final Logger logger = LoggerFactory.getLogger(DocumentationIndexingStartup.class);
    
    /**
     * Environment variable to control whether auto-indexing is enabled.
     */
    private static final String AUTO_INDEX_ENV = "LIBERTY_DOCS_AUTO_INDEX";
    
    /**
     * Environment variable to specify a custom documentation base URL.
     */
    private static final String BASE_URL_ENV = "LIBERTY_DOCS_BASE_URL";

    /**
     * Environment variable to specify a custom documentation base path.
     */
    private static final String BASE_PATH_ENV = "LIBERTY_DOCS_BASE_PATH";

    /**
     * Default base URL for WebSphere Liberty documentation.
     */
    private static final String DEFAULT_BASE_URL = "https://www.ibm.com/docs/en/was-liberty/core";

    /**
     * Default base URL for WebSphere Liberty documentation.
     */
    private static final String DEFAULT_BASE_PATH = "/docs/en/was-liberty/core.*";

    /**
     * Flag indicating whether indexing has been completed.
     */
    private volatile boolean indexingCompleted = false;
    
    /**
     * Flag indicating whether indexing is currently in progress.
     */
    private volatile boolean indexingInProgress = false;
    
    /**
     * The number of chunks that were indexed.
     */
    private int chunksIndexed = 0;
    
    /**
     * Any error that occurred during indexing.
     */
    private Exception indexingError = null;

    @Inject
    private EmbeddingService embeddingService;

    @Inject
    private DocumentCrawlerService crawlerService;

    /**
     * Default constructor for CDI.
     */
    public DocumentationIndexingStartup() {
    }
    
    /**
     * Initializes the documentation indexing process during application startup.
     * 
     * <p>This method is called automatically by the container after the bean
     * is constructed and dependencies are injected.</p>
     * 
     * <p>The indexing runs asynchronously to avoid blocking application startup.
     * The application will be available for queries even while indexing is in
     * progress, though answers may be limited until indexing completes.</p>
     */
    @PostConstruct
    public void initialize() {
        logger.info("Documentation indexing startup service initialized");
        
        // Check if auto-indexing is enabled
        boolean autoIndexEnabled = isAutoIndexEnabled();
        
        if (!autoIndexEnabled) {
            logger.info("Auto-indexing is disabled. Set {}=true to enable.", AUTO_INDEX_ENV);
            return;
        }
        
        // Get the base URL and path for the documentation
        String baseUrl = getBaseUrl();
        String basePath = getBasePath();
        
        logger.info("Auto-indexing is enabled. Starting documentation indexing from: {}", baseUrl);
        logger.warn("Documentation indexing may take 10-30 minutes. The application will be available during this time.");
        
        // Start indexing in a separate thread to avoid blocking startup
        Thread indexingThread = new Thread(() -> {
			try {
				performIndexing(baseUrl, basePath);
			} catch (TavilyException e) {
	            logger.error("Exception occurred when indexing the WebSphere Liberty documentation.", e);
	            throw new RuntimeException("Failed to index documentation: " + e.getMessage(), e);
			}
		});
        indexingThread.setName("liberty-docs-indexing");
        indexingThread.setDaemon(false); // Keep running even if main thread exits
        indexingThread.start();
    }
    
    /**
     * Indexes documentation from the specified base URL.
     * 
     * @param baseUrl
     *          the base URL to start crawling from
     * @return void
     * @throws TavilyException if crawling fails
     * @throws IllegalArgumentException if baseUrl is null or empty
     */
    private void performIndexing(String baseUrl, String basePath) throws TavilyException {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be null or empty");
        }

        logger.info("Starting documentation indexing from: {}", baseUrl);
        indexingInProgress = true;
        long startTime = System.currentTimeMillis();
        
        try {
            // Step 1: Crawl and extract documentation
            logger.info("Crawling documentation...");
//            List<DocumentChunk> chunks = crawlerService.crawlDocumentation(baseUrl, basePath);
            Map<String, List<DocumentChunk>> chunksByUrl = crawlerService.crawlDocumentation(baseUrl, basePath);
            
            int numChunks = chunksByUrl.values().stream()
            	.mapToInt(chunks -> chunks.size())
            	.sum();
            logger.info(
            	"Extracted a total of {} chunks from {} URLs",
            	numChunks,
                chunksByUrl.size()
            );
//            logger.info("Extracted {} document chunks", chunks.size());

            /*
             * Process the chunks for each URL individually. This avoids errors similar to the following when 
             * attempting to insert all of the embeddings into the vector store in one go:
             * 
             *     OUT_OF_RANGE: Error, decoded message length too large: found 11670834 bytes, the limit is:
             *     4194304 bytes
             */
            for (String url : chunksByUrl.keySet()) {
            	List<DocumentChunk> chunks = chunksByUrl.get(url);
            	
                // Step 2: Check the vector store for matching chunks. Filter out chunks that already exist.
                logger.info("Filtering out existing chunks...");
                List<DocumentChunk> newChunks = new ArrayList<>();
            	for (DocumentChunk chunk : chunks) {
                    List<EmbeddingMatch<TextSegment>> matches = embeddingService.findSimilarWithScores(
                        chunk.getContent(), 
                        1
                    );
                    logger.info("Found {} matches for chunk", matches.size());
                   
                    if (!matches.isEmpty() && matches.get(0).score() > 0.99) {
                        logger.info("Found existing chunk with score {}... ignoring chunk", matches.get(0).score());
                    } else {
                        logger.info("No good match for chunk... adding to vector store");
                        newChunks.add(chunk);
                    }
            	} // FOR

            	
                // Step 3: Generate and store embeddings
            	if (!newChunks.isEmpty()) {
            		logger.info(
        				"Found {} new chunks for URL {}",
        				newChunks.size(),
        				url
     				);
            		logger.info("Generating and storing embeddings...");
//            		embeddingService.generateAndStoreEmbeddings(newChunks);
            	} else {
                    logger.info("No new chunks to add for URL {}", url);
            	}
            } // FOR
            
//            if (!chunks.isEmpty()) {
//                // Step 2: Check the vector store for matching chunks. Filter out chunks that already exist.
//                logger.info("Filtering out existing chunks...");
//                List<DocumentChunk> newChunks = new ArrayList<>();
//            	for (DocumentChunk chunk : chunks) {
//                    List<EmbeddingMatch<TextSegment>> matches = embeddingService.findSimilarWithScores(
//                        chunk.getContent(), 
//                        1
//                    );
//                    logger.info("Found {} matches for chunk", matches.size());
//                   
//                    if (!matches.isEmpty() && matches.get(0).score() > 0.99) {
//                        logger.info("Found existing chunk with score {}... ignoring chunk", matches.get(0).score());
//                    } else {
//                        logger.info("No good match for chunk... adding to vector store");
//                        newChunks.add(chunk);
//                    }
//            	} // FOR
//
//            	
//                // Step 3: Generate and store embeddings
//                logger.info("Generating and storing embeddings...");
//                embeddingService.generateAndStoreEmbeddings(newChunks);
//            } else {
//                logger.warn("No document chunks extracted from {}", baseUrl);
//            }
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info(
                "Documentation indexing completed: {} chunks in {} ms", 
                numChunks,
                duration
            );

            indexingCompleted = true;
        } catch (TavilyException e) {
            logger.error("Failed to crawl documentation: {}", e.getMessage(), e);
            logger.error("The RAG agent will not be able to answer questions until indexing succeeds.");
            throw e;
        } catch (Exception e) {
            logger.error("Failed to index documentation: {}", e.getMessage(), e);
            logger.error("The RAG agent will not be able to answer questions until indexing succeeds.");
            throw new RuntimeException("Failed to index documentation: " + e.getMessage(), e);
        } finally {
            indexingInProgress = false;
        }
    }
    
    /**
     * Checks if auto-indexing is enabled via environment variable.
     * 
     * @return true if auto-indexing is enabled, false otherwise
     */
    private boolean isAutoIndexEnabled() {
        String value = System.getenv(AUTO_INDEX_ENV);
        
        // Default to true if not specified
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        
        return Boolean.parseBoolean(value);
    }
    
    /**
     * Gets the base URL for documentation from environment variable or uses default.
     * 
     * @return the base URL to crawl
     */
    private String getBaseUrl() {
        String value = System.getenv(BASE_URL_ENV);
        
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        
        return DEFAULT_BASE_URL;
    }

    /**
     * Gets the base path for documentation from environment variable or uses default.
     * 
     * @return the base path to crawl
     */
    private String getBasePath() {
        String value = System.getenv(BASE_PATH_ENV);
        
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        
        return DEFAULT_BASE_PATH;
    }

    /**
     * Checks if indexing has been completed.
     * 
     * @return true if indexing is complete, false otherwise
     */
    public boolean isIndexingCompleted() {
        return indexingCompleted;
    }
    
    /**
     * Checks if indexing is currently in progress.
     * 
     * @return true if indexing is in progress, false otherwise
     */
    public boolean isIndexingInProgress() {
        return indexingInProgress;
    }
    
    /**
     * Gets the number of chunks that were indexed.
     * 
     * @return the number of indexed chunks, or 0 if indexing hasn't completed
     */
    public int getChunksIndexed() {
        return chunksIndexed;
    }
    
    /**
     * Gets any error that occurred during indexing.
     * 
     * @return the indexing error, or null if no error occurred
     */
    public Exception getIndexingError() {
        return indexingError;
    }
    
    /**
     * Gets the status of the indexing process.
     * 
     * @return a status message describing the current state
     */
    public String getStatus() {
        if (indexingCompleted) {
            return String.format("Indexing completed: %d chunks indexed", chunksIndexed);
        } else if (indexingInProgress) {
            return "Indexing in progress...";
        } else if (indexingError != null) {
            return "Indexing failed: " + indexingError.getMessage();
        } else {
            return "Indexing not started";
        }
    }
}

// Made with Bob