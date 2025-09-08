package com.demo.firebasepushnotification.modules.fcmToken.services;


import com.demo.firebasepushnotification.modules.fcmToken.models.FCMToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FCMTokenRepository extends JpaRepository<FCMToken, Long> {

    Optional<FCMToken> findByToken(String token);

    Optional<FCMToken> findByDeviceName(String token);

    List<FCMToken> findByUpdatedAtBefore(LocalDateTime cutoffDate);

}




