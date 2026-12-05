package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.config.TelegramConfig;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class TelegramBotService {

    private final TelegramConfig config;
    private final RestClient restClient = RestClient.create();
    private final AtomicBoolean running = new AtomicBoolean(false);

    private Thread pollingThread;
    private long offset = 0;

    public TelegramBotService(TelegramConfig config) {
        this.config = config;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        running.set(true);

        pollingThread = new Thread(this::pollUpdates);
        pollingThread.setName("telegram-polling");
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    private void pollUpdates() {
        String apiUrl = "https://api.telegram.org/bot"
                + config.getBotToken();

        while (running.get()) {
            try {
                JsonNode response = restClient.get()
                        .uri(apiUrl + "/getUpdates?timeout=25&offset=" + offset)
                        .retrieve()
                        .body(JsonNode.class);

                if (response == null || !response.path("ok").asBoolean()) {
                    continue;
                }

                for (JsonNode update : response.path("result")) {
                    offset = update.path("update_id").asLong() + 1;

                    JsonNode message = update.path("message");

                    if (message.isMissingNode()) {
                        continue;
                    }

                    String text = message.path("text").asText("");
                    long chatId = message.path("chat").path("id").asLong();

                    if (text.startsWith("/start")) {
                        sendWelcome(apiUrl, chatId);
                    }
                }

            } catch (Exception e) {
                System.err.println("Telegram error: " + e.getMessage());

                try {
                    Thread.sleep(3000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void sendWelcome(String apiUrl, long chatId) {

        String text = """
                Добро пожаловать в Dental Materials!

                Приложение для учёта расхода стоматологических материалов.
                """;

        Map<String, Object> payload;

        if (config.getAppUrl() != null && !config.getAppUrl().isBlank()) {

            Map<String, Object> webApp = Map.of("url", config.getAppUrl());

            Map<String, Object> button = Map.of(
                    "text", "Открыть приложение",
                    "web_app", webApp
            );

            Map<String, Object> keyboard = Map.of(
                    "inline_keyboard",
                    new Object[][]{{button}}
            );

            payload = Map.of(
                    "chat_id", chatId,
                    "text", text,
                    "reply_markup", keyboard
            );

        } else {
            payload = Map.of(
                    "chat_id", chatId,
                    "text", text
            );
        }

        restClient.post()
                .uri(apiUrl + "/sendMessage")
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    @PreDestroy
    public void stop() {
        running.set(false);

        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }
}


