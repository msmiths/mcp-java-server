# AI Agent with Web Search - LangChain4J Integration

This document describes the AI agent implementation that uses LangChain4J to orchestrate web searches and provide intelligent responses.

## Overview

The AI Agent service demonstrates how to build an intelligent research assistant that:
1. Uses LangChain4J for AI orchestration
2. Integrates with the Tavily web search API
3. Synthesizes information from multiple sources
4. Provides well-reasoned, cited answers
5. Exposes functionality through MCP (Model Context Protocol) tools

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    MCP Client (e.g., Claude)                │
└────────────────────────┬────────────────────────────────────┘
                         │ MCP Protocol
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              WebSearchAgentTools (MCP Tool)                 │
│              - ai_research_agent                            │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│           WebSearchAgentService (LangChain4J)               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  1. Receive query                                    │   │
│  │  2. Call WebSearchService to search web              │   │
│  │  3. Format search results as context                 │   │
│  │  4. Send to Ollama LLM for synthesis                 │   │
│  │  5. Return comprehensive answer with sources         │   │
│  └──────────────────────────────────────────────────────┘   │
└────────────┬───────────────────────────┬────────────────────┘
             │                           │
             ▼                           ▼
┌────────────────────────┐   ┌──────────────────────────┐
│  WebSearchService      │   │  OllamaChatModel         │
│  (Tavily API)          │   │  (LangChain4J)           │
└────────────────────────┘   └──────────────────────────┘
```

## Components

### 1. Model Classes

#### [`AgentRequest.java`](src/main/java/com/ibm/mcp/demo/model/websearch/AgentRequest.java)
Request model for agent queries:
- `query`: The research question
- `systemPrompt`: Optional custom instructions
- `maxResults`: Number of search results to consider
- `searchDepth`: "basic" or "advanced" search

#### [`AgentResponse.java`](src/main/java/com/ibm/mcp/demo/model/websearch/AgentResponse.java)
Response model containing:
- `answer`: The synthesized answer
- `reasoning`: Explanation of the agent's process
- `sources`: List of sources used
- `model`: LLM model name
- `inputTokens` / `outputTokens`: Token usage statistics

### 2. Core Service

#### [`WebSearchAgentService.java`](src/main/java/com/ibm/mcp/demo/services/WebSearchAgentService.java)

The main agent service that orchestrates the research process:

**Key Features:**
- Uses LangChain4J's `OllamaChatModel` for LLM integration
- Implements a two-step research process:
  1. **Search Phase**: Queries Tavily API for relevant information
  2. **Synthesis Phase**: Uses LLM to analyze and synthesize results
- Configurable system prompts for different use cases
- Token usage tracking for monitoring

**Configuration:**
```java
MODEL_NAME = "gpt-oss:20b"
OLLAMA_BASE_URL = "http://localhost:11434"
TIMEOUT_SECONDS = 120
```

**Default System Prompt:**
The agent is instructed to:
- Use web search to find relevant information
- Analyze results carefully
- Synthesize information into clear answers
- Cite sources by mentioning URLs
- Be honest about information gaps

### 3. MCP Tool Wrapper

#### [`WebSearchAgentTools.java`](src/main/java/com/ibm/mcp/demo/tools/WebSearchAgentTools.java)

Exposes the agent functionality as an MCP tool:

**Tool Name:** `ai_research_agent`

**Parameters:**
- `query` (required): The research question
- `systemPrompt` (optional): Custom agent instructions
- `maxResults` (optional): Number of search results (1-20, default: 5)
- `searchDepth` (optional): "basic" or "advanced" (default: "basic")

**Returns:** `AgentResponse` with answer, reasoning, sources, and token usage

## Usage Examples

### 1. Using the MCP Tool

From an MCP client (e.g., Claude Desktop):

```json
{
  "tool": "ai_research_agent",
  "arguments": {
    "query": "What are the latest developments in AI agents and LangChain?",
    "maxResults": 5,
    "searchDepth": "basic"
  }
}
```

### 2. Direct Service Usage

```java
@Inject
private WebSearchAgentService agentService;

public void research() {
    AgentResponse response = agentService.processQuery(
        "What is the Model Context Protocol?",
        null,  // Use default system prompt
        5,     // Max 5 search results
        "basic" // Basic search depth
    );
    
    System.out.println("Answer: " + response.getAnswer());
    System.out.println("Sources: " + response.getSources().size());
    System.out.println("Tokens: " + response.getInputTokens() + " in, " 
                      + response.getOutputTokens() + " out");
}
```

### 3. Custom System Prompt

```java
AgentResponse response = agentService.processQuery(
    "Explain quantum computing",
    "You are a physics professor. Provide a technical but accessible explanation.",
    3,
    "advanced"
);
```

## Testing

### Standalone Testing

Run the service's main method to test without a server:

```bash
# Set required environment variables
export TAVILY_API_KEY=your_api_key_here

