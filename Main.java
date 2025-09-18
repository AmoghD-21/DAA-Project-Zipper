package com.project.compressionbot;

import com.project.compressionbot.bot.TelegramBotHandler;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);

            // 🔹 Replace with your actual bot username and token
            String BOT_USERNAME = "MyCompressionBot";
            String BOT_TOKEN = "8407635245:AAGFSNLiV-6IQC8cM7N2V2ZCktGiuFFboG0";

            TelegramBotHandler bot = new TelegramBotHandler(BOT_USERNAME, BOT_TOKEN);
            botsApi.registerBot(bot);

            System.out.println("✅ Bot started successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
