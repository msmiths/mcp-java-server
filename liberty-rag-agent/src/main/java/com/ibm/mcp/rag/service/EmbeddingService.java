package com.ibm.mcp.rag.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.rag.model.DocumentChunk;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Service responsible for generating embeddings for document chunks and managing
 * their storage in a vector database.
 * 
 * <p>This service uses LangChain4J's embedding models to convert text into
 * high-dimensional vectors that capture semantic meaning. These embeddings
 * enable efficient similarity search for RAG operations.</p>
 * 
 * <p>The service supports:</p>
 * <ul>
 *   <li>Generating embeddings for individual document chunks</li>
 *   <li>Batch processing of multiple chunks</li>
 *   <li>Storing embeddings in a vector database</li>
 *   <li>Searching for similar documents based on query embeddings</li>
 * </ul>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * EmbeddingService embeddingService;
 * 
 * // Generate and store embeddings
 * embeddingService.generateAndStoreEmbeddings(documentChunks);
 * 
 * // Search for similar documents
 * List<DocumentChunk> results = embeddingService.findSimilar("How to configure SSL?", 5);
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see DocumentChunk
 * @see EmbeddingModel
 * @see EmbeddingStore
 */
@ApplicationScoped
public class EmbeddingService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmbeddingService.class);
    
    /**
     * The embedding model used to generate vector representations of text.
     * Uses the all-MiniLM-L6-v2 model which provides a good balance of
     * speed and quality for semantic search.
     */
    private EmbeddingModel embeddingModel;
    
    /**
     * The vector store for persisting and searching embeddings.
     * This will be injected or configured based on the deployment environment.
     */
    @Inject
    private EmbeddingStore<TextSegment> embeddingStore;
    
    /**
     * Default constructor for CDI.
     */
    public EmbeddingService() {
    }
    
    /**
     * Constructor for testing with dependency injection.
     * 
     * @param embeddingModel the embedding model to use
     * @param embeddingStore the embedding store to use
     */
    public EmbeddingService(
    	EmbeddingModel embeddingModel, 
        EmbeddingStore<TextSegment> embeddingStore
    ) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }
    
    /**
     * Initializes the embedding model after construction.
     * This method is called automatically by CDI after the bean is created.
     */
    @PostConstruct
    public void initialize() {
        if (embeddingModel == null) {
            logger.info("Initializing all-MiniLM-L6-v2 embedding model");
            embeddingModel = new AllMiniLmL6V2EmbeddingModel();
            logger.info("Embedding model initialized successfully");
        }
    }
    
    /**
     * Generates an embedding vector for a single text string.
     * 
     * <p>This method converts the input text into a high-dimensional vector
     * that captures its semantic meaning.</p>
     * 
     * @param text the text to embed
     * @return the embedding vector
     * @throws IllegalArgumentException if text is null or empty
     */
    public Embedding generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }
        
        logger.debug("Generating embedding for text of length {}", text.length());
        return embeddingModel.embed(text).content();
    }
    
    /**
     * Generates embeddings for a list of document chunks.
     * 
     * <p>This method processes multiple chunks efficiently by batching
     * the embedding generation operations.</p>
     * 
     * @param chunks the document chunks to embed
     * @return a list of embeddings corresponding to the input chunks
     * @throws IllegalArgumentException if chunks is null or empty
     */
    public List<Embedding> generateEmbeddings(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            throw new IllegalArgumentException("Chunks list cannot be null or empty");
        }
        
        logger.info("Generating embeddings for {} chunks", chunks.size());
        long startTime = System.currentTimeMillis();

        List<TextSegment> segments = chunks.stream()
            .map(this::createTextSegment)
            .collect(Collectors.toList());
        
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Generated {} embeddings in {} ms", embeddings.size(), duration);
        
        return embeddings;
    }
    
    /**
     * Generates embeddings for document chunks and stores them in the vector database.
     * 
     * <p>This method is the primary way to index documentation content for RAG.
     * It generates embeddings and associates them with metadata from the chunks.</p>
     * 
     * @param chunks the document chunks to process and store
     * @throws IllegalArgumentException if chunks is null or empty
     * @throws IllegalStateException if embedding store is not configured
     */
    public void generateAndStoreEmbeddings(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            throw new IllegalArgumentException("Chunks list cannot be null or empty");
        }
        
        if (embeddingStore == null) {
            throw new IllegalStateException("Embedding store is not configured");
        }
        
        logger.info("Generating and storing embeddings for {} chunks", chunks.size());
        long startTime = System.currentTimeMillis();
        
        // Generate embeddings
        List<Embedding> embeddings = generateEmbeddings(chunks);
        
        // Create text segments with metadata
        List<TextSegment> segments = chunks.stream()
            .map(this::createTextSegment)
            .collect(Collectors.toList());
        
        // Store embeddings with their associated segments
        embeddingStore.addAll(embeddings, segments);
        
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Stored {} embeddings in {} ms", embeddings.size(), duration);
    }
    
    /**
     * Searches for document chunks similar to the given query text.
     * 
     * <p>This method generates an embedding for the query and performs
     * a similarity search in the vector database to find the most relevant
     * document chunks.</p>
     * 
     * @param queryText the search query
     * @param maxResults the maximum number of results to return
     * @return a list of the most similar document chunks
     * @throws IllegalArgumentException if queryText is null or empty, or maxResults is less than 1
     * @throws IllegalStateException if embedding store is not configured
     */
    public List<DocumentChunk> findSimilar(String queryText, int maxResults) {
        if (queryText == null || queryText.trim().isEmpty()) {
            throw new IllegalArgumentException("Query text cannot be null or empty");
        }
        
        if (maxResults < 1) {
            throw new IllegalArgumentException("maxResults must be at least 1");
        }
        
        if (embeddingStore == null) {
            throw new IllegalStateException("Embedding store is not configured");
        }
        
        logger.debug("Searching for similar documents: query='{}', maxResults={}", 
                    queryText, maxResults);
        
        // Generate embedding for the query
        Embedding queryEmbedding = generateEmbedding(queryText);
        
        // Search for similar embeddings
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbedding)
            .maxResults(maxResults)
            .minScore(0.5) // Only return results with similarity score >= 0.5
            .build();
        
        EmbeddingSearchResult<TextSegment> searchResult = 
            embeddingStore.search(searchRequest);
        
        // Convert matches back to DocumentChunks
        List<DocumentChunk> results = new ArrayList<>();
        for (EmbeddingMatch<TextSegment> match : searchResult.matches()) {
            DocumentChunk chunk = extractDocumentChunk(match.embedded());
            if (chunk != null) {
                results.add(chunk);
            }
        }
        
        logger.debug("Found {} similar documents", results.size());
        return results;
    }
    
    /**
     * Searches for document chunks similar to the query with detailed match information.
     * 
     * <p>This method returns not just the matching chunks, but also their
     * similarity scores, which can be useful for ranking and filtering results.</p>
     * 
     * @param queryText the search query
     * @param maxResults the maximum number of results to return
     * @return a list of embedding matches with scores
     * @throws IllegalArgumentException if queryText is null or empty, or maxResults is less than 1
     * @throws IllegalStateException if embedding store is not configured
     */
    public List<EmbeddingMatch<TextSegment>> findSimilarWithScores(String queryText, int maxResults) {
        if (queryText == null || queryText.trim().isEmpty()) {
            throw new IllegalArgumentException("Query text cannot be null or empty");
        }
        
        if (maxResults < 1) {
            throw new IllegalArgumentException("maxResults must be at least 1");
        }
        
        if (embeddingStore == null) {
            throw new IllegalStateException("Embedding store is not configured");
        }
        
        logger.debug("Searching for similar documents with scores: query='{}', maxResults={}", 
                    queryText, maxResults);
        
        Embedding queryEmbedding = generateEmbedding(queryText);
        
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
            .queryEmbedding(queryEmbedding)
            .maxResults(maxResults)
            .minScore(0.5)
            .build();
        
        EmbeddingSearchResult<TextSegment> searchResult = 
            embeddingStore.search(searchRequest);
        
        return searchResult.matches();
    }
    
    /**
     * Creates a TextSegment from a DocumentChunk with embedded metadata.
     * 
     * @param chunk the document chunk to convert
     * @return a TextSegment with metadata
     */
    private TextSegment createTextSegment(DocumentChunk chunk) {
        return TextSegment.from(
            chunk.getContent(),
			Metadata.from(
				Map.of(
					"title", chunk.getTitle(),
					"sourceUrl", chunk.getSourceUrl(),
					"category", chunk.getCategory(),
					"chunkIndex", String.valueOf(chunk.getChunkIndex())
				)
			)
        );
    }
    
    /**
     * Extracts a DocumentChunk from a TextSegment.
     * 
     * @param segment the text segment to convert
     * @return a DocumentChunk, or null if conversion fails
     */
    private DocumentChunk extractDocumentChunk(TextSegment segment) {
        try {
            Metadata metadata = segment.metadata();
            
            return new DocumentChunk(
                metadata.getString("sourceUrl"),
                metadata.getString("title"),
                segment.text(),
                metadata.getString("category"),
                Integer.parseInt(metadata.getString("chunkIndex"))
            );
        } catch (Exception e) {
            logger.warn("Failed to extract DocumentChunk from TextSegment: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Sets the embedding store for this service.
     * 
     * @param embeddingStore the embedding store to use
     */
    public void setEmbeddingStore(EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingStore = embeddingStore;
    }
    
    /**
     * Gets the embedding model used by this service.
     * 
     * @return the embedding model
     */
    public EmbeddingModel getEmbeddingModel() {
        return embeddingModel;
    }
}

// Made with Bob