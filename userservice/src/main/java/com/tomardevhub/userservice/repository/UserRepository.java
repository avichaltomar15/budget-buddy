package com.tomardevhub.userservice.repository;

import com.tomardevhub.userservice.entities.UserInfo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// This interface extends CrudRepository to provide basic CRUD operations for UserInfoDto entities.
// this repository will be used by the AuthServiceConsumer(the class in userService which listens to kafka from authService) ..
// to save and retrieve user information from the database.

// FIX: CrudRepository should use UserInfo (entity) not UserInfoDto (DTO)
// Repository always works with entities — never DTOs
@Repository
public interface UserRepository extends CrudRepository<UserInfo, String> {
    Optional<UserInfo> findByUserId(String userId);
    // Optional means: might find a user, might not — handle both cases
}