package com.kmanuscript.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.kmanuscript.client.ApiClient;
import com.kmanuscript.model.Book;
import com.kmanuscript.model.Chapter;
import com.kmanuscript.model.Volume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final ApiClient apiClient;
    private final String cbid;

    public BookService(ApiClient apiClient, String cbid) {
        this.apiClient = apiClient;
        this.cbid = cbid;
    }

    public Book getBookInfo() throws IOException, InterruptedException {
        String url = "https://write.qq.com/Contentv3/Novel/getnovel/CBID/" + cbid;
        JsonNode root = apiClient.fetchJson(url);
        JsonNode result = root.get("result");
        if (result == null || result.get("novel") == null) {
            throw new IOException("Invalid response: missing 'result.novel' field");
        }
        Book book = new Book();
        JsonNode novel = result.get("novel");
        if (novel.has("title")) {
            book.setTitle(novel.get("title").asText());
        }
        if (novel.has("cbid")) {
            book.setCbid(novel.get("cbid").asText());
        }
        return book;
    }

    public List<Volume> getVolumeChapters() throws IOException, InterruptedException {
        String url = "https://write.qq.com/Contentv3/Chapter/getVolumeChapters/CBID/" + cbid;
        JsonNode root = apiClient.fetchJson(url);
        JsonNode result = root.get("result");
        if (result == null || result.get("volumes") == null) {
            return Collections.emptyList();
        }

        List<Volume> volumes = new ArrayList<>();
        for (JsonNode volNode : result.get("volumes")) {
            Volume volume = new Volume();
            if (volNode.has("showtitle")) {
                volume.setShowTitle(volNode.get("showtitle").asText());
            }
            volume.setChapters(parseChapters(volNode.get("chapters")));
            volumes.add(volume);
        }
        return volumes;
    }

    public List<Chapter> getDraftChapters() throws IOException, InterruptedException {
        String url = "https://write.qq.com/Contentv3/Chapter/getDraftChapters/CBID/" + cbid;
        JsonNode root = apiClient.fetchJson(url);
        JsonNode result = root.get("result");
        if (result == null || result.get("chapters") == null) {
            return Collections.emptyList();
        }
        return parseChapters(result.get("chapters"));
    }

    private List<Chapter> parseChapters(JsonNode chaptersNode) {
        List<Chapter> chapters = new ArrayList<>();
        if (chaptersNode == null || !chaptersNode.isArray()) {
            return chapters;
        }
        for (JsonNode chNode : chaptersNode) {
            Chapter chapter = new Chapter();
            if (chNode.has("CCID")) {
                chapter.setCcid(chNode.get("CCID").asText());
            }
            if (chNode.has("chaptertitle")) {
                chapter.setChapterTitle(chNode.get("chaptertitle").asText());
            }
            chapters.add(chapter);
        }
        return chapters;
    }

    public String getChapterContent(String ccid) throws IOException, InterruptedException {
        String url = "https://write.qq.com/Contentv3/Chapter/getChapter/CBID/" + cbid + "/CCID/" + ccid;
        JsonNode root = apiClient.fetchJson(url);
        JsonNode result = root.get("result");
        if (result == null || result.get("chapter") == null || result.get("chapter").get("content") == null) {
            throw new IOException("Invalid response: missing chapter content for CCID=" + ccid);
        }
        return result.get("chapter").get("content").asText();
    }
}
