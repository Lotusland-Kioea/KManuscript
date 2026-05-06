package com.kmanuscript.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.File;

public class KManuscriptGui extends JFrame {

    private static final String DEFAULT_OUTPUT = "./Document";

    private JTextField cbidField;
    private JTextArea cookieArea;
    private JTextField outputField;
    private JCheckBox overwriteCheck;
    private JCheckBox draftOnlyCheck;
    private static KManuscriptGui instance;

    private JTextArea logArea;
    private JButton downloadButton;
    private JButton browseButton;
    private JButton cookieGuideButton;

    private DownloadWorker currentWorker;

    public KManuscriptGui() {
        instance = this;
        setTitle("KManuscript 阅文作家助手");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setResizable(true);

        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        cbidField = new JTextField(30);

        cookieArea = new JTextArea(3, 30);
        cookieArea.setLineWrap(true);
        cookieArea.setWrapStyleWord(true);

        outputField = new JTextField(DEFAULT_OUTPUT, 30);

        overwriteCheck = new JCheckBox("覆盖已存在文件");
        draftOnlyCheck = new JCheckBox("仅下载草稿");

        downloadButton = new JButton("开始下载");
        downloadButton.setFont(downloadButton.getFont().deriveFont(Font.BOLD, 14f));
        downloadButton.addActionListener(e -> startDownload());

        browseButton = new JButton("浏览...");
        browseButton.addActionListener(e -> chooseDirectory());

        cookieGuideButton = new JButton("Cookie 获取教程");
        cookieGuideButton.addActionListener(e -> showCookieGuide());

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    private void layoutComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: CBID
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("CBID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(cbidField, gbc);

        // Row 1: Cookie label + guide button
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Cookie:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JPanel cookiePanel = new JPanel(new BorderLayout(5, 0));
        JScrollPane cookieScroll = new JScrollPane(cookieArea);
        cookieScroll.setPreferredSize(new Dimension(0, 70));
        cookiePanel.add(cookieScroll, BorderLayout.CENTER);
        cookiePanel.add(cookieGuideButton, BorderLayout.EAST);
        panel.add(cookiePanel, gbc);

        // Row 2: Output path
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("保存路径:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JPanel pathPanel = new JPanel(new BorderLayout(5, 0));
        pathPanel.add(outputField, BorderLayout.CENTER);
        pathPanel.add(browseButton, BorderLayout.EAST);
        panel.add(pathPanel, gbc);

        // Row 3: Options
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 0;
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.add(overwriteCheck);
        optionsPanel.add(draftOnlyCheck);
        panel.add(optionsPanel, gbc);

        // Row 4: Download button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(downloadButton, gbc);

        // Row 5: Log area
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.weightx = 1; gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("日志输出"));
        panel.add(logScroll, gbc);

        add(panel);
    }

    private void chooseDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setCurrentDirectory(new File(outputField.getText()));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            outputField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void startDownload() {
        String cbid = cbidField.getText().trim();
        String cookie = cookieArea.getText().trim();
        String output = outputField.getText().trim();

        if (cbid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入 CBID", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cookie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入 Cookie\n点击右上角的 'Cookie 获取教程' 了解如何获取", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (output.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择保存路径", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }

        logArea.setText("");
        downloadButton.setEnabled(false);
        downloadButton.setText("下载中...");

        currentWorker = new DownloadWorker(
                cbid, cookie, output,
                overwriteCheck.isSelected(),
                draftOnlyCheck.isSelected(),
                false
        );
        currentWorker.execute();
    }

    private void showCookieGuide() {
        String guide = """
                === Cookie 获取教程 ===

                1. 打开浏览器，访问 https://write.qq.com 并登录你的作家账号
                2. 按 F12 打开开发者工具，切换到 Console（控制台）标签
                3. 粘贴以下代码并按回车：
                   copy(document.cookie)
                4. 此时 Cookie 已自动复制到剪贴板，直接粘贴到本程序的 Cookie 输入框即可

                注意：Cookie 有一定的有效期，如果下载过程中提示 Cookie 失效，请重新获取。
                """;

        JTextArea textArea = new JTextArea(guide);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        textArea.setEditable(false);
        textArea.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        // Add copy button
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        JButton copyBtn = new JButton("复制 copy(document.cookie) 代码");
        copyBtn.addActionListener(e -> {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(new StringSelection("copy(document.cookie)"), null);
            copyBtn.setText("已复制到剪贴板！");
        });
        JPanel btnPanel = new JPanel();
        btnPanel.add(copyBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Cookie 获取教程", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void appendLog(String message) {
        if (instance != null && instance.logArea != null) {
            SwingUtilities.invokeLater(() -> {
                instance.logArea.append(message + "\n");
                instance.logArea.setCaretPosition(instance.logArea.getDocument().getLength());
            });
        }
    }

    public static void onDownloadFinished() {
        if (instance != null && instance.downloadButton != null) {
            SwingUtilities.invokeLater(() -> {
                instance.downloadButton.setEnabled(true);
                instance.downloadButton.setText("开始下载");
            });
        }
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new KManuscriptGui().setVisible(true);
        });
    }
}
