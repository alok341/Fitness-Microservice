package com.fitness.userservice.controller;

import com.fitness.userservice.DTO.request.RegisterRequest;
import com.fitness.userservice.DTO.response.UserResponse;
import com.fitness.userservice.model.User;
import com.fitness.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String id) {
        UserResponse userResponse = userService.getUserById(id);
        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register( @Valid @RequestBody RegisterRequest request){
       UserResponse user = userService.register(request);
       return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable String id) {
        Boolean exists = userService.existById(id);
        return ResponseEntity.ok(exists);
    }
}
