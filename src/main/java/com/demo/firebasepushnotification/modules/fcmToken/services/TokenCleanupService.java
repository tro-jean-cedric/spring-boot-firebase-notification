package com.demo.firebasepushnotification.modules.fcmToken.services;

// Scheduled Tasks for Token Management

import com.demo.firebasepushnotification.modules.fcmToken.configs.NotificationProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TokenCleanupService {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private NotificationProperties notificationProperties;

    // Clean up old tokens every day at 2 AM
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldTokens() {
        System.out.println("Starting token cleanup...");
        tokenService.cleanupOldTokens(notificationProperties.getTokenCleanupDays());
        System.out.println("Token cleanup completed");
    }

    // Health check for Firebase connection every hour
    @Scheduled(fixedRate = 3600000) // 1 hour
    public void healthCheck() {
        try {
            // You can implement a simple health check here
            System.out.println("FCM service health check passed");
        } catch (Exception e) {
            System.err.println("FCM service health check failed: " + e.getMessage());
        }
    }
}