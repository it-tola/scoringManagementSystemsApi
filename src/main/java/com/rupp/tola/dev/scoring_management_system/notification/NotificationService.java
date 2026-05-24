package com.rupp.tola.dev.scoring_management_system.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final SimpMessagingTemplate simpMessagingTemplate;
    public void sendMessage(String UserId, Notification notification) {
        log.info("Sending notification to user {} with payload {}", UserId, notification);
        simpMessagingTemplate.convertAndSendToUser(
                UserId,
                "/notification",
                notification
        );
    }
}
