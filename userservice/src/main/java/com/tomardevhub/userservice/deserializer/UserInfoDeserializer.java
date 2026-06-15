package com.tomardevhub.userservice.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomardevhub.userservice.entities.UserInfoDto;
import org.apache.kafka.common.serialization.Deserializer;

import java.util.Map;

public class UserInfoDeserializer implements Deserializer<UserInfoDto> {

    // FIX: create ObjectMapper once — not inside deserialize() on every call
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public UserInfoDto deserialize(String topic, byte[] bytes) {
        UserInfoDto user = null;
        try {
            String jsonString = new String(bytes);
            System.out.println("Deserializing: " + jsonString); // ← add this
            user = objectMapper.readValue(bytes, UserInfoDto.class);
            System.out.println("Deserialized userId: " + user.getUserId()); // ← add this
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("DESERIALIZATION FAILED: " + e.getMessage()); // ← add this
        }
        return user;
    }

    @Override
    public void close() {}
}