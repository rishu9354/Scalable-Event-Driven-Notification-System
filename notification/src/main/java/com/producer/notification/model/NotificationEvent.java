package com.producer.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
//    every event has there unique ID - for duplicate detect ko redis dekh lenge
    @Builder.Default
    private String eventId = UUID.randomUUID().toString();

//    kis user ko notification bhejna hai
    private String userId;

//    Order placed, payment_done
    private String eventType;

//    kahan bhejna hai ? email.sms,push
    private List<String> channel;

//    extra details - orderId, amt,etc
    private EventPayload payload;

    // HIGH, MEDIUM, LOW
    @Builder.Default
    private String priority = "MEDIUM";

//    kitni baar retry hua -default 0
    @Builder.Default
    private int retryCount = 0;

//    kab create hua hai
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

//    inner class - order detailed

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventPayload{
        private String orderId;
        private Double amount;
        private String customerEmail;
        private String customerPhone;
        private String message;       // Custom message agar chahiye
    }
}
