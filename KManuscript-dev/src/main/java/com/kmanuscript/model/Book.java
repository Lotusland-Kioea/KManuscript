package com.kmanuscript.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Book {

    @JsonProperty("title")
    private String title;

    @JsonProperty("cbid")
    private String cbid;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCbid() {
        return cbid;
    }

    public void setCbid(String cbid) {
        this.cbid = cbid;
    }

    @Override
    public String toString() {
        return "Book{title='" + title + "', cbid='" + cbid + "'}";
    }
}
