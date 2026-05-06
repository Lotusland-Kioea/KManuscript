package com.kmanuscript.util;

public class ProgressBar {

    private final int total;
    private final int width;
    private int current;

    public ProgressBar(int total) {
        this(total, 40);
    }

    public ProgressBar(int total, int width) {
        this.total = total;
        this.width = width;
        this.current = 0;
    }

    public void step(String label) {
        current++;
        int filled = total == 0 ? 0 : (int) ((double) current / total * width);
        int percent = total == 0 ? 0 : (int) ((double) current / total * 100);
        String bar = "[" + "=".repeat(filled) + " ".repeat(width - filled) + "]";
        String text = String.format("\r%s %d%% (%d/%d) %s", bar, percent, current, total, label == null ? "" : label);
        System.out.print(text);
        if (current >= total) {
            System.out.println();
        }
    }

    public void finish() {
        if (current < total) {
            current = total;
            step("Done");
        }
    }
}
