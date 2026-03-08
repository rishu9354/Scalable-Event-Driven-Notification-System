package com.producer.notification.service;

import com.producer.notification.model.NotificationEvent;
import jakarta.websocket.SendResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.apache.kafka.clients.producer.RecordMetadata;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class EventPublisherService {
    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;

//    topic name - define here
    private static final String EMAIL_TOPIC = "notification.email";
    private static final String SMS_TOPIC = "notification.sms";
    private static final String PUSH_TOPIC = "notification.push";

//    main method - event publish based on channel

    public void publishEvent(NotificationEvent event){
        log.info("Publishing event: {} for user: {} | channels: {}",
                event.getEventType(), event.getUserId(), event.getChannel());

//        every channel has different topic
        event.getChannel().forEach(channel ->{
            switch (channel.toUpperCase()){
                case "EMAIL" -> sendToTopic(EMAIL_TOPIC,event);
                case "SMS" -> sendToTopic(SMS_TOPIC,event);
                case "PUSH" -> sendToTopic(PUSH_TOPIC,event);
                default -> log.warn("Unknown channel: {}",channel);
            }
        });
    }

//    helper method = send to kafka
    private void sendToTopic(String topic, NotificationEvent event){
        CompletableFuture<SendResult<String, NotificationEvent>> future =
                kafkaTemplate.send(topic, event.getUserId(), event);

//        success yeh fail ka log
        future.whenComplete((result,throwable)->{
            if(throwable != null){
                log.error("Failed to send event to topic: {} | eventID: {} | error: {}",
                        topic, event.getEventId(), throwable.getMessage());
            } else{
                log.info("Event sent successfully | topic: {} | partition: {} | offset: {} | eventID: {}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        event.getEventId());
            }
        });
    }

}
