# WebSphere Liberty RAG Agent - Quick Start Guide

Get up and running with the Liberty RAG Agent in 10 minutes.

## Prerequisites

Before you begin, ensure you have:

- ✅ Java 21 or later installed
- ✅ Maven 3.8 or later installed
- ✅ WebSphere Liberty 26.0.0.2 or later
- ✅ API keys for:
  - Tavily (for web crawling)
  - Pinecone (for vector storage)
  - OpenAI (for answer generation)

## Step 1: Get API Keys

### Tavily API Key
1. Visit [https://tavily.com](https://tavily.com)
2. Sign up for a free account
3. Copy your API key from the dashboard

### Pinecone API Key
1. Visit [https://www.pinecone.io](https://www.pinecone.io)
2. Sign up for a free account
3. Create a new index named `liberty-docs` with:
   - Dimensions: 384
   - Metric: cosine
4. Copy your API key, environment, and project ID

### OpenAI API Key
1. Visit [https://platform.openai.com](https://platform.openai.com)
2. Sign up and add billing information
3. Create a new API key

## Step 2: Configure Environment

Edit `liberty-rag-agent/src/main/liberty/config/server.env`:

```bash
# Tavily API Configuration
TAVILY_API_KEY=tvly-your-actual-key-here

# Pinecone Configuration
PINECONE_API_KEY=your-pinecone-key-here
PINECONE_ENVIRONMENT=us-west1-gcp
PINECONE_PROJECT_ID=your-project-id-here
PINECONE_INDEX_NAME=liberty-docs
PINECONE_NAMESPACE=default

# OpenAI Configuration
OPENAI_API_KEY=sk-your-openai-key-here
```

## Step 3: Build the Project

```bash
cd liberty-rag-agent
mvn clean package
```

This will:
- Compile all Java code
- Run unit tests
- Create the WAR file

## Step 4: Start the Server

```bash
mvn liberty:run
```

Wait for the message:
```
[AUDIT   ] CWWKF0011I: The rag-agent-server server is ready to run a smarter planet.
```

The server is now running on:
- HTTP: http://localhost:9085
- HTTPS: https://localhost:9445

## Step 5: Wait for Automatic Indexing

**Good news!** The documentation is automatically indexed when the server starts.

**Check indexing progress:**
```bash
curl http://localhost:9085/rag/tools/liberty_docs_status
```

**Expected output:**
```json
{
  "ready": true,
  "status": "RAG Service Status: ready=true...",
  "info": "WebSphere Liberty Documentation Agent...",
  "indexing": {
    "completed": false,
    "inProgress": true,
    "chunksIndexed": 0,
    "status": "Indexing in progress..."
  }
}
```

⏱️ **Note:** Indexing takes 10-30 minutes. The application is available immediately, but answers improve as indexing progresses.

**To disable auto-indexing:** Set `LIBERTY_DOCS_AUTO_INDEX=false` in server.env

**To manually trigger indexing:**
```bash
curl -X POST http://localhost:9085/rag/tools/liberty_docs_index \
  -H "Content-Type: application/json" \
  -d '{}'
```

## Step 6: Ask Your First Question (Even During Indexing!)

```bash
curl -X POST http://localhost:9085/rag/tools/liberty_docs_query \
  -H "Content-Type: application/json" \
  -d '{
    "query": "How do I configure SSL in WebSphere Liberty?",
    "maxResults": 5,
    "includeSources": true
  }'
```

**Expected output:**
```json
{
  "answer": "To configure SSL in WebSphere Liberty, you need to...",
  "query": "How do I configure SSL in WebSphere Liberty?",
  "processingTimeMs": 1234,
  "sources": [
    {
      "url": "https://www.ibm.com/docs/en/was-liberty/core?topic=...",
      "title": "Configuring SSL",
      "category": "security",
      "relevanceScore": 0.95
    }
  ]
}
```

## Step 7: Monitor Indexing Progress

Check indexing status at any time:

```bash
curl http://localhost:9085/rag/tools/liberty_docs_status
```

**When indexing is complete:**
```json
{
  "ready": true,
  "status": "RAG Service Status: ready=true, vectorStore=true, chatModel=true, embeddingService=true",
  "info": "WebSphere Liberty Documentation Agent\nVersion: 1.0.0\n...",
  "indexing": {
    "completed": true,
    "inProgress": false,
    "chunksIndexed": 150,
    "status": "Indexing completed: 150 chunks indexed"
  }
}
```

## Common Issues

### Issue: "Vector store is not available"

**Solution:** Check your Pinecone configuration:
1. Verify API key is correct
2. Ensure index exists with correct dimensions (384)
3. Check environment and project ID

### Issue: "Chat model is not available"

**Solution:** Check your OpenAI configuration:
1. Verify API key is correct
2. Ensure you have billing enabled
3. Check you have sufficient credits

### Issue: "Failed to crawl documentation"

**Solution:** Check your Tavily configuration:
1. Verify API key is correct
2. Check your internet connection
3. Ensure you haven't exceeded rate limits

## Next Steps

Now that you're up and running:

1. **Try different queries:**
   ```bash
   # Configuration questions
   curl -X POST http://localhost:9085/rag/tools/liberty_docs_query \
     -H "Content-Type: application/json" \
     -d '{"query": "How do I configure a datasource?"}'
   
   # Feature questions
   curl -X POST http://localhost:9085/rag/tools/liberty_docs_query \
     -H "Content-Type: application/json" \
     -d '{"query": "What features are available for REST services?"}'
   
   # Troubleshooting questions
   curl -X POST http://localhost:9085/rag/tools/liberty_docs_query \
     -H "Content-Type: application/json" \
     -d '{"query": "How do I debug startup issues?"}'
   ```

2. **Monitor indexing progress:**
   ```bash
   # Watch indexing status
   watch -n 10 'curl -s http://localhost:9085/rag/tools/liberty_docs_status | jq .indexing'
   ```

3. **Integrate with your application:**
   ```java
   @Inject
   private LibertyDocumentationAgent agent;
   
   public void askQuestion() {
       RagQueryResponse response = agent.askQuestion(
           "How do I configure SSL?"
       );
       System.out.println(response.getAnswer());
   }
   ```

4. **Customize the configuration:**
   - Set `LIBERTY_DOCS_AUTO_INDEX=false` to disable auto-indexing
   - Set `LIBERTY_DOCS_BASE_URL` to crawl different documentation
   - Adjust chunk size in DocumentCrawlerService
   - Change the number of results returned
   - Modify the LLM temperature for different response styles

## Performance Tips

- **First query is slower:** The embedding model loads on first use (~5 seconds)
- **Subsequent queries are fast:** Typically 1-3 seconds
- **Increase maxResults:** For more comprehensive answers (but slower)
- **Decrease maxResults:** For faster responses (but less context)

## Getting Help

- 📖 Read the full [README.md](README.md)
- 🐛 Check the logs: `logs/liberty-rag-agent.log`
- 💬 Review the [WebSphere Liberty documentation](https://www.ibm.com/docs/en/was-liberty/core)

## What's Next?

- Explore the [full API documentation](README.md#mcp-tools)
- Learn about [customization options](README.md#performance-considerations)
- Review the [architecture](README.md#architecture)

---

Made with Bob