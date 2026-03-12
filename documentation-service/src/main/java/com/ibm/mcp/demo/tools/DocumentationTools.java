package com.ibm.mcp.demo.tools;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.documentation.Document;
import com.ibm.mcp.demo.model.documentation.DocumentationResponse;
import com.ibm.mcp.demo.model.documentation.Metadata;
import com.ibm.mcp.demo.services.DocumentationService;

import io.openliberty.mcp.annotations.Tool;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class DocumentationTools {

    private static final Logger logger = LoggerFactory.getLogger(DocumentationTools.class);

    @Inject
    private DocumentationService service;

    @Tool(
        name = "get_documentation_from_database", 
        title = "Get the list of documentation from the database.",
        description = "Retrieves documentation from a mocked database. Returns a collection of documentation entries with metadata including titles, categories, content, tags, and authors."
    )
    public DocumentationResponse getDocumentation() {
        List<Document> documents = service.getDocumentation();
        logger.debug("List of documents: {}", documents);

        // Create metadata
        Metadata metadata = new Metadata(
            documents.size(),
            "mocked_documentation_db",
            "15ms",
            "1.0.0"
        );

        return new DocumentationResponse(documents, metadata);
    }
}

// Made with Bob
