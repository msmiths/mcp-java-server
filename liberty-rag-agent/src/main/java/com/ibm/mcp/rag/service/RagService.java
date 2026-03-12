package com.ibm.mcp.rag.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.rag.model.RagQueryRequest;
import com.ibm.mcp.rag.model.RagQueryResponse;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Main RAG (Retrieval-Augmented Generation) service for WebSphere Liberty documentation.
 * 
 * <p>This service orchestrates the complete RAG pipeline:</p>
 * <ol>
 *   <li>Receives a user query about WebSphere Liberty</li>
 *   <li>Retrieves relevant documentation chunks using semantic search</li>
 *   <li>Augments the query with retrieved context</li>
 *   <li>Generates a comprehensive answer using an LLM</li>
 * </ol>
 * 
 * <p>The service integrates multiple components:</p>
 * <ul>
 *   <li>{@link EmbeddingService} - For generating query embeddings and searching</li>
 *   <li>{@link VectorStoreService} - For accessing the Pinecone vector database</li>
 *   <li>{@link ChatLanguageModel} - For generating natural language responses</li>
 * </ul>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * @Inject
 * RagService ragService;
 * 
 * RagQueryRequest request = new RagQueryRequest("How do I configure SSL?");
 * RagQueryResponse response = ragService.query(request);
 * System.out.println(response.getAnswer());
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 * @see RagQueryRequest
 * @see RagQueryResponse
 * @see EmbeddingService
 */
@ApplicationScoped
public class RagService {
    
    private static final Logger logger          = LoggerFactory.getLogger(RagService.class);
    private static final String MODEL_NAME      = "gpt-oss:20b";
    private static final String OLLAMA_BASE_URL = "http://localhost:11434";
    private static final int    TIMEOUT_SECONDS = 60;
    
    /**
     * System prompt that instructs the LLM on how to answer questions.
     */
    private static final PromptTemplate SYSTEM_PROMPT_TEMPLATE = PromptTemplate.from(
        "You are a helpful assistant specialized in WebSphere Liberty documentation.\n" +
        "Answer questions based on the provided documentation context.\n" +
        "If the context doesn't contain enough information to answer the question, say so clearly. Always cite the " +
        "source documentation when possible.\n" +
        "Be concise but thorough in your explanations.\n" +
        "\n\n" +
        "{{context}}"
    );
    
    @Inject
    private EmbeddingService embeddingService;
    
    @Inject
    private VectorStoreService vectorStoreService;
    
    /**
     * The chat language model used for generating responses.
     */
    private ChatModel chatModel;
    
    /**
     * Default constructor for CDI.
     */
    public RagService() {
    }
    
    /**
     * Constructor for testing with dependency injection.
     * 
     * @param embeddingService the embedding service
     * @param vectorStoreService the vector store service
     * @param chatModel the chat language model
     */
    public RagService(
        EmbeddingService embeddingService, 
        VectorStoreService vectorStoreService,
        ChatModel chatModel
    ) {
        this.embeddingService = embeddingService;
        this.vectorStoreService = vectorStoreService;
        this.chatModel = chatModel;
    }
    
    /**
     * Initializes the chat language model after construction.
     * 
     * <p>This method configures the OpenAI chat model with appropriate
     * settings for documentation Q&A.</p>
     */
    @PostConstruct
    public void initialize() {
        if (chatModel == null) {
            // String apiKey = System.getenv("OPENAI_API_KEY");
            
            // if (apiKey == null || apiKey.trim().isEmpty()) {
            //     logger.warn("OPENAI_API_KEY not set. Chat model will not be available.");
            //     return;
            // }
            
            // logger.info("Initializing OpenAI chat model");
            // chatModel = OpenAiChatModel.builder()
            // .apiKey(apiKey)
            // .modelName("gpt-4")
            // .temperature(0.3) // Lower temperature for more factual responses
            // .maxTokens(1000)
            // .build();

            // Initialize Ollama chat model
            logger.info("Initializing Ollama chat model");
            this.chatModel = OllamaChatModel.builder()
                .baseUrl(OLLAMA_BASE_URL)
                .modelName(MODEL_NAME)
                .temperature(0D)
                .timeout(java.time.Duration.ofSeconds(TIMEOUT_SECONDS))
                .logRequests(true)
                .logResponses(true)
                .build();
            
            logger.info("Chat model initialized successfully");
        }
        
        // Initialize embedding service with vector store
        if (vectorStoreService.isAvailable()) {
            embeddingService.setEmbeddingStore(vectorStoreService.getEmbeddingStore());
            logger.info("Embedding service configured with vector store");
        } else {
            logger.warn("Vector store not available. RAG queries will fail.");
        }
    }
    
