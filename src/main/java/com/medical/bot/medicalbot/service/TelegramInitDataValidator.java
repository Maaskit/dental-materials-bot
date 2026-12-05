package com.medical.bot.medicalbot.service;

import com.medical.bot.medicalbot.config.TelegramConfig;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramInitDataValidator {

    private static final long MAX_AGE_SECONDS = 86400;
    private static final long FUTURE_TOLERANCE_SECONDS = 60;

    private final TelegramConfig telegramConfig;

    public TelegramInitDataValidator(TelegramConfig telegramConfig) {
        this.telegramConfig = telegramConfig;
    }

    public boolean isValid(String initData) {
        if (initData == null || initData.isBlank()) {
            return false;
        }

        try {
            Map<String, String> parameters = parseInitData(initData);

            String receivedHash = parameters.remove("hash");

            if (receivedHash == null || !receivedHash.matches("[0-9a-fA-F]{64}")) {
                return false;
            }

            String authDateValue = parameters.get("auth_date");

            if (authDateValue == null) {
                return false;
            }

            long authDate = Long.parseLong(authDateValue);
            long now = System.currentTimeMillis() / 1000;

            if (authDate > now + FUTURE_TOLERANCE_SECONDS) {
                return false;
            }

            if (now - authDate > MAX_AGE_SECONDS) {
                return false;
            }

            String dataCheckString = parameters.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(entry -> entry.getKey() + "=" + entry.getValue())
                    .reduce((first, second) -> first + "\n" + second)
                    .orElse("");

            byte[] secretKey = hmac(
                    "WebAppData".getBytes(StandardCharsets.UTF_8),
                    telegramConfig.getBotToken().getBytes(StandardCharsets.UTF_8)
            );

            byte[] calculatedHash = hmac(
                    secretKey,
                    dataCheckString.getBytes(StandardCharsets.UTF_8)
            );

            byte[] providedHash = HexFormat.of().parseHex(receivedHash);

            return MessageDigest.isEqual(calculatedHash, providedHash);

        } catch (Exception exception) {
            return false;
        }
    }

    public Long getUserId(String initData) {
        if (initData == null || initData.isBlank()) {
            return null;
        }

        try {
            Map<String, String> parameters = parseInitData(initData);
            String userJson = parameters.get("user");

            if (userJson == null) {
                return null;
            }

            Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*(\\d+)");
            Matcher matcher = pattern.matcher(userJson);

            if (!matcher.find()) {
                return null;
            }

            return Long.parseLong(matcher.group(1));

        } catch (Exception exception) {
            return null;
        }
    }

    private Map<String, String> parseInitData(String initData) {
        Map<String, String> parameters = new TreeMap<>();

        for (String part : initData.split("&")) {
            String[] pair = part.split("=", 2);

            if (pair.length != 2) {
                return Map.of();
            }

            String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);

            String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);

            if (parameters.put(key, value) != null) {
                return Map.of();
            }
        }

        return parameters;
    }

    private byte[] hmac(byte[] key, byte[] data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data);
    }
}
