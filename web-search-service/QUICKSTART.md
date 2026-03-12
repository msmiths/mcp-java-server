# Quick Start Guide - AI Agent with Web Search

Get the AI agent up and running in 5 minutes!

## Prerequisites

1. **Java 21** installed
2. **Maven 3.8+** installed
3. **Ollama** installed and running
4. **Tavily API Key** (get one at https://tavily.com)

## Step 1: Install and Start Ollama

```bash
# Install Ollama (if not already installed)
# Visit: https://ollama.ai/download

# Pull the required model
ollama pull gpt-oss:20b

# Start Ollama server (if not already running)
ollama serve
```

## Step 2: Set Environment Variables

```bash
# Required: Your Tavily API key
export TAVILY_API_KEY=your_api_key_here

# Optional: Custom ports
export HTTP_PORT=9080
export HTTPS_PORT=9443
```

## Step 3: Build and Run

```bash
# Navigate to the web-search-service directory
cd web-search-service

# Build the project
mvn clean package

# Run the standalone test (optional)
mvn exec:java -Dexec.mainClass="com.ibm.mcp.demo.services.WebSearchAgentService"

# OR start the Liberty server
mvn liberty:dev
```

## Step 4: Test the Agent

### Option A: Using the Standalone Test

The standalone test will automatically:
1. Search the web for information about AI agents and LangChain
2. Synthesize the results using the LLM
3. Display the answer with sources

Expected output:
```
=== Web Search Agent Service Test ===

Test: Agent Query
-----------------
Model: gpt-oss:20b
Reasoning: Performed web search and synthesized results using LLM

Answer:
[Comprehensive answer about AI agents and LangChain based on web search results]

Sources used:
- [Source 1 Title] (https://...)
- [Source 2 Title] (https://...)
...

=== Test completed successfully ===
```

### Option B: Using MCP Client

Once the server is running, you can use it from an MCP client:

```json
{
  "tool": "ai_research_agent",
  "arguments": {
    "query": "What are the latest developments in AI agents?",
    "maxResults": 5,
    "searchDepth": "basic"
  }
}
```

## Example Queries

Try these research questions:

1. **Technology Research**
   ```
   "What is LangChain4J and how does it compare to Python's LangChain?"
   ```

2. **Current Events**
   ```
   "What are the latest developments in AI safety research?"
   ```

3. **Technical Documentation**
   ```
   "How do I implement tool calling with LangChain4J?"
   ```

4. **Comparative Analysis**
   ```
   "Compare the features of different AI agent frameworks"
   ```

## Troubleshooting

### Issue: "TAVILY_API_KEY not set"
**Solution**: Export the environment variable:
```bash
export TAVILY_API_KEY=your_key_here
```

### Issue: "Connection refused to Ollama"
**Solution**: Start Ollama:
```bash
ollama serve
```

### Issue: "Model not found: gpt-oss:20b"
**Solution**: Pull the model:
```bash
ollama pull gpt-oss:20b
```

### Issue: Slow responses
**Solution**: 
- Use "basic" search depth instead of "advanced"
- Reduce maxResults to 3
- Use a smaller/faster Ollama model

## What's Happening Under the Hood?

1. **Your Query** → Agent receives research question
2. **Web Search** → Tavily API finds relevant web pages
3. **Context Building** → Search results formatted for LLM
4. **LLM Synthesis** → Ollama analyzes and synthesizes information
5. **Response** → Comprehensive answer with citations

## Next Steps

- Read the full [AI_AGENT_README.md](AI_AGENT_README.md) for detailed documentation
- Explore custom system prompts for different use cases
- Integrate with your MCP client application
- Experiment with different search depths and result counts

## Performance Tips

- **Fast queries**: Use `searchDepth: "basic"` and `maxResults: 3`
- **Comprehensive research**: Use `searchDepth: "advanced"` and `maxResults: 10`
- **Token optimization**: Monitor token usage in responses
- **Caching**: Consider caching frequent queries

## Support

For issues or questions:
1. Check the [AI_AGENT_README.md](AI_AGENT_README.md) documentation
2. Review the [WEB_SEARCH_SERVICE_README.md](WEB_SEARCH_SERVICE_README.md)
3. Check Ollama logs: `ollama logs`
4. Check Liberty logs: `web-search-service/target/liberty/wlp/usr/servers/websearch-server/logs/`

---

**Made with Bob** 🤖