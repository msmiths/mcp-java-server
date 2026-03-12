package com.ibm.mcp.demo.model.documentation;

import java.util.Objects;

/**
 * Represents metadata about the documentation query.
 */
public class Metadata {
    private int totalDocuments;
    private String database;
    private String queryTime;
    private String version;

    public Metadata() {
    }

    public Metadata(int totalDocuments, String database, String queryTime, String version) {
        this.totalDocuments = totalDocuments;
        this.database = database;
        this.queryTime = queryTime;
        this.version = version;
    }

    // Getters and Setters
    public int getTotalDocuments() {
        return totalDocuments;
    }

    public void setTotalDocuments(int totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getQueryTime() {
        return queryTime;
    }

    public void setQueryTime(String queryTime) {
        this.queryTime = queryTime;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "Metadata {\n" +
               "  totalDocuments=" + totalDocuments + "," +
               "  database='" + database + "\',\n" +
               "  queryTime='" + queryTime + "\',\n" +
               ", version='" + version + "\',\n" +
               "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Metadata metadata = (Metadata) o;
        return totalDocuments == metadata.totalDocuments &&
                Objects.equals(database, metadata.database) &&
                Objects.equals(queryTime, metadata.queryTime) &&
                Objects.equals(version, metadata.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalDocuments, database, queryTime, version);
    }
}

// Made with Bob