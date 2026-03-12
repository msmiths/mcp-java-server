package com.ibm.mcp.rag.config;

import com.ibm.mcp.tavily.TavilyClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * CDI producer for creating and configuring the TavilyClient instance.
 * 
 * <p>This producer creates a singleton TavilyClient bean that can be injected
 * throughout the application. The client is configured using the TAVILY_API_KEY
 * environment variable.</p>
 * 
 * <p>Configuration:</p>
 * <ul>
 *   <li>{@code TAVILY_API_KEY} - Your Tavily API key (required)</li>
 * </ul>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * private TavilyClient tavilyClient;
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see TavilyClient
 */
@ApplicationScoped
public class TavilyClientProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(TavilyClientProducer.class);
    
    /**
     * Environment variable name for the Tavily API key.
     */
    private static final String API_KEY_ENV = "TAVILY_API_KEY";
    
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
    public TavilyClient produceTavilyClient() {
        logger.info("Creating TavilyClient bean");
        
        String apiKey = System.getenv(API_KEY_ENV);
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            String errorMsg = String.format(
                "%s environment variable is not set. " +
                "Please configure your Tavily API key in server.env", 
                API_KEY_ENV
            );
            logger.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }
        
        logger.info("TavilyClient configured successfully");
        logger.debug("API Key: {}***", apiKey.substring(0, Math.min(8, apiKey.length())));
        
        return new TavilyClient(apiKey);
    }
}

// Made with Bob