# Run the test
cd web-search-service
mvn exec:java -Dexec.mainClass="com.ibm.mcp.demo.services.WebSearchAgentService"
```

### Integration Testing

1. Start Ollama with the required model:
```bash
ollama pull gpt-oss:20b
ollama serve
```

2. Start the Liberty server:
```bash
mvn liberty:dev
```

3. Test via MCP client or REST API

## Configuration

### Environment Variables

Required:
- `TAVILY_API_KEY`: Your Tavily API key for web search

Optional:
- `HTTP_PORT`: HTTP port (default: 9080)
- `HTTPS_PORT`: HTTPS port (default: 9443)

### Liberty Server Configuration

The service requires these Liberty features:
- `mcpServer-1.0`: MCP protocol support
- `enterpriseBeansLite-4.0`: CDI and dependency injection
- `transportSecurity-1.0`: HTTPS support
- `beanValidation-3.0`: Input validation

## Dependencies

### LangChain4J
```xml
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j</artifactId>
    <version>1.11.0</version>
</dependency>

<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-ollama</artifactId>
    <version>1.11.0</version>
</dependency>
```

### OpenLiberty MCP
```xml
<dependency>
    <groupId>io.openliberty.mcp</groupId>
    <artifactId>mcp-core</artifactId>
    <version>1.0.110</version>
</dependency>
```

## How It Works

### Research Process Flow

1. **Query Reception**
   - User submits a research question via MCP tool
   - System validates input parameters

2. **Web Search Phase**
   - Agent calls `WebSearchService.search()`
   - Tavily API returns relevant web pages
   - Results include titles, URLs, content snippets, and relevance scores

3. **Context Preparation**
   - Search results are formatted into a structured context
   - Each source is numbered and includes:
     - Title
     - URL (for citation)
     - Content snippet

4. **LLM Synthesis**
   - Context + user query sent to Ollama via LangChain4J
   - System prompt guides the LLM to:
     - Analyze all sources
     - Synthesize information
     - Cite sources by URL
     - Provide clear, accurate answers

5. **Response Assembly**
   - LLM's answer is packaged with metadata
   - Sources are attached for reference
   - Token usage is tracked
   - Response returned to client

### Example Flow

```
User Query: "What is LangChain4J?"
    ↓
Web Search: Finds 5 relevant pages about LangChain4J
    ↓
Context: "Based on these sources:
         1. LangChain4J Documentation (https://...)
         2. GitHub Repository (https://...)
         ..."
    ↓
LLM: Analyzes sources and generates answer
    ↓
Response: "LangChain4J is a Java library for building LLM applications...
          [Sources: https://..., https://...]"
```

## Advanced Features

### Custom System Prompts

Tailor the agent's behavior for specific use cases:

```java
// Academic research
String academicPrompt = "You are an academic researcher. " +
    "Prioritize peer-reviewed sources and provide detailed citations.";

// Technical documentation
String technicalPrompt = "You are a technical writer. " +
    "Focus on code examples and implementation details.";

// News analysis
String newsPrompt = "You are a news analyst. " +
    "Focus on recent developments and multiple perspectives.";
```

### Search Depth Control

- **Basic**: Fast, top results only
  - Use for: Quick facts, simple questions
  - Response time: ~2-5 seconds

- **Advanced**: Comprehensive, deeper search
  - Use for: Research, complex topics
  - Response time: ~5-10 seconds

### Token Management

Monitor and optimize token usage:

```java
AgentResponse response = agentService.processQuery(...);
int totalTokens = response.getInputTokens() + response.getOutputTokens();
double cost = calculateCost(totalTokens);
logger.info("Query cost: {} tokens (${:.4f})", totalTokens, cost);
```

## Best Practices

1. **Query Formulation**
   - Be specific and clear
   - Include context when needed
   - Use questions for better results

2. **System Prompts**
   - Keep them concise but clear
   - Define the agent's role and constraints
   - Specify output format if needed

3. **Search Configuration**
   - Start with basic search for speed
   - Use advanced search for complex topics
   - Limit maxResults to control token usage

4. **Error Handling**
   - Handle API failures gracefully
   - Provide fallback responses
   - Log errors for debugging

5. **Performance**
   - Cache frequent queries if possible
   - Monitor token usage
   - Set appropriate timeouts

## Troubleshooting

### Common Issues

**Issue**: "TAVILY_API_KEY not set"
- **Solution**: Set the environment variable before starting the server

**Issue**: "Connection refused to Ollama"
- **Solution**: Ensure Ollama is running: `ollama serve`

**Issue**: "Model not found"
- **Solution**: Pull the model: `ollama pull gpt-oss:20b`

**Issue**: "Timeout during LLM call"
- **Solution**: Increase `TIMEOUT_SECONDS` or use a smaller model

**Issue**: "Empty search results"
- **Solution**: Check Tavily API key and query formulation

## Future Enhancements

Potential improvements:
1. **Multi-turn conversations**: Maintain conversation history
2. **Source ranking**: Prioritize authoritative sources
3. **Fact verification**: Cross-reference multiple sources
4. **Streaming responses**: Real-time answer generation
5. **Custom tools**: Add more specialized research tools
6. **Caching**: Cache search results for common queries
7. **Analytics**: Track query patterns and performance

## References

- [LangChain4J Documentation](https://docs.langchain4j.dev/)
- [Tavily API Documentation](https://docs.tavily.com/)
- [Model Context Protocol](https://modelcontextprotocol.io/)
- [OpenLiberty MCP](https://openliberty.io/)

## License

This implementation is part of the MCP Java Server demo project.

---

**Made with Bob** 🤖