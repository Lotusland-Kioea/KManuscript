package com.kmanuscript.service;

import com.kmanuscript.model.Book;
import com.kmanuscript.model.Chapter;
import com.kmanuscript.model.Volume;
import com.kmanuscript.util.FileNameSanitizer;
import com.kmanuscript.util.ProgressBar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class DownloadService {

    private static final Logger logger = LoggerFactory.getLogger(DownloadService.class);
    private static final String DRAFT_FOLDER = "草稿";

    private final BookService bookService;
    private final Path outputRoot;
    private final boolean overwrite;

    public DownloadService(BookService bookService, String outputRoot, boolean overwrite) {
        this.bookService = bookService;
        this.outputRoot = Paths.get(outputRoot);
        this.overwrite = overwrite;
    }

    public void downloadAll(Book book, List<Volume> volumes, List<Chapter> drafts) throws IOException, InterruptedException {
        String safeBookTitle = FileNameSanitizer.sanitize(book.getTitle());
        Path bookDir = outputRoot.resolve(safeBookTitle);
        Files.createDirectories(bookDir);

        int totalChapters = drafts.size();
        for (Volume volume : volumes) {
            totalChapters += volume.getChapters().size();
        }

        logger.info("Starting download for '{}' — {} volumes, {} drafts, {} total chapters",
                book.getTitle(), volumes.size(), drafts.size(), totalChapters);

        ProgressBar progressBar = new ProgressBar(totalChapters);
        int downloaded = 0;
        int skipped = 0;
        int failed = 0;

        for (Volume volume : volumes) {
            String safeVolumeTitle = FileNameSanitizer.sanitize(volume.getShowTitle());
            Path volumeDir = bookDir.resolve(safeVolumeTitle);
            Files.createDirectories(volumeDir);

            for (Chapter chapter : volume.getChapters()) {
                String safeChapterTitle = FileNameSanitizer.sanitize(chapter.getChapterTitle());
                Path filePath = volumeDir.resolve(safeChapterTitle + ".txt");

                if (!overwrite && Files.exists(filePath)) {
                    logger.debug("Skipping existing file: {}", filePath);
                    skipped++;
                    progressBar.step(safeChapterTitle + " (skipped)");
                    continue;
                }

                try {
                    String content = bookService.getChapterContent(chapter.getCcid());
                    Files.writeString(filePath, content, StandardCharsets.UTF_8);
                    downloaded++;
                    progressBar.step(safeChapterTitle);
                } catch (Exception e) {
                    failed++;
                    logger.error("Failed to download chapter '{}': {}", chapter.getChapterTitle(), e.getMessage());
                    progressBar.step(safeChapterTitle + " (failed)");
                }
            }
        }

        // Download drafts
        if (!drafts.isEmpty()) {
            Path draftDir = bookDir.resolve(DRAFT_FOLDER);
            Files.createDirectories(draftDir);

            for (Chapter chapter : drafts) {
                String safeChapterTitle = FileNameSanitizer.sanitize(chapter.getChapterTitle());
                Path filePath = draftDir.resolve(safeChapterTitle + ".txt");

                if (!overwrite && Files.exists(filePath)) {
                    logger.debug("Skipping existing draft: {}", filePath);
                    skipped++;
                    progressBar.step(safeChapterTitle + " (skipped)");
                    continue;
                }

                try {
                    String content = bookService.getChapterContent(chapter.getCcid());
                    Files.writeString(filePath, content, StandardCharsets.UTF_8);
                    downloaded++;
                    progressBar.step(safeChapterTitle);
                } catch (Exception e) {
                    failed++;
                    logger.error("Failed to download draft '{}': {}", chapter.getChapterTitle(), e.getMessage());
                    progressBar.step(safeChapterTitle + " (failed)");
                }
            }
        }

        progressBar.finish();
        logger.info("Download complete — downloaded: {}, skipped: {}, failed: {}", downloaded, skipped, failed);
    }
}
