package com.tomardevhub.userservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomardevhub.userservice.entities.UserInfoDto;
import com.tomardevhub.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

// This class listens to Kafka topic
// When AuthService sends a "user signed up" event, this receives it
@Service
@RequiredArgsConstructor
public class AuthServiceConsumer {

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    // @KafkaListener tells Spring:
    // "run this method every time a message arrives on this topic"
    // topics = "user_service" (same topic AuthService sends to)
    // groupId = which consumer group this belongs to
    @KafkaListener(
            topics = "${spring.kafka.topic-json.name}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listen(UserInfoDto eventData) {
        try {
            System.out.println("Kafka event received!");
            System.out.println("userId: " + eventData.getUserId());
            System.out.println("firstName: " + eventData.getFirstName());

            if (eventData.getUserId() == null) {
                System.out.println("userId is null — skipping");
                return;
            }
            userService.createOrUpdateUser(eventData);
            System.out.println("User saved: " + eventData.getUserId());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}