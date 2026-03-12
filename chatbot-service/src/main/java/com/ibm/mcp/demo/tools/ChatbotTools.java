package com.ibm.mcp.demo.tools;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.chatbot.ChatMessage;
import com.ibm.mcp.demo.model.chatbot.ChatResponse;
import com.ibm.mcp.demo.services.ChatbotService;

import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * MCP Tools for interacting with the Ollama gpt-oss:20b chatbot running locally.
 * Provides tools for single-turn and multi-turn conversations.
 */
@ApplicationScoped
public class ChatbotTools {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotTools.class);

    @Inject
    private ChatbotService chatbotService;

    /**
     * Send a single message to the chatbot and receive a reply.
     *
     * @param message The user's message
     * @param systemPrompt Optional custom system prompt to guide the assistant's behaviour
     * @return ChatResponse containing the assistant's reply and token usage metadata
     */
    @Tool(
        name = "chat",
        title = "Chat with the AI assistant",
        description = "Send a single message to the Ollama gpt-oss:20b AI assistant running locally and receive a reply. " +
                      "Optionally provide a custom system prompt to tailor the assistant's behaviour and persona. " +
                      "Returns the assistant's reply along with the model name and token usage statistics."
    )
    public ChatResponse chat(
        @ToolArg(
            name = "message",
            description = "The message to send to the AI assistant. This is the user's input that the assistant " +
                          "will respond to. Must not be empty."
        )
        String message,
        @ToolArg(
            name = "systemPrompt",
            description = "An optional system prompt that defines the assistant's behaviour, persona, or constraints. " +
                          "If not provided, a default helpful assistant prompt is used. " +
                          "Example: 'You are an expert Java developer. Answer only questions related to Java programming.'"
        )
        String systemPrompt
    ) {
        logger.info("Received chat request. Message length: {}, Custom system prompt: {}",
            message != null ? message.length() : 0,
            systemPrompt != null && !systemPrompt.isEmpty() ? "yes" : "no");

        ChatResponse response = chatbotService.chat(message, systemPrompt);

        logger.info("Chat completed. Input tokens: {}, Output tokens: {}",
            response.getInputTokens(), response.getOutputTokens());

        return response;
    }

    /**
     * Send a message to the chatbot with conversation history for multi-turn dialogue.
     *
     * @param history The prior conversation messages (list of role/content pairs)
     * @param message The new user message
     * @param systemPrompt Optional custom system prompt to guide the assistant's behaviour
     * @return ChatResponse containing the assistant's reply and token usage metadata
     */
    @Tool(
        name = "chat_with_history",
        title = "Chat with the AI assistant using conversation history",
        description = "Send a message to the Ollama gpt-oss:20b AI assistant running locally along with prior conversation " +
                      "history to maintain context across multiple turns. Each history entry must have a 'role' " +
                      "('user' or 'assistant') and 'content' field. Optionally provide a custom system prompt. " +
                      "Returns the assistant's reply along with the model name and token usage statistics."
    )
    public ChatResponse chatWithHistory(
        @ToolArg(
            name = "history",
            description = "A list of prior conversation messages to provide context. Each message must have a " +
                          "'role' field ('user' or 'assistant') and a 'content' field containing the message text. " +
                          "Messages should be ordered chronologically from oldest to newest. " +
                          "Example: [{\"role\": \"user\", \"content\": \"Hello\"}, " +
                          "{\"role\": \"assistant\", \"content\": \"Hi there! How can I help you?\"}]"
        )
        List<ChatMessage> history,
        @ToolArg(
            name = "message",
            description = "The new user message to send to the AI assistant. This will be appended after the " +
                          "conversation history. Must not be empty."
        )
        String message,
        @ToolArg(
            name = "systemPrompt",
            description = "An optional system prompt that defines the assistant's behaviour, persona, or constraints. " +
                          "If not provided, a default helpful assistant prompt is used. " +
                          "Example: 'You are an expert Java developer. Answer only questions related to Java programming.'"
        )
        String systemPrompt
    ) {
        logger.info("Received chat_with_history request. History size: {}, Message length: {}, Custom system prompt: {}",
            history != null ? history.size() : 0,
            message != null ? message.length() : 0,
            systemPrompt != null && !systemPrompt.isEmpty() ? "yes" : "no");

        ChatResponse response = chatbotService.chatWithHistory(history, message, systemPrompt);

        logger.info("Chat with history completed. Input tokens: {}, Output tokens: {}",
            response.getInputTokens(), response.getOutputTokens());

        return response;
    }
}

// Made with Bob