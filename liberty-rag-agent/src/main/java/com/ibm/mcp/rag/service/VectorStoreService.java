package com.ibm.mcp.rag.service;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service responsible for managing the vector store integration with Pinecone.
 * 
 * <p>This service provides a centralized way to configure and access the Pinecone
 * vector database for storing and retrieving document embeddings. It handles
 * the initialization of the Pinecone client and provides the embedding store
 * to other services.</p>
 * 
 * <p>Configuration is done through environment variables:</p>
 * <ul>
 *   <li>{@code PINECONE_API_KEY} - Your Pinecone API key</li>
 *   <li>{@code PINECONE_ENVIRONMENT} - The Pinecone environment (e.g., "us-west1-gcp")</li>
 *   <li>{@code PINECONE_PROJECT_ID} - Your Pinecone project ID</li>
 *   <li>{@code PINECONE_INDEX_NAME} - The name of the index to use (default: "liberty-docs")</li>
 *   <li>{@code PINECONE_NAMESPACE} - Optional namespace for organizing vectors</li>
 * </ul>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * VectorStoreService vectorStoreService;
 * 
 * EmbeddingStore<TextSegment> store = vectorStoreService.getEmbeddingStore();
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see PineconeEmbeddingStore
 * @see EmbeddingStore
 */
@ApplicationScoped
public class VectorStoreService {
    
    private static final Logger logger = LoggerFactory.getLogger(VectorStoreService.class);
    
    /**
     * Default index name for WebSphere Liberty documentation.
     */
    private static final String DEFAULT_INDEX_NAME = "liberty-docs";
    
    /**
     * The Pinecone embedding store instance.
     */
    private EmbeddingStore<TextSegment> embeddingStore;
    
    /**
     * The Pinecone API key.
     */
    private String apiKey;
    
    /**
     * The Pinecone environment.
     */
    private String environment;
    
    /**
     * The Pinecone project ID.
     */
    private String projectId;
    
    /**
     * The name of the Pinecone index.
     */
    private String indexName;
    
    /**
     * Optional namespace for organizing vectors.
     */
    private String namespace;
    
    /**
     * Default constructor for CDI.
     */
    public VectorStoreService() {
    }
    
    /**
     * Constructor for testing with manual configuration.
     * 
     * @param apiKey the Pinecone API key
     * @param environment the Pinecone environment
     * @param projectId the Pinecone project ID
     * @param indexName the index name
     */
    public VectorStoreService(String apiKey, String environment, String projectId, String indexName) {
        this.apiKey = apiKey;
        this.environment = environment;
        this.projectId = projectId;
        this.indexName = indexName;
    }
    
    /**
     * Initializes the Pinecone embedding store after construction.
     * 
     * <p>This method reads configuration from environment variables and
     * creates the Pinecone client. If configuration is missing or invalid,
     * it logs a warning and the service will operate in a degraded mode.</p>
     */
    @PostConstruct
    public void initialize() {
        try {
            loadConfiguration();
            
            if (!isConfigured()) {
                logger.warn("Pinecone is not configured. Vector store will not be available.");
                logger.warn("Please set PINECONE_API_KEY, PINECONE_ENVIRONMENT, and PINECONE_PROJECT_ID");
                return;
            }
            
            logger.info("Initializing Pinecone embedding store");
            logger.info("Environment: {}, Project: {}, Index: {}", 
                       environment, projectId, indexName);
            
            embeddingStore = PineconeEmbeddingStore.builder()
                .apiKey(apiKey)
                .environment(environment)
                .projectId(projectId)
                .index(indexName)
                .nameSpace(namespace)
                .build();
            
            logger.info("Pinecone embedding store initialized successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize Pinecone embedding store: {}", e.getMessage(), e);
            logger.warn("Vector store will not be available");
        }
    }
    
    /**
     * Loads configuration from environment variables.
     */
    private void loadConfiguration() {
        apiKey = getEnvOrDefault("PINECONE_API_KEY", null);
        environment = getEnvOrDefault("PINECONE_ENVIRONMENT", null);
        projectId = getEnvOrDefault("PINECONE_PROJECT_ID", null);
        indexName = getEnvOrDefault("PINECONE_INDEX_NAME", DEFAULT_INDEX_NAME);
        namespace = getEnvOrDefault("PINECONE_NAMESPACE", null);
        
        // Log configuration (without sensitive data)
        logger.debug("Pinecone configuration loaded:");
        logger.debug("  API Key: {}", apiKey != null ? "***configured***" : "not set");
        logger.debug("  Environment: {}", environment);
        logger.debug("  Project ID: {}", projectId);
        logger.debug("  Index Name: {}", indexName);
        logger.debug("  Namespace: {}", namespace != null ? namespace : "default");
    }
    
    /**
     * Gets an environment variable or returns a default value.
     * 
     * @param name the environment variable name
     * @param defaultValue the default value if not set
     * @return the environment variable value or default
     */
    private String getEnvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value != null && !value.trim().isEmpty()) ? value : defaultValue;
    }
    
    /**
     * Checks if Pinecone is properly configured.
     * 
     * @return true if all required configuration is present
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty() &&
               environment != null && !environment.trim().isEmpty() &&
               projectId != null && !projectId.trim().isEmpty();
    }
    
    /**
     * Gets the embedding store instance.
     * 
     * <p>This method returns the configured Pinecone embedding store,
     * or null if Pinecone is not configured.</p>
     * 
     * @return the embedding store, or null if not configured
     */
    public EmbeddingStore<TextSegment> getEmbeddingStore() {
        if (embeddingStore == null) {
            logger.warn("Embedding store requested but not configured");
        }
        return embeddingStore;
    }
    
    /**
     * Sets the embedding store (primarily for testing).
     * 
     * @param embeddingStore the embedding store to use
     */
    public void setEmbeddingStore(EmbeddingStore<TextSegment> embeddingStore) {
        this.embeddingStore = embeddingStore;
    }
    
    /**
     * Gets the configured index name.
     * 
     * @return the index name
     */
    public String getIndexName() {
        return indexName;
    }
    
    /**
     * Gets the configured namespace.
     * 
     * @return the namespace, or null if not set
     */
    public String getNamespace() {
        return namespace;
    }
    
    /**
     * Checks if the vector store is available and ready to use.
     * 
     * @return true if the embedding store is initialized and ready
     */
    public boolean isAvailable() {
        return embeddingStore != null;
    }
    
    /**
     * Gets configuration information for diagnostics.
     * 
     * @return a string describing the current configuration
     */
    public String getConfigurationInfo() {
        if (!isConfigured()) {
            return "Pinecone not configured";
        }
        
        return String.format("Pinecone configured: environment=%s, project=%s, index=%s, namespace=%s, available=%s",
            environment, projectId, indexName, 
            namespace != null ? namespace : "default",
            isAvailable());
    }
}

// Made with Bob
