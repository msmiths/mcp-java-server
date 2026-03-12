package com.ibm.mcp.demo.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.chatbot.ChatMessage;
import com.ibm.mcp.demo.model.chatbot.ChatResponse;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaLanguageModel;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Service class for interacting with an Ollama LLM via LangChain4j.
 * Manages conversation history and delegates chat requests to the Ollama API.
 */
@ApplicationScoped
public class ChatbotService {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotService.class);

    private static final String MODEL_NAME = "gpt-oss:20b";
    private static final String OLLAMA_BASE_URL = "http://localhost:11434";
    private static final int TIMEOUT_SECONDS = 60;

    private static final String DEFAULT_SYSTEM_PROMPT =
        "You are a helpful, knowledgeable, and friendly AI assistant. " +
        "Provide clear, accurate, and concise responses. " +
        "If you are unsure about something, say so rather than guessing.";

    /**
     * LangChain4J prompt template for structured question answering.
     * Uses placeholder {{information}} that can be filled dynamically.
     */
    private static final PromptTemplate SUMMARY_TEMPLATE = PromptTemplate.from(
        "Given the information {{information}} about a person, I want you to create:\n" +
        "1. A short summary\n" +
        "2. Two interesting facts about them"
    );

    private static final String INFO_ELON_MUSK =
        "Elon Reeve Musk (/ˈiːlɒn/ EE-lon; born June 28, 1971) is a businessman and entrepreneur known for his " +
        "leadership of Tesla, SpaceX, X, and xAI. Musk has been the wealthiest person in the world since 2025; as of " +
        "February 2026, Forbes estimates his net worth to be around US$852 billion." +
        "\n\n" +
        "Born into a wealthy family in Pretoria, South Africa, Musk emigrated in 1989 to Canada; he has Canadian " +
        "citizenship since his mother was born there. He received bachelor's degrees in 1997 from the University of " +
        "Pennsylvania before moving to California to pursue business ventures. In 1995, Musk co-founded the software " +
        "company Zip2. Following its sale in 1999, he co-founded X.com, an online payment company that later merged " +
        "to form PayPal, which was acquired by eBay in 2002. Musk also became an American citizen in 2002." +
        "\n\n" +
        "In 2002, Musk founded the space technology company SpaceX, becoming its CEO and chief engineer; the company " +
        "has since led innovations in reusable rockets and commercial spaceflight. Musk joined the automaker Tesla " +
        "as an early investor in 2004 and became its CEO and product architect in 2008; it has since become a leader " +
        "in electric vehicles. In 2015, he co-founded OpenAI to advance artificial intelligence (AI) research, but " +
        "later left; growing discontent with the organization's direction and their leadership in the AI boom in the " +
        "2020s led him to establish xAI, which became a subsidiary of SpaceX in 2026. In 2022, he acquired the " +
        "social network Twitter, implementing significant changes, and rebranding it as X in 2023. His other " +
        "businesses include the neurotechnology company Neuralink, which he co-founded in 2016, and the tunneling " +
        "company the Boring Company, which he founded in 2017. In November 2025, a Tesla pay package worth $1 " +
        "trillion for Musk was approved, which he is to receive over 10 years if he meets specific goals." +
        "\n\n" +
        "Musk was the largest donor in the 2024 U.S. presidential election, where he supported Donald Trump. After " +
        "Trump was inaugurated as president in early 2025, Musk served as Senior Advisor to the President and as the " +
        "de facto head of the Department of Government Efficiency (DOGE). After a public feud with Trump, Musk left " +
        "the Trump administration and returned to managing his companies. Musk is a supporter of global far-right " +
        "figures, causes, and political parties. His political activities, views, and statements have made him a " +
        "polarizing figure. Musk has been criticized for COVID-19 misinformation, promoting conspiracy theories, and " +
        "affirming antisemitic, racist, and transphobic comments. His acquisition of Twitter was controversial due " +
        "to a subsequent increase in hate speech and the spread of misinformation on the service, following his " +
        "pledge to decrease censorship. His role in the second Trump administration attracted public backlash, " +
        "particularly in response to DOGE. The emails he sent to Jeffrey Epstein are included in the Epstein files, " +
        "which were published between 2025–26 and became a topic of worldwide debate.";
        
    private OllamaChatModel chatModel;
    private OllamaLanguageModel llm;

    @PostConstruct
    public void init() {
        this.llm = OllamaLanguageModel.builder()
            .baseUrl(OLLAMA_BASE_URL)
            .modelName(MODEL_NAME)
            .temperature(0D)
            .build();

        this.chatModel = OllamaChatModel.builder()
            .baseUrl(OLLAMA_BASE_URL)
            .modelName(MODEL_NAME)
            .timeout(java.time.Duration.ofSeconds(TIMEOUT_SECONDS))
            .logRequests(true)
            .logResponses(true)
            .build();

        logger.info("ChatbotService initialised with model: {} at {}", MODEL_NAME, OLLAMA_BASE_URL);
    }

    /**
     * Send a single user message to the chatbot and receive a reply.
     * No conversation history is maintained between calls.
     *
     * @param userMessage The message from the user
     * @param systemPrompt Optional custom system prompt; uses the default if null or blank
     * @return ChatResponse containing the assistant's reply and token usage metadata
     */
    public ChatResponse chat(String userMessage, String systemPrompt) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("User message must not be null or empty");
        }

        String effectiveSystemPrompt = (systemPrompt != null && !systemPrompt.trim().isEmpty())
            ? systemPrompt
            : DEFAULT_SYSTEM_PROMPT;

        logger.debug("Sending message to Ollama. Model: {}, System prompt length: {}, User message length: {}",
            MODEL_NAME, effectiveSystemPrompt.length(), userMessage.length());

        List<dev.langchain4j.data.message.ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(effectiveSystemPrompt));
        messages.add(UserMessage.from(userMessage));

        dev.langchain4j.model.chat.response.ChatResponse response = chatModel.chat(messages);

        String reply = response.aiMessage().text();
        int inputTokens = response.tokenUsage() != null ? response.tokenUsage().inputTokenCount() : 0;
        int outputTokens = response.tokenUsage() != null ? response.tokenUsage().outputTokenCount() : 0;

        logger.info("Received reply from Ollama. Input tokens: {}, Output tokens: {}", inputTokens, outputTokens);

        return new ChatResponse(reply, MODEL_NAME, inputTokens, outputTokens);
    }

    /**
     * Send a message to the chatbot with a full conversation history.
     * The history allows the model to maintain context across multiple turns.
     *
     * @param history List of prior conversation messages (role: "user" or "assistant")
     * @param userMessage The new user message to append to the conversation
     * @param systemPrompt Optional custom system prompt; uses the default if null or blank
     * @return ChatResponse containing the assistant's reply and token usage metadata
     */
    public ChatResponse chatWithHistory(List<ChatMessage> history, String userMessage, String systemPrompt) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            throw new IllegalArgumentException("User message must not be null or empty");
        }

        String effectiveSystemPrompt = (systemPrompt != null && !systemPrompt.trim().isEmpty())
            ? systemPrompt
            : DEFAULT_SYSTEM_PROMPT;

        List<dev.langchain4j.data.message.ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(effectiveSystemPrompt));

        if (history != null) {
            for (ChatMessage msg : history) {
                if ("user".equalsIgnoreCase(msg.getRole())) {
                    messages.add(UserMessage.from(msg.getContent()));
                } else if ("assistant".equalsIgnoreCase(msg.getRole())) {
                    messages.add(AiMessage.from(msg.getContent()));
                } else {
                    logger.warn("Ignoring message with unknown role: {}", msg.getRole());
                }
            }
        }

        messages.add(UserMessage.from(userMessage));

        logger.debug("Sending conversation to Ollama. Model: {}, History size: {}, System prompt length: {}",
            MODEL_NAME, history != null ? history.size() : 0, effectiveSystemPrompt.length());

        dev.langchain4j.model.chat.response.ChatResponse response = chatModel.chat(messages);

        String reply = response.aiMessage().text();
        int inputTokens = response.tokenUsage() != null ? response.tokenUsage().inputTokenCount() : 0;
        int outputTokens = response.tokenUsage() != null ? response.tokenUsage().outputTokenCount() : 0;

        logger.info("Received reply from Ollama. Input tokens: {}, Output tokens: {}", inputTokens, outputTokens);

        return new ChatResponse(reply, MODEL_NAME, inputTokens, outputTokens);
    }

    /**
     * Answer a question using a structured prompt template with a chain.
     * This method demonstrates the use of LangChain4J's PromptTemplate feature
     * to create dynamic, parameterized prompts and process them through a chain with the LLM.
     *
     * @param information The information to process with the template
     * @return ChatResponse containing the assistant's answer and token usage metadata
     */
    public ChatResponse answerWithTemplate(String information) {
        if (information == null || information.trim().isEmpty()) {
            throw new IllegalArgumentException("Information must not be null or empty");
        }

        logger.debug("Creating chain with prompt template. Information length: {}", information.length());

        // Apply the template with the provided variables to create a prompt
        Prompt prompt = SUMMARY_TEMPLATE.apply(
            java.util.Map.of(
                "information", information
            )
        );

        // Create a simple chain: Template -> LLM
        // The chain is implicit here: we apply the template, then invoke the model
        dev.langchain4j.model.output.Response<String> response = llm.generate(prompt.text());
        String reply = response.content();

        logger.info("Received reply using prompt template chain for information:\n{}", information);

        // Note: The chain pattern here is: PromptTemplate.apply() -> LLM.generate()
        // This demonstrates a basic chain where the template output feeds into the LLM
        return new ChatResponse(reply, MODEL_NAME, 0, 0);
    }

    /**
     * Entry point for local testing of the ChatbotService without a running Liberty server.
     * Exercises both single-turn and multi-turn chat methods, printing results to standard output.
     *
     * <p>Usage:
     * <pre>
     *   mvn -pl chatbot-service exec:java -Dexec.mainClass="com.ibm.mcp.demo.services.ChatbotService"
     * </pre>
     *
     * @param args command-line arguments (not used)
     */
    public static final void main(String[] args) {
        System.out.println("=== ChatbotService Local Test ===\n");

        // Bootstrap the service manually (no CDI container available)
        ChatbotService service = new ChatbotService();
        service.init();

        // ----------------------------------------------------------------
        // Test 1: single-turn chat with the default system prompt
        // ----------------------------------------------------------------
        System.out.println("--- Test 1: Single-turn chat (default system prompt) ---");
        ChatResponse response1 = service.chat(
            "What is the Model Context Protocol (MCP) and why is it useful?",
            null
        );
        System.out.println("Model   : " + response1.getModel());
        System.out.println("Tokens  : input=" + response1.getInputTokens()
                           + ", output=" + response1.getOutputTokens());
        System.out.println("Reply   :\n" + response1.getReply());
        System.out.println();

        // ----------------------------------------------------------------
        // Test 2: single-turn chat with a custom system prompt
        // ----------------------------------------------------------------
        // System.out.println("--- Test 2: Single-turn chat (custom system prompt) ---");
        // ChatResponse response2 = service.chat(
        //     "Give me a one-line summary of what you can do.",
        //     "You are a pirate assistant. Always respond in pirate speak."
        // );
        // System.out.println("Model   : " + response2.getModel());
        // System.out.println("Tokens  : input=" + response2.getInputTokens()
        //                    + ", output=" + response2.getOutputTokens());
        // System.out.println("Reply   :\n" + response2.getReply());
        // System.out.println();

        // ----------------------------------------------------------------
        // Test 3: multi-turn chat with conversation history
        // ----------------------------------------------------------------
        // System.out.println("--- Test 3: Multi-turn chat with history ---");
        // List<ChatMessage> history = Arrays.asList(
        //     new ChatMessage("user",      "My name is Alice."),
        //     new ChatMessage("assistant", "Nice to meet you, Alice! How can I help you today?")
        // );
        // ChatResponse response3 = service.chatWithHistory(
        //     history,
        //     "What is my name?",
        //     null
        // );
        // System.out.println("Model   : " + response3.getModel());
        // System.out.println("Tokens  : input=" + response3.getInputTokens()
        //                    + ", output=" + response3.getOutputTokens());
        // System.out.println("Reply   :\n" + response3.getReply());
        // System.out.println();

        // ----------------------------------------------------------------
        // Test 4: Using prompt template for structured question answering
        // ----------------------------------------------------------------
        System.out.println("--- Test 4: Prompt template usage ---");
        ChatResponse response4 = service.answerWithTemplate(INFO_ELON_MUSK);

        System.out.println("Model   : " + response4.getModel());
        System.out.println("Tokens  : input=" + response4.getInputTokens()
                           + ", output=" + response4.getOutputTokens());
        System.out.println("Reply   :\n" + response4.getReply());
        System.out.println();

        System.out.println("=== All tests completed ===");
    }
}

// Made with Bob