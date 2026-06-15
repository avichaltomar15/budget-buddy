package com.tomardevhub.userservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.*;

// DTO = Data Transfer Object
// This is what comes IN from Kafka and HTTP — NOT saved to DB directly
// FIX: removed @Entity — DTOs are never entities
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoDto {

    //@JsonProperty("user_id")
    private String userId;      // ← removed @NonNull

    //@JsonProperty("first_name")
    private String firstName;   // ← removed @NonNull

    //@JsonProperty("last_name")
    private String lastName;    // ← removed @NonNull

    //@JsonProperty("phone_number")
    private Long phoneNumber;   // ← removed @NonNull

    //@JsonProperty("email")
    private String email;       // ← removed @NonNull

    //@JsonProperty("profile_pic")
    private String profilePic;

    // converts this DTO into a UserInfo entity for saving to DB
    // Think of it as: "translate incoming data into DB format"

    public UserInfo transformToUserInfo() {
        return UserInfo.builder()
                .userId(userId)
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phoneNumber)
                .email(email)
                .profilePic(profilePic)
                .build();
    }
}