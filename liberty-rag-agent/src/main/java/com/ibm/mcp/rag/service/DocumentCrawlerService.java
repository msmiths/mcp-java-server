package com.ibm.mcp.rag.service;

import com.ibm.mcp.rag.model.DocumentChunk;
import com.ibm.mcp.tavily.TavilyClient;
import com.ibm.mcp.tavily.TavilyException;
import com.ibm.mcp.tavily.model.crawl.CrawlRequest;
import com.ibm.mcp.tavily.model.crawl.CrawlResponse;
import com.ibm.mcp.tavily.model.crawl.CrawlResult;
import com.ibm.mcp.tavily.model.map.MapRequest;
import com.ibm.mcp.tavily.model.map.MapResponse;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service responsible for crawling WebSphere Liberty documentation using the Tavily API.
 * 
 * <p>This service discovers documentation pages, extracts their content, and splits
 * them into manageable chunks suitable for embedding and vector storage.</p>
 * 
 * <p>The crawling process involves two main steps:</p>
 * <ol>
 *   <li>Mapping the documentation site to discover all available pages</li>
 *   <li>Crawling each page to extract and chunk the content</li>
 * </ol>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * DocumentCrawlerService crawler;
 * 
 * List<DocumentChunk> chunks = crawler.crawlDocumentation(
 *     "https://www.ibm.com/docs/en/was-liberty/core"
 * );
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see DocumentChunk
 * @see TavilyClient
 */
@ApplicationScoped
public class DocumentCrawlerService {
    
    private static final Logger logger = LoggerFactory.getLogger(DocumentCrawlerService.class);
    
    /**
     * Maximum size of a document chunk in characters.
     * Chunks larger than this will be split into multiple chunks.
     */
    private static final int MAX_CHUNK_SIZE = 1000;
    
    /**
     * Overlap size between consecutive chunks in characters.
     * This helps maintain context across chunk boundaries.
     */
    private static final int CHUNK_OVERLAP = 200;
    
    /**
     * Number of threads to use for parallel crawling.
     * Adjust based on system resources and API rate limits.
     */
    private static final int THREAD_POOL_SIZE = 20;
    
    /**
     * Timeout in seconds for crawling operations.
     */
    private static final int CRAWL_TIMEOUT_SECONDS = 900;
    
    /**
     * Pattern to extract category from URL path.
     */
    private static final Pattern CATEGORY_PATTERN = Pattern.compile("/topic=([^&]+)");
    
    @Inject
    private TavilyClient tavilyClient;
    
    /**
     * Default constructor for CDI.
     */
    public DocumentCrawlerService() {
    }
    
    /**
     * Constructor for testing with dependency injection.
     * 
     * @param tavilyClient the Tavily client to use for crawling
     */
    public DocumentCrawlerService(TavilyClient tavilyClient) {
        this.tavilyClient = tavilyClient;
    }
    
    /**
     * Crawls the WebSphere Liberty documentation starting from the specified base URL.
     * 
     * <p>This method first maps the documentation site to discover all pages,
     * then crawls each page to extract content and create document chunks.</p>
     * 
     * @param baseUrl the base URL of the WebSphere Liberty documentation
     * @return a list of document chunks extracted from the documentation
     * @throws TavilyException if the crawling process fails
     * @throws IllegalArgumentException if baseUrl is null or empty
     */
//    public List<DocumentChunk> crawlDocumentation(String baseUrl, String basePath) throws TavilyException {
    public Map<String, List<DocumentChunk>> crawlDocumentation(String baseUrl, String basePath) throws TavilyException {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be null or empty");
        }
        
        logger.info("Starting documentation crawl for: {}", baseUrl);
        long startTime = System.currentTimeMillis();
        
