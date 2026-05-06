package com.kmanuscript.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Chapter {

    @JsonProperty("CCID")
    private String ccid;

    @JsonProperty("chaptertitle")
    private String chapterTitle;

    public String getCcid() {
        return ccid;
    }

    public void setCcid(String ccid) {
        this.ccid = ccid;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    @Override
    public String toString() {
        return "Chapter{ccid='" + ccid + "', chapterTitle='" + chapterTitle + "'}";
    }
}
