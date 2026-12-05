package com.medical.bot.medicalbot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig {

    @Value("${telegram.bot-token}")
    private String botToken;

    @Value("${telegram.app-url:}")
    private String appUrl;

    public String getBotToken() {
        return botToken;
    }

    public String getAppUrl() {
        return appUrl;
    }
}
