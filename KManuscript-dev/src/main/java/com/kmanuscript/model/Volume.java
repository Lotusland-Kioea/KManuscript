package com.kmanuscript.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Volume {

    @JsonProperty("showtitle")
    private String showTitle;

    @JsonProperty("chapters")
    private List<Chapter> chapters;

    public String getShowTitle() {
        return showTitle;
    }

    public void setShowTitle(String showTitle) {
        this.showTitle = showTitle;
    }

    public List<Chapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters;
    }

    @Override
    public String toString() {
        return "Volume{showTitle='" + showTitle + "', chapters=" + (chapters == null ? 0 : chapters.size()) + "}";
    }
}
