package com.fitness.ApiGateway.user.DTO.response;


import com.fitness.ApiGateway.user.enums.UserRole;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class UserResponse {

    private String id;
    private String keycloakId;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role = UserRole.USER;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
