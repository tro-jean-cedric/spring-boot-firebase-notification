package com.demo.firebasepushnotification.modules.fcmToken.services;


import com.demo.firebasepushnotification.commons.dto.ApiResponse;
import com.demo.firebasepushnotification.modules.fcmToken.dto.FCMTokenRequest;
import com.demo.firebasepushnotification.modules.fcmToken.models.FCMToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TokenService {

    @Autowired
    private FCMTokenRepository tokenRepository;

    public ApiResponse saveToken(FCMTokenRequest request) {
        try {
            // Check if token already exists
            Optional<FCMToken> existingToken = tokenRepository.findByToken(request.getFcmToken());
            if(existingToken.isEmpty()) {
                existingToken = tokenRepository.findByDeviceName(request.getDeviceName());
            }

            ApiResponse apiResponse = ApiResponse.builder()
                    .status(true)
                    .message("saved successfully")
                    .code(200)
                    .build();

            if (existingToken.isPresent()) {
                // Update existing token
                FCMToken token = existingToken.get();
                token.setDeviceType(request.getDeviceType());
                token.setDeviceName(request.getDeviceName());
                token.setUpdatedAt(LocalDateTime.now());
                FCMToken savedToken = tokenRepository.save(token);
                apiResponse.setData(savedToken);
            } else {
                // Create new token
                FCMToken token = new FCMToken();
                token.setToken(request.getFcmToken());
                token.setDeviceName(request.getDeviceName());
                token.setDeviceType(request.getDeviceType());
                token.setCreatedAt(LocalDateTime.now());
                token.setUpdatedAt(LocalDateTime.now());
                FCMToken savedToken = tokenRepository.save(token);
                apiResponse.setData(savedToken);
            }

            return apiResponse;
        } catch (Exception e) {
            System.err.println("Error saving FCM token: " + e.getMessage());
            return ApiResponse.builder().code(500).message(e.getMessage()).status(false).build();
        }
    }

    public void deleteInvalidToken(String token) {
        try {
            Optional<FCMToken> existingToken = tokenRepository.findByToken(token);
            if (existingToken.isPresent()) {
                tokenRepository.delete(existingToken.get());
                System.out.println("Deleted invalid token: " + token);
            }
        } catch (Exception e) {
            System.err.println("Error deleting invalid token: " + e.getMessage());
        }
    }

    public void cleanupOldTokens(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        List<FCMToken> oldTokens = tokenRepository.findByUpdatedAtBefore(cutoffDate);
        tokenRepository.deleteAll(oldTokens);
        System.out.println("Cleaned up " + oldTokens.size() + " old tokens");
    }
}