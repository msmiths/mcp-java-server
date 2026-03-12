package com.ibm.mcp.rag.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

/**
 * CDI producer for creating and configuring the EmbeddingService instance.
 */
@ApplicationScoped
public class EmbeddingServiceProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(EmbeddingServiceProducer.class);
    
    /**
     * Environment variable name for the Pinecone API key.
     */
    private static final String API_KEY_ENV    = "PINECONE_API_KEY";

    private static final String INDEX_NAME_ENV = "PINECONE_INDEX_NAME";
    private static final String NAMESPACE_ENV  = "PINECONE_NAMESPACE";
    private static final String DEFAULT_NAMESPACE = "default";

    /**
     * Produces a TavilyClient instance configured with the API key from environment.
     *
     * <p>This method is called by CDI to create the TavilyClient bean. The bean
     * is dependent-scoped but managed by the application-scoped producer, meaning
     * only one instance is created and shared across the application.</p>
     *
     * @return a configured TavilyClient instance
     * @throws IllegalStateException if the TAVILY_API_KEY environment variable is not set
     */
    @Produces
    public EmbeddingStore<TextSegment> produceTavilyClient() {
        logger.info("Creating TavilyClient bean");
        
        String apiKey = System.getenv(API_KEY_ENV);
        if (apiKey == null || apiKey.trim().isEmpty()) {
            String errorMsg = String.format(
                "%s environment variable is not set. " +
                "Please configure your Pinecone API key in server.env", 
                API_KEY_ENV
            );
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        String indexName = System.getenv(INDEX_NAME_ENV);
        if (indexName == null || indexName.trim().isEmpty()) {
            String errorMsg = String.format(
                "%s environment variable is not set. " +
                "Please configure your Pinecone index name in server.env", 
                INDEX_NAME_ENV
            );
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        String namespace = System.getenv(NAMESPACE_ENV);
        if (namespace == null || namespace.trim().isEmpty()) {
        	namespace = DEFAULT_NAMESPACE;
        }

        logger.info("TavilyClient configured successfully");
        logger.debug("API Key: {}***", apiKey.substring(0, Math.min(8, apiKey.length())));
        
        return new PineconeEmbeddingStore(
        	apiKey,
        	indexName,
        	namespace,
        	null,
        	null,
        	null,
        	null
        );
    }
}

// Made with Bob