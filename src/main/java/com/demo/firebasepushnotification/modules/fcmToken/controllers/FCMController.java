package com.demo.firebasepushnotification.modules.fcmToken.controllers;


import com.demo.firebasepushnotification.commons.dto.ApiResponse;
import com.demo.firebasepushnotification.modules.fcmToken.dto.FCMTokenRequest;
import com.demo.firebasepushnotification.modules.fcmToken.dto.NotificationRequest;
import com.demo.firebasepushnotification.modules.fcmToken.services.FCMService;
import com.demo.firebasepushnotification.modules.fcmToken.services.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FCMController {

    @Autowired
    private FCMService fcmService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/fcm-token")
    public ResponseEntity<ApiResponse> registerToken(@Valid @RequestBody FCMTokenRequest fcmTokenRequest) {
        ApiResponse apiResponse = tokenService.saveToken(fcmTokenRequest);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping("/send-notification")
    public ResponseEntity<ApiResponse> sendNotification(@Valid @RequestBody NotificationRequest request) {
        ApiResponse apiResponse = fcmService.sendNotification(request);
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping("/send-topic-notification")
    public ResponseEntity<Map<String, Object>> sendTopicNotification(@Valid @RequestBody NotificationRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String result = fcmService.sendTopicNotification(request);

            response.put("success", true);
            response.put("message", "Topic notification sent successfully");
            response.put("messageId", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error sending topic notification: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
