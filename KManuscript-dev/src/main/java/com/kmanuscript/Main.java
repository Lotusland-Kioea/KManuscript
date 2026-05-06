package com.kmanuscript;

import com.kmanuscript.client.ApiClient;
import com.kmanuscript.gui.KManuscriptGui;
import com.kmanuscript.model.Book;
import com.kmanuscript.model.Chapter;
import com.kmanuscript.model.Volume;
import com.kmanuscript.service.BookService;
import com.kmanuscript.service.DownloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

import java.util.List;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "kmanuscript",
        mixinStandardHelpOptions = true,
        version = "1.0.0",
        description = "阅文作家助手 — 批量下载后台稿件"
)
public class Main implements Callable<Integer> {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final String DEFAULT_OUTPUT = "./Document";

    @CommandLine.Option(names = {"--cbid"}, description = "书籍ID，从 write.qq.com 后台URL获取")
    private String cbid;

    @CommandLine.Option(names = {"--cookie"}, description = "登录Cookie，可通过浏览器F12开发者工具获取")
    private String cookie;

    @CommandLine.Option(names = {"--output", "-o"}, defaultValue = DEFAULT_OUTPUT, description = "保存根目录，默认: ${DEFAULT-VALUE}")
    private String output;

    @CommandLine.Option(names = {"--overwrite"}, description = "覆盖已存在的本地文件")
    private boolean overwrite;

    @CommandLine.Option(names = {"--draft-only"}, description = "仅下载草稿章节")
    private boolean draftOnly;

    @CommandLine.Option(names = {"--published-only"}, description = "仅下载已发布的分卷章节")
    private boolean publishedOnly;

    @CommandLine.Option(names = {"--cookie-guide"}, description = "打印Cookie获取教程")
    private boolean cookieGuide;

    public static void main(String[] args) {
        if (args.length == 0) {
            KManuscriptGui.launch();
            return;
        }
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        if (cookieGuide) {
            printCookieGuide();
            return 0;
        }

        if (cbid == null || cbid.isBlank()) {
            System.err.println("Error: --cbid is required.");
            System.err.println("Usage: java -jar kmanuscript-1.0.0.jar --cbid <CBID> --cookie <COOKIE>");
            return 1;
        }
        if (cookie == null || cookie.isBlank()) {
            System.err.println("Error: --cookie is required.");
            System.err.println("Run with --cookie-guide for instructions on how to obtain your Cookie.");
            return 1;
        }

        logger.info("Initializing KManuscript...");

        ApiClient apiClient = new ApiClient(cbid, cookie);

        logger.info("Validating Cookie...");
        if (!apiClient.validateCookie()) {
            System.err.println("Cookie validation failed. Your Cookie may have expired or is incorrect.");
            System.err.println("Run with --cookie-guide for instructions on how to obtain a fresh Cookie.");
            return 1;
        }
        logger.info("Cookie is valid.");

        BookService bookService = new BookService(apiClient, cbid);

        logger.info("Fetching book info...");
        Book book = bookService.getBookInfo();
        logger.info("Book: {}", book.getTitle());

        List<Volume> volumes = List.of();
        List<Chapter> drafts = List.of();

        if (!draftOnly) {
            logger.info("Fetching published chapters...");
            volumes = bookService.getVolumeChapters();
            logger.info("Found {} volumes", volumes.size());
        }

        if (!publishedOnly) {
            logger.info("Fetching draft chapters...");
            drafts = bookService.getDraftChapters();
            logger.info("Found {} drafts", drafts.size());
        }

        if (volumes.isEmpty() && drafts.isEmpty()) {
            logger.warn("No chapters found to download.");
            return 0;
        }

        DownloadService downloadService = new DownloadService(bookService, output, overwrite);
        downloadService.downloadAll(book, volumes, drafts);

        return 0;
    }

    private void printCookieGuide() {
        System.out.println("""
                === Cookie 获取教程 ===

                1. 打开浏览器，访问 https://write.qq.com 并登录你的作家账号
                2. 按 F12 打开开发者工具，切换到 Console（控制台）标签
                3. 粘贴以下代码并按回车：
                   copy(document.cookie)
                4. 此时 Cookie 已自动复制到剪贴板，直接粘贴到 --cookie 参数即可

                注意：Cookie 有一定的有效期，如果下载过程中提示 Cookie 失效，请重新获取。
                """);
    }
}
