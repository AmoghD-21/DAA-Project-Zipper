package com.project.compressionbot.bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.File;

public class TelegramBotHandler extends TelegramLongPollingBot {

    private final String BOT_USERNAME;
    private final String BOT_TOKEN;
    private final FileHandler fileHandler;
    private String currentAction = "";

    public TelegramBotHandler(String username, String token) {
        this.BOT_USERNAME = username;
        this.BOT_TOKEN = token;
        this.fileHandler = new FileHandler(this);
    }

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        return BOT_TOKEN;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage()) {
            Message message = update.getMessage();
            Long chatId = message.getChatId();

            if (message.hasText()) {
                String text = message.getText();

                if (text.equals("/start")) {
                    sendText(chatId, "👋 Hello! Send me a file and I can compress or decompress it for you.\nUse /compress or /decompress.");
                } else if (text.equals("/compress")) {
                    currentAction = "compress";
                    sendText(chatId, "📂 Please send the file you want to compress.");
                } else if (text.equals("/decompress")) {
                    currentAction = "decompress";
                    sendText(chatId, "📂 Please send the file you want to decompress.");
                } else {
                    sendText(chatId, "⚡ Unknown command. Use /compress or /decompress.");
                }
            } else if (message.hasDocument()) {
                Document doc = message.getDocument();
                if (!currentAction.isEmpty()) {
                    fileHandler.handleFile(chatId, doc, currentAction);
                    currentAction = ""; // reset action after processing
                } else {
                    sendText(chatId, "⚠ Please specify first whether to /compress or /decompress.");
                }
            }
        }
    }

    // ✅ Send text messages
    public void sendText(Long chatId, String text) {
        try {
            SendMessage msg = new SendMessage(chatId.toString(), text);
            execute(msg);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    // ✅ Send back files
    public void sendDocument(String chatId, File file, String caption) {
        try {
            SendDocument sendDoc = new SendDocument();
            sendDoc.setChatId(chatId);
            sendDoc.setDocument(new InputFile(file));
            sendDoc.setCaption(caption);

            execute(sendDoc);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
