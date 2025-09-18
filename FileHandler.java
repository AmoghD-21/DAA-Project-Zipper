package com.project.compressionbot.bot;

import org.apache.commons.io.FileUtils;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class FileHandler {

    private final TelegramBotHandler bot;

    public FileHandler(TelegramBotHandler bot) {
        this.bot = bot;
    }

    public void handleFile(Long chatId, Document doc, String mode) {
        try {
            // Download the file from Telegram servers
            File tgFile = bot.execute(new org.telegram.telegrambots.meta.api.methods.GetFile(doc.getFileId()));
            String fileUrl = tgFile.getFileUrl(bot.getBotToken());

            java.io.File downloadedFile = new java.io.File("downloads/" + doc.getFileName());
            downloadedFile.getParentFile().mkdirs();
            FileUtils.copyURLToFile(new java.net.URL(fileUrl), downloadedFile);

            java.io.File out;

            if ("compress".equalsIgnoreCase(mode)) {
                // Always return a .zip
                out = new java.io.File("downloads/" + removeExtension(doc.getFileName()) + ".zip");
                compressToZip(downloadedFile, out);
                bot.sendDocument(chatId.toString(), out, "✅ File compressed into ZIP");
            } else if ("decompress".equalsIgnoreCase(mode)) {
                // Extract the first file inside the ZIP
                out = decompressFromZip(downloadedFile, "downloads/");
                bot.sendDocument(chatId.toString(), out, "✅ File decompressed from ZIP");
            } else {
                bot.sendText(chatId, "❌ Unknown mode. Use /compress or /decompress");
            }

        } catch (Exception e) {
            System.err.println("[ERROR] File handling failed: " + e.getMessage());
            e.printStackTrace();
            bot.sendText(chatId, "❌ File handling failed: " + e.getMessage());
        }
    }

    // Helper: Compress into ZIP
    private void compressToZip(java.io.File inputFile, java.io.File zipFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            try (FileInputStream fis = new FileInputStream(inputFile)) {
                ZipEntry entry = new ZipEntry(inputFile.getName());
                zos.putNextEntry(entry);

                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) > 0) {
                    zos.write(buffer, 0, len);
                }
                zos.closeEntry();
            }
        }
    }

    // Helper: Decompress ZIP (extract first file)
    private java.io.File decompressFromZip(java.io.File zipFile, String outputDir) throws IOException {
        java.io.File outputFile = null;
        try (FileInputStream fis = new FileInputStream(zipFile);
             ZipInputStream zis = new ZipInputStream(fis)) {
            ZipEntry entry = zis.getNextEntry();
            if (entry != null) {
                outputFile = new java.io.File(outputDir + entry.getName());
                outputFile.getParentFile().mkdirs();
                try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
                zis.closeEntry();
            }
        }
        return outputFile;
    }

    // Helper: remove extension from filename
    private String removeExtension(String fileName) {
        int i = fileName.lastIndexOf('.');
        return (i > 0) ? fileName.substring(0, i) : fileName;
    }
}
