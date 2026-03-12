package com.ibm.mcp.demo.agents;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface WebSearchAssistant {
    @UserMessage("""
        You are a web search assistant.
        Use the specified query to search the web and return results.
        Query the web for the following query: {{query}}
        """
    )
    @Agent(
        outputKey = "searchResults",
        description = "Searches the web based on the query"
    )
    String webSearch(@V("query") String query);
}