        try {
            // Step 1: Map the documentation site to discover all pages
            List<String> documentUrls = discoverDocumentationPages(baseUrl, basePath);
            logger.info("Discovered {} documentation pages", documentUrls.size());
            
            // Step 2: Crawl each page and extract content using multiple threads
//            List<DocumentChunk> allChunks = crawlPagesInParallel(documentUrls);
            Map<String, List<DocumentChunk>> chunksByUrl = crawlPagesInParallel(documentUrls);
            
            long duration = System.currentTimeMillis() - startTime;
            int numChunks = chunksByUrl.values().stream()
            	.mapToInt(chunks -> chunks.size())
            	.sum();
            logger.info(
            	"Crawling completed. Extracted {} chunks in {} ms",
                numChunks,
                duration
            );
            
            return chunksByUrl;
            
        } catch (TavilyException e) {
            logger.error("Failed to crawl documentation: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * Discovers all documentation pages by mapping the site structure.
     * 
     * <p>This method uses the Tavily Map API to traverse the documentation
     * site and discover all indexed URLs.</p>
     * 
     * @param baseUrl the base URL to start mapping from
     * @return a list of discovered documentation page URLs
     * @throws TavilyException if the mapping operation fails
     */
    protected List<String> discoverDocumentationPages(String baseUrl, String basePath) throws TavilyException {
        logger.debug("Mapping documentation site: {}", baseUrl);
        
        MapRequest mapRequest = new MapRequest(baseUrl);
        mapRequest.setLimit(1000); // Limit to 100 pages for initial implementation
        mapRequest.setMaxDepth(5);
        mapRequest.setMaxBreadth(50);
//      mapRequest.setSelectPaths(List.of(basePath));
        mapRequest.setSelectPaths(List.of("/docs/en/SSD28V_liberty.*"));
        mapRequest.setAllowExternal(false);
        
        MapResponse mapResponse = tavilyClient.map(mapRequest);
        
        List<String> urls = mapResponse.getResults();
        logger.info("Mapped {} URLs from documentation site", urls.size());
        
        return urls;
    }
    
    /**
     * Crawls multiple pages in parallel using a thread pool.
     *
     * <p>This method creates a fixed thread pool and submits crawling tasks
     * for each URL. Results are collected as they complete, and any failures
     * are logged without stopping the overall process.</p>
     *
     * @param urls the list of URLs to crawl
     * @return a list of all document chunks extracted from the pages
     */
//    protected List<DocumentChunk> crawlPagesInParallel(List<String> urls) {
    protected Map<String, List<DocumentChunk>> crawlPagesInParallel(List<String> urls) {
//        List<DocumentChunk> allChunks = new ArrayList<>();
        
        // Use ConcurrentHashMap to safely collect chunks from multiple threads
        Map<String, List<DocumentChunk>> chunksByUrl = new ConcurrentHashMap<>();
        
        // Create a fixed thread pool
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        List<Future<?>> futures = new ArrayList<>();
        
        logger.info(
        	"Starting parallel crawl of {} pages using {} threads",
            urls.size(),
            THREAD_POOL_SIZE
        );
        
        // Submit crawling tasks for each URL
        for (String url : urls) {
            Future<?> future = executor.submit(() -> {
                try {
                    List<DocumentChunk> chunks = crawlPage(url);
                    logger.debug("Extracted {} chunks from {}", chunks.size(), url);
                    if (!chunks.isEmpty()) {
                    	chunksByUrl.put(url, chunks);
                    }
                } catch (Exception e) {
                    logger.warn("Failed to crawl page {}: {}", url, e.getMessage());
                    // Continue with other pages
                }
            });
            futures.add(future);
        }
        
        // Shutdown executor and wait for all tasks to complete
        executor.shutdown();
        
        try {
            if (!executor.awaitTermination(CRAWL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                logger.warn("Crawling timeout reached. Some pages may not have been processed.");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            logger.error("Crawling interrupted", e);
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        // Collect all chunks in the original URL order
//        for (String url : urls) {
//            List<DocumentChunk> chunks = chunksByUrl.get(url);
//            if (chunks != null) {
//                allChunks.addAll(chunks);
//            }
//        }
//
        int numChunks = chunksByUrl.values().stream()
        	.mapToInt(chunks -> chunks.size())
        	.sum();
        logger.info(
        	"Parallel crawl completed. Processed {} pages, extracted {} chunks",
            chunksByUrl.size(),
            numChunks
        );
        
        return chunksByUrl;
    }
    
    /**
     * Crawls a single documentation page and extracts its content as chunks.
     * 
     * <p>This method uses the Tavily Crawl API to extract content from the page,
     * then splits the content into appropriately-sized chunks for embedding.</p>
     * 
     * @param url the URL of the page to crawl
     * @return a list of document chunks extracted from the page
     * @throws TavilyException if the crawl operation fails
     */
    protected List<DocumentChunk> crawlPage(String url) throws TavilyException {
        logger.debug("Crawling page: {}", url);
        
        CrawlRequest crawlRequest = new CrawlRequest(url);
        crawlRequest.setMaxDepth(0); // Only crawl the specified page
        crawlRequest.setLimit(1);
        
        CrawlResponse crawlResponse = tavilyClient.crawl(crawlRequest);
        
        List<DocumentChunk> chunks = new ArrayList<>();
        
        for (CrawlResult result : crawlResponse.getResults()) {
            String content = result.getRawContent();
            if (content == null || content.trim().isEmpty()) {
                logger.warn("No content extracted from {}", url);
                continue;
            }
            
            String title = extractTitle(result);
            String category = extractCategory(url);
            
            // Create a Document for the content of the current URL
            Document document = Document.from(
                content,
    			Metadata.from(
    				Map.of(
    					"title", title,
    					"sourceUrl", url,
    					"category", category
    				)
    			)
            );

            // Split content into chunks
//            List<String> contentChunks = splitIntoChunks(content);
            List<TextSegment> segments = splitIntoChunks(document);
            
            for (int i = 0; i < segments.size(); i++) {
            	DocumentChunk chunk = new DocumentChunk(
            		url,
            		title,
            		segments.get(i).text(),
            		category,
            		i
            	);
                chunks.add(chunk);
            } // FOR
            
//            for (int i = 0; i < contentChunks.size(); i++) {
//                DocumentChunk chunk = new DocumentChunk(
//                    url,
//                    title,
//                    contentChunks.get(i),
//                    category,
//                    i
//                );
//                chunks.add(chunk);
//            }
        }
        
        return chunks;
    }
    
    /**
     * Extracts the title from a crawl result.
     * 
     * @param result the crawl result
     * @return the extracted title, or a default value if not available
     */
    private String extractTitle(CrawlResult result) {
        // Try to extract title from the content or URL
        String url = result.getUrl();
        if (url != null) {
            // Extract the last segment of the URL as a fallback title
            String[] segments = url.split("/");
            if (segments.length > 0) {
                String lastSegment = segments[segments.length - 1];
                // Clean up the segment
                return lastSegment.replace("-", " ")
                                 .replace("_", " ")
                                 .replaceAll("\\?.*", "")
                                 .trim();
            }
        }
        return "WebSphere Liberty Documentation";
    }
    
    /**
     * Extracts the category from a documentation URL.
     * 
     * @param url the documentation URL
     * @return the extracted category, or "general" if not found
     */
    private String extractCategory(String url) {
        Matcher matcher = CATEGORY_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1).replace("-", " ");
        }
        
        // Fallback: try to extract from path
        if (url.contains("/configuration")) {
            return "configuration";
        } else if (url.contains("/security")) {
            return "security";
        } else if (url.contains("/deployment")) {
            return "deployment";
        } else if (url.contains("/troubleshooting")) {
            return "troubleshooting";
        }
        
        return "general";
    }
    
    /**
     * Splits a large text content into smaller chunks with overlap.
     * 
     * <p>This method ensures that chunks are not too large for embedding models
     * and maintains context by overlapping consecutive chunks.</p>
     * 
     * @param content the content to split
     * @return a list of content chunks
     */
    public List<String> splitIntoChunks(String content) {
        List<String> chunks = new ArrayList<>();
        
        if (content.length() <= MAX_CHUNK_SIZE) {
            chunks.add(content);
            return chunks;
        }
        
        int start = 0;
        while (start < content.length()) {
            int end = Math.min(start + MAX_CHUNK_SIZE, content.length());
            
            // Try to break at a sentence boundary
            if (end < content.length()) {
                int lastPeriod = content.lastIndexOf('.', end);
                int lastNewline = content.lastIndexOf('\n', end);
                int breakPoint = Math.max(lastPeriod, lastNewline);
                
                if (breakPoint > start + (MAX_CHUNK_SIZE / 2)) {
                    end = breakPoint + 1;
                }
            }
            
            chunks.add(content.substring(start, end).trim());
            
            // Move start position with overlap
            start = end - CHUNK_OVERLAP;
            if (start < 0) start = 0;
        }
        
        return chunks;
    }
    
    public List<TextSegment> splitIntoChunks(Document document) {
        DocumentSplitter splitter = DocumentSplitters.recursive(MAX_CHUNK_SIZE, CHUNK_OVERLAP);
        return splitter.split(document);
    }

    /**
     * Gets the maximum chunk size used by this service.
     * 
     * @return the maximum chunk size in characters
     */
    public int getMaxChunkSize() {
        return MAX_CHUNK_SIZE;
    }
    
    /**
     * Gets the chunk overlap size used by this service.
     * 
     * @return the chunk overlap size in characters
     */
    public int getChunkOverlap() {
        return CHUNK_OVERLAP;
    }
}

// Made with Bob