package com.demo.firebasepushnotification.modules.fcmToken.configs;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "notification")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NotificationProperties {
    private int tokenCleanupDays = 30;
    private int maxTokensPerUser = 5;
}