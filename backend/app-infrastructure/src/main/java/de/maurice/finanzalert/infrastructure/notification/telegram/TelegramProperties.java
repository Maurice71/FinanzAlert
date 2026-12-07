package de.maurice.finanzalert.infrastructure.notification.telegram;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram.bot")
public record TelegramProperties(String token, Long defaultChatId) {
}
