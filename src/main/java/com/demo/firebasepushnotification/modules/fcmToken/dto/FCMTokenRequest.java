package com.demo.firebasepushnotification.modules.fcmToken.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class FCMTokenRequest {

    @NotBlank(message = "FCM token is required")
    private String fcmToken;

    @NotBlank(message = "Device type is required")
    private String deviceType; // "ios" or "android"

    private String deviceName;

    private LocalDateTime timestamp;

}
