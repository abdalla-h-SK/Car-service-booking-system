package com.cars.car_service_booking_system.utils;

import com.cars.car_service_booking_system.entity.Appointment.AppointmentStatus;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationUtil {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendNotification(String userId, Notification notification){
        log.info("sending notification to {} with notification {}", userId, notification);
        messagingTemplate.convertAndSendToUser(
                userId,
                "/notifications",
                notification
        );
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder @ToString
    public static class Notification {

        private AppointmentStatus status;
        private String message;
    }
}
