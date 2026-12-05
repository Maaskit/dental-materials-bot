package com.medical.bot.medicalbot.config;

import com.medical.bot.medicalbot.service.TelegramInitDataValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TelegramAuthInterceptor implements HandlerInterceptor {

    private final TelegramInitDataValidator validator;
    private final boolean authEnabled;
    private final Set<Long> allowedUserIds;

    public TelegramAuthInterceptor(
            TelegramInitDataValidator validator,
            @Value("${telegram.auth.enabled:true}") boolean authEnabled,
            @Value("${telegram.allowed-user-ids:}") String allowedUserIds
    ) {
        this.validator = validator;
        this.authEnabled = authEnabled;

        this.allowedUserIds = Arrays.stream(allowedUserIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        if (!authEnabled) {
            return true;
        }

        String initData = request.getHeader("X-Telegram-Init-Data");

        if (!validator.isValid(initData)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Telegram authorization");
            return false;
        }

        Long telegramUserId = validator.getUserId(initData);

        if (telegramUserId == null || !allowedUserIds.contains(telegramUserId)) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return false;
        }

        return true;
    }
}
