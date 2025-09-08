package com.demo.firebasepushnotification.modules.fcmToken.services;


import com.demo.firebasepushnotification.commons.dto.ApiResponse;
import com.demo.firebasepushnotification.modules.fcmToken.dto.NotificationRequest;
import com.google.firebase.messaging.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FCMService {

    @Autowired
    private TokenService tokenService;

    public ApiResponse sendNotification(NotificationRequest request) {
        String token = request.getFcmToken();
        try {
            Message message = buildMessage(request, token);
            FirebaseMessaging.getInstance().send(message);
            return ApiResponse.builder().status(true).code(200).message("notification sent").build();
        } catch (FirebaseMessagingException e) {
            return ApiResponse.builder().status(false).code(500).message(e.getMessage()).build();
        }
    }

    public String sendTopicNotification(NotificationRequest request) throws FirebaseMessagingException {
        if (request.getTopic() == null) {
            throw new IllegalArgumentException("Topic is required for topic notifications");
        }

        Message message = buildTopicMessage(request);
        return FirebaseMessaging.getInstance().send(message);
    }

    public void sendMulticastNotification(NotificationRequest request, List<String> tokens) throws FirebaseMessagingException {
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("No tokens provided for multicast");
        }

        MulticastMessage message = buildMulticastMessage(request, tokens);
        BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(message);

        // Log results
        System.out.println("Successfully sent messages: " + response.getSuccessCount());
        System.out.println("Failed messages: " + response.getFailureCount());

        // Handle failed tokens (optional: remove invalid tokens)
        handleFailedTokens(tokens, response);
    }

    private Message buildMessage(NotificationRequest request, String token) {
        Map<String, String> data = buildDataPayload(request);

        Notification notification = Notification.builder()
                .setTitle(request.getTitle())
                .setBody(request.getBody())
                .setImage(request.getImageUrl())
                .build();

        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .setNotification(AndroidNotification.builder()
                        .setTitle(request.getTitle())
                        .setBody(request.getBody())
                        .setImage(request.getImageUrl())
                        .setChannelId("high_importance_channel")
                        .setColor("#FF0000")
                        .setSound("default")
                        .build())
                .build();

        ApnsConfig apnsConfig = ApnsConfig.builder()
                .setAps(Aps.builder()
                        .setAlert(ApsAlert.builder()
                                .setTitle(request.getTitle())
                                .setBody(request.getBody())
                                .build())
                        .setSound("default")
                        .setBadge(1)
                        .setContentAvailable(true)
                        .build())
                .build();

        return Message.builder()
                .setToken(token)
                .setNotification(notification)
                .setAndroidConfig(androidConfig)
                .setApnsConfig(apnsConfig)
                .putAllData(data)
                .build();
    }

    private Message buildTopicMessage(NotificationRequest request) {
        Map<String, String> data = buildDataPayload(request);

        Notification notification = Notification.builder()
                .setTitle(request.getTitle())
                .setBody(request.getBody())
                .setImage(request.getImageUrl())
                .build();

        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .setNotification(AndroidNotification.builder()
                        .setTitle(request.getTitle())
                        .setBody(request.getBody())
                        .setImage(request.getImageUrl())
                        .setChannelId("high_importance_channel")
                        .setColor("#FF0000")
                        .setSound("default")
                        .build())
                .build();

        ApnsConfig apnsConfig = ApnsConfig.builder()
                .setAps(Aps.builder()
                        .setAlert(ApsAlert.builder()
                                .setTitle(request.getTitle())
                                .setBody(request.getBody())
                                .build())
                        .setSound("default")
                        .setBadge(1)
                        .setContentAvailable(true)
                        .build())
                .build();

        return Message.builder()
                .setTopic(request.getTopic())
                .setNotification(notification)
                .setAndroidConfig(androidConfig)
                .setApnsConfig(apnsConfig)
                .putAllData(data)
                .build();
    }

    private MulticastMessage buildMulticastMessage(NotificationRequest request, List<String> tokens) {
        Map<String, String> data = buildDataPayload(request);

        Notification notification = Notification.builder()
                .setTitle(request.getTitle())
                .setBody(request.getBody())
                .setImage(request.getImageUrl())
                .build();

        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .setNotification(AndroidNotification.builder()
                        .setTitle(request.getTitle())
                        .setBody(request.getBody())
                        .setImage(request.getImageUrl())
                        .setChannelId("high_importance_channel")
                        .setColor("#FF0000")
                        .setSound("default")
                        .build())
                .build();

        ApnsConfig apnsConfig = ApnsConfig.builder()
                .setAps(Aps.builder()
                        .setAlert(ApsAlert.builder()
                                .setTitle(request.getTitle())
                                .setBody(request.getBody())
                                .build())
                        .setSound("default")
                        .setBadge(1)
                        .setContentAvailable(true)
                        .build())
                .build();

        return MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(notification)
                .setAndroidConfig(androidConfig)
                .setApnsConfig(apnsConfig)
                .putAllData(data)
                .build();
    }

    private Map<String, String> buildDataPayload(NotificationRequest request) {
        Map<String, String> data = new HashMap<>();

        // Add custom data from request
        if (request.getData() != null) {
            data.putAll(request.getData());
        }

        // Add navigation data
        if (request.getAction() != null) {
            data.put("action", request.getAction());
        }

        // Add timestamp
        data.put("timestamp", String.valueOf(System.currentTimeMillis()));

        return data;
    }


    private void handleFailedTokens(List<String> tokens, BatchResponse response) {
        List<SendResponse> responses = response.getResponses();
        for (int i = 0; i < responses.size(); i++) {
            SendResponse sendResponse = responses.get(i);
            if (!sendResponse.isSuccessful()) {
                String failedToken = tokens.get(i);
                FirebaseMessagingException exception = sendResponse.getException();

                if (exception != null) {
                    String errorCode = exception.getErrorCode().toString();
                    System.err.println("Failed to send to token: " + failedToken + ", Error: " + errorCode);

                    // Remove invalid tokens
                    if ("INVALID_REGISTRATION_TOKEN".equals(errorCode) ||
                            "UNREGISTERED".equals(errorCode)) {
                        tokenService.deleteInvalidToken(failedToken);
                    }
                }
            }
        }
    }

}



