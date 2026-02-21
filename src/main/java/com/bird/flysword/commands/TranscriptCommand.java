package com.bird.flysword.commands;

import com.bird.flysword.Flysword;
import com.bird.flysword.utils.TranscriptKeyPointExtractor;
import com.bird.flysword.utils.TranscriptKeyPointExtractor.KeyPoint;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Handles the /flyswordtranscript command.
 *
 * <p>Usage: {@code /flyswordtranscript analyze <filename>}
 *
 * <p>The transcript file must be placed in {@code plugins/flysword/transcripts/<filename>}.
 * Each key point extracted from the physiology transcript is displayed as the
 * full quoted sentence from the source text.
 */
public class TranscriptCommand implements CommandExecutor {

    /** Maximum file size (in bytes) accepted to prevent out-of-memory errors. */
    private static final long MAX_FILE_SIZE_BYTES = 1024 * 1024; // 1 MB

    private final Flysword plugin;
    private final TranscriptKeyPointExtractor extractor;

    public TranscriptCommand(Flysword plugin) {
        this.plugin = plugin;
        this.extractor = new TranscriptKeyPointExtractor();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "analyze":
            case "analyse":
                if (args.length < 2) {
                    sender.sendMessage("§c用法: /flyswordtranscript analyze <檔案名稱>");
                    return true;
                }
                analyzeTranscript(sender, args[1]);
                break;

            default:
                sendHelp(sender);
                break;
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§l=== 生理學文字稿關鍵點提取 ===");
        sender.sendMessage("§e/flyswordtranscript analyze <檔案名稱> §7- 從文字稿提取生理學關鍵點");
        sender.sendMessage("§7文字稿檔案請放置於: §eplugins/flysword/transcripts/");
    }

    private void analyzeTranscript(CommandSender sender, String fileName) {
        // Prevent path traversal
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            sender.sendMessage("§c無效的檔案名稱！");
            return;
        }

        File transcriptsDir = new File(plugin.getDataFolder(), TRANSCRIPTS_DIR);
        if (!transcriptsDir.exists()) {
            transcriptsDir.mkdirs();
        }

        File transcriptFile = new File(transcriptsDir, fileName);
        if (!transcriptFile.exists()) {
            sender.sendMessage("§c找不到文字稿檔案: §e" + fileName);
            sender.sendMessage("§7請將檔案放置於: §eplugins/flysword/transcripts/");
            return;
        }

        if (transcriptFile.length() > MAX_FILE_SIZE_BYTES) {
            sender.sendMessage("§c文字稿檔案過大（超過 1 MB），請縮減後再試。");
            return;
        }

        String content;
        try {
            content = new String(Files.readAllBytes(transcriptFile.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            sender.sendMessage("§c讀取檔案時發生錯誤: " + e.getMessage());
            plugin.getLogger().warning("Failed to read transcript file '" + fileName + "': " + e.getMessage());
            return;
        }

        List<KeyPoint> keyPoints = extractor.extractKeyPoints(content);

        if (keyPoints.isEmpty()) {
            sender.sendMessage("§e在文字稿中未找到生理學相關關鍵點。");
            return;
        }

        sender.sendMessage("§6§l=== 生理學文字稿關鍵點 (" + fileName + ") ===");
        sender.sendMessage("§7共找到 §e" + keyPoints.size() + " §7個關鍵點：");

        int index = 1;
        for (KeyPoint kp : keyPoints) {
            sender.sendMessage("§a[" + index + "] §7關鍵詞: §e" + kp.getMatchedKeyword());
            sender.sendMessage("§f\"" + kp.getQuote() + "\"");
            index++;
        }
    }
}
