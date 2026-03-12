package com.ibm.mcp.demo.model.news;

/**
 * Represents the source of a news article from GNews API.
 */
public class Source {
    private String id;
    private String name;
    private String url;
    private String country;

    public Source() {
    }

    public Source(String id, String name, String url, String country) {
        this.id = id;
        this.name = name;
        this.url = url;
        this.country = country;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return "Source{" +
            "id='" + id + '\'' +
            ", name='" + name + '\'' +
            ", url='" + url + '\'' +
            ", country='" + country + '\'' +
            "}";
    }
}

// Made with Bob