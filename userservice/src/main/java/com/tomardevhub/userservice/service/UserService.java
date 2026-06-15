package com.tomardevhub.userservice.service;

import com.tomardevhub.userservice.entities.UserInfo;
import com.tomardevhub.userservice.entities.UserInfoDto;
import com.tomardevhub.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@Service
@RequiredArgsConstructor
public class UserService {

    // this object is required
    @Autowired
    private final UserRepository userRepository;

    // Creates user if they don't exist, updates if they do
    // Called by: AuthServiceConsumer (via Kafka) and UserController (via HTTP)
    public UserInfoDto createOrUpdateUser(UserInfoDto userInfoDto) {

        // UnaryOperator<UserInfo> = function that takes UserInfo and returns UserInfo
        // This runs when user ALREADY EXISTS in DB → update them
        UnaryOperator<UserInfo> updatingUser = existingUser -> {
            return userRepository.save(userInfoDto.transformToUserInfo());
            // transformToUserInfo() converts DTO → Entity before saving
        };

        // Supplier<UserInfo> = function that takes nothing and returns UserInfo
        // This runs when user DOES NOT EXIST in DB → create them
        Supplier<UserInfo> createUser = () -> {
            return userRepository.save(userInfoDto.transformToUserInfo());
        };

        // The elegant create-or-update pattern:
        // findByUserId → if found: run updatingUser → if not found: run createUser
        UserInfo userInfo = userRepository.findByUserId(userInfoDto.getUserId())
                .map(updatingUser)      // user exists → update
                .orElseGet(createUser); // user doesn't exist → create

        // Convert saved Entity back to DTO and return
        return new UserInfoDto(
                userInfo.getUserId(),
                userInfo.getFirstName(),
                userInfo.getLastName(),
                userInfo.getPhoneNumber(),
                userInfo.getEmail(),
                userInfo.getProfilePic()
        );
    }

    // Fetches user profile by userId
    // Called by: UserController GET endpoint
    public UserInfoDto getUser(UserInfoDto userInfoDto) throws Exception {
        Optional<UserInfo> userInfoOpt = userRepository.findByUserId(userInfoDto.getUserId());
        if (userInfoOpt.isEmpty()) {
            throw new Exception("User not found with id: " + userInfoDto.getUserId());
        }
        UserInfo userInfo = userInfoOpt.get();
        return new UserInfoDto(
                userInfo.getUserId(),
                userInfo.getFirstName(),
                userInfo.getLastName(),
                userInfo.getPhoneNumber(),
                userInfo.getEmail(),
                userInfo.getProfilePic()
        );
    }
}