    /**
     * Processes a RAG query and generates a response.
     * 
     * <p>This is the main entry point for querying the RAG system. It performs
     * the complete retrieval-augmented generation pipeline.</p>
     * 
     * @param request the query request
     * @return the generated response with answer and sources
     * @throws IllegalArgumentException if request is invalid
     * @throws IllegalStateException if required services are not available
     */
    public RagQueryResponse query(RagQueryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        
        request.validate();
        
        if (!vectorStoreService.isAvailable()) {
            throw new IllegalStateException("Vector store is not available");
        }
        
        if (chatModel == null) {
            throw new IllegalStateException("Chat model is not available");
        }
        
        logger.info("Processing RAG query: {}", request.getQuery());
        long startTime = System.currentTimeMillis();
        
        try {
            // Step 1: Retrieve relevant document chunks
            List<EmbeddingMatch<TextSegment>> matches = 
                embeddingService.findSimilarWithScores(
                    request.getQuery(), 
                    request.getMaxResults()
                );
            
            logger.debug("Retrieved {} relevant chunks", matches.size());
            
            if (matches.isEmpty()) {
                return createNoResultsResponse(request);
            }
            
            // Step 2: Build context from retrieved chunks
            String context = buildContext(matches);
            
            // Step 3: Generate answer using LLM
            String answer = generateAnswer(request.getQuery(), context);
            
            // Step 4: Build response with sources
            RagQueryResponse response = new RagQueryResponse(answer);
            response.setQuery(request.getQuery());
            
            if (request.isIncludeSources()) {
                addSources(response, matches);
            }
            
            long duration = System.currentTimeMillis() - startTime;
            response.setProcessingTimeMs(duration);
            
            logger.info("Query processed successfully in {} ms", duration);
            return response;
            
        } catch (Exception e) {
            logger.error("Failed to process query: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process query: " + e.getMessage(), e);
        }
    }
    
    /**
     * Builds a context string from retrieved document chunks.
     * 
     * <p>This method combines the content of retrieved chunks into a single
     * context string that will be provided to the LLM.</p>
     * 
     * @param matches the retrieved embedding matches
     * @return a formatted context string
     */
    private String buildContext(List<EmbeddingMatch<TextSegment>> matches) {
        StringBuilder context = new StringBuilder();
        context.append("Documentation Context:\n\n");
        
        for (int i = 0; i < matches.size(); i++) {
            EmbeddingMatch<TextSegment> match = matches.get(i);
            TextSegment segment = match.embedded();
            
            context.append(String.format("[Source %d] (Relevance: %.2f)\n", 
                                        i + 1, match.score()));
            context.append(segment.text());
            context.append("\n\n");
        }
        
        return context.toString();
    }
    
    /**
     * Generates an answer using the chat language model.
     * 
     * <p>This method constructs a prompt with the system instructions,
     * context, and user query, then generates a response.</p>
     * 
     * @param query the user's query
     * @param context the retrieved documentation context
     * @return the generated answer
     */
    private String generateAnswer(String query, String context) {
        // String prompt = String.format(
        //     "%s\n\n%s\n\nQuestion: %s\n\nAnswer:",
        //     SYSTEM_PROMPT,
        //     context,
        //     query
        // );
        
        logger.debug("Generating answer with LLM");
        Prompt systemPrompt = SYSTEM_PROMPT_TEMPLATE.apply(
            java.util.Map.of(
                "context", context
            )
        );
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(systemPrompt.toSystemMessage());
        messages.add(UserMessage.from(query));
        ChatResponse response = chatModel.chat(messages);
        String answer = response.aiMessage().text();
        
        return answer;
    }
    
    /**
     * Adds source references to the response.
     * 
     * @param response the response to add sources to
     * @param matches the embedding matches containing source information
     */
    private void addSources(RagQueryResponse response, 
                           List<EmbeddingMatch<TextSegment>> matches) {
        for (EmbeddingMatch<TextSegment> match : matches) {
            TextSegment segment = match.embedded();
            
            RagQueryResponse.SourceReference source = new RagQueryResponse.SourceReference();
            source.setUrl(segment.metadata().getString("sourceUrl"));
            source.setTitle(segment.metadata().getString("title"));
            source.setCategory(segment.metadata().getString("category"));
            source.setRelevanceScore(match.score());
            
            response.addSource(source);
        }
    }
    
    /**
     * Creates a response when no relevant documents are found.
     * 
     * @param request the original request
     * @return a response indicating no results were found
     */
    private RagQueryResponse createNoResultsResponse(RagQueryRequest request) {
        RagQueryResponse response = new RagQueryResponse();
        response.setQuery(request.getQuery());
        response.setAnswer(
            "I couldn't find any relevant documentation for your question. " +
            "Please try rephrasing your question or check the WebSphere Liberty " +
            "documentation directly at https://www.ibm.com/docs/en/was-liberty/core"
        );
        response.setProcessingTimeMs(0);
        
        return response;
    }
    
    /**
     * Checks if the RAG service is ready to process queries.
     * 
     * @return true if all required components are available
     */
    public boolean isReady() {
        return vectorStoreService.isAvailable() && 
               chatModel != null &&
               embeddingService != null;
    }
    
    /**
     * Gets diagnostic information about the service status.
     * 
     * @return a string describing the service status
     */
    public String getStatus() {
        return String.format(
            "RAG Service Status: ready=%s, vectorStore=%s, chatModel=%s, embeddingService=%s",
            isReady(),
            vectorStoreService.isAvailable(),
            chatModel != null,
            embeddingService != null
        );
    }
    
    /**
     * Sets the chat language model (primarily for testing).
     * 
     * @param chatModel the chat model to use
     */
    public void setChatModel(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
}

// Made with Bob