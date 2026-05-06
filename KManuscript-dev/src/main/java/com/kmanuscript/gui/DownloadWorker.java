package com.kmanuscript.gui;

import com.kmanuscript.client.ApiClient;
import com.kmanuscript.model.Book;
import com.kmanuscript.model.Chapter;
import com.kmanuscript.model.Volume;
import com.kmanuscript.service.BookService;
import com.kmanuscript.util.FileNameSanitizer;

import javax.swing.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class DownloadWorker extends SwingWorker<Void, String> {

    private final String cbid;
    private final String cookie;
    private final String outputPath;
    private final boolean overwrite;
    private final boolean draftOnly;
    private final boolean publishedOnly;

    public DownloadWorker(String cbid, String cookie, String outputPath,
                          boolean overwrite, boolean draftOnly, boolean publishedOnly) {
        this.cbid = cbid;
        this.cookie = cookie;
        this.outputPath = outputPath;
        this.overwrite = overwrite;
        this.draftOnly = draftOnly;
        this.publishedOnly = publishedOnly;
    }

    @Override
    protected Void doInBackground() throws Exception {
        publish("Initializing...");

        ApiClient apiClient = new ApiClient(cbid, cookie);

        publish("Validating Cookie...");
        if (!apiClient.validateCookie()) {
            publish("ERROR: Cookie validation failed. Your Cookie may have expired or is incorrect.");
            publish("Tip: Re-copy your Cookie from the browser (F12 → Console → copy(document.cookie)).");
            return null;
        }
        publish("Cookie is valid.");

        BookService bookService = new BookService(apiClient, cbid);

        publish("Fetching book info...");
        Book book = bookService.getBookInfo();
        publish("Book: " + book.getTitle());

        List<Volume> volumes = List.of();
        List<Chapter> drafts = List.of();

        if (!draftOnly) {
            publish("Fetching published chapters...");
            volumes = bookService.getVolumeChapters();
            int totalChapters = volumes.stream().mapToInt(v -> v.getChapters().size()).sum();
            publish("Found " + volumes.size() + " volumes, " + totalChapters + " chapters.");
        }

        if (!publishedOnly) {
            publish("Fetching draft chapters...");
            drafts = bookService.getDraftChapters();
            publish("Found " + drafts.size() + " drafts.");
        }

        if (volumes.isEmpty() && drafts.isEmpty()) {
            publish("No chapters found to download.");
            return null;
        }

        String safeBookTitle = FileNameSanitizer.sanitize(book.getTitle());
        Path bookDir = Paths.get(outputPath).resolve(safeBookTitle);
        Files.createDirectories(bookDir);

        int downloaded = 0;
        int skipped = 0;
        int failed = 0;

        for (Volume volume : volumes) {
            if (isCancelled()) {
                publish("Download cancelled by user.");
                return null;
            }

            String safeVolumeTitle = FileNameSanitizer.sanitize(volume.getShowTitle());
            Path volumeDir = bookDir.resolve(safeVolumeTitle);
            Files.createDirectories(volumeDir);

            for (Chapter chapter : volume.getChapters()) {
                if (isCancelled()) {
                    publish("Download cancelled by user.");
                    return null;
                }
                int[] counts = saveChapter(chapter, volumeDir, "", bookService);
                downloaded += counts[0];
                skipped += counts[1];
                failed += counts[2];
            }
        }

        if (!drafts.isEmpty()) {
            Path draftDir = bookDir.resolve("草稿");
            Files.createDirectories(draftDir);

            for (Chapter chapter : drafts) {
                if (isCancelled()) {
                    publish("Download cancelled by user.");
                    return null;
                }
                int[] counts = saveChapter(chapter, draftDir, " (draft)", bookService);
                downloaded += counts[0];
                skipped += counts[1];
                failed += counts[2];
            }
        }

        publish("========================================");
        publish("Download complete!");
        publish("Downloaded: " + downloaded + " | Skipped: " + skipped + " | Failed: " + failed);
        publish("Files saved to: " + bookDir.toAbsolutePath());

        return null;
    }

    private int[] saveChapter(Chapter chapter, Path dir, String labelSuffix, BookService bookService) {
        String safeChapterTitle = FileNameSanitizer.sanitize(chapter.getChapterTitle());
        Path filePath = dir.resolve(safeChapterTitle + ".txt");

        if (!overwrite && Files.exists(filePath)) {
            publish("[SKIP] " + safeChapterTitle + labelSuffix);
            return new int[]{0, 1, 0};
        }

        try {
            String content = bookService.getChapterContent(chapter.getCcid());
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
            publish("[OK] " + safeChapterTitle + labelSuffix);
            return new int[]{1, 0, 0};
        } catch (Exception e) {
            publish("[FAIL] " + safeChapterTitle + labelSuffix + " — " + e.getMessage());
            return new int[]{0, 0, 1};
        }
    }

    @Override
    protected void process(List<String> chunks) {
        for (String msg : chunks) {
            KManuscriptGui.appendLog(msg);
        }
    }

    @Override
    protected void done() {
        KManuscriptGui.onDownloadFinished();
    }
}
