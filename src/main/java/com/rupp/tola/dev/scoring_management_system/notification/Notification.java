package com.rupp.tola.dev.scoring_management_system.notification;

import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class Notification {

    private NotificationStatus status;

    private String message;

    private String type;

    private LocalDateTime timestamp;

}