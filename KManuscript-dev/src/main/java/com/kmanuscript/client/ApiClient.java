package com.kmanuscript.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private static final int MAX_RETRIES = 3;
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String cookie;
    private final String cbid;

    public ApiClient(String cbid, String cookie) {
        this.cbid = cbid;
        this.cookie = cookie;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public JsonNode fetchJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .header("Referer", "https://write.qq.com/portal/booknovels/chaptertmp/CBID/" + cbid)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:122.0) Gecko/20100101 Firefox/122.0")
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "zh-CN,zh;q=0.8,zh-TW;q=0.7,zh-HK;q=0.5,en-US;q=0.3,en;q=0.2")
                .header("X-Requested-With", "XMLHttpRequest")
                .header("Cookie", cookie)
                .GET()
                .build();

        int attempt = 0;
        while (true) {
            attempt++;
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    return objectMapper.readTree(response.body());
                }
                if (response.statusCode() == 401 || response.statusCode() == 403) {
                    throw new IOException("Cookie may have expired (HTTP " + response.statusCode() + "). Please re-copy your Cookie from the browser.");
                }
                throw new IOException("HTTP " + response.statusCode() + ": " + response.body());
            } catch (IOException e) {
                if (attempt >= MAX_RETRIES) {
                    throw e;
                }
                long backoff = (long) Math.pow(2, attempt) * 1000;
                logger.warn("Request failed (attempt {}/{}), retrying in {}ms: {}", attempt, MAX_RETRIES, backoff, e.getMessage());
                Thread.sleep(backoff);
            }
        }
    }

    public boolean validateCookie() {
        try {
            String url = "https://write.qq.com/Contentv3/Novel/getnovel/CBID/" + cbid;
            JsonNode root = fetchJson(url);
            // 原版 Python 代码从不检查 code，直接取 result
            // 实际 API 返回 code=1000000 但 result 存在即表示成功
            return root != null && root.has("result");
        } catch (Exception e) {
            logger.error("Cookie validation failed: {}", e.getMessage());
            return false;
        }
    }
}
