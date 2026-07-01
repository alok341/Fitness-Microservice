package com.fitness.ApiGateway.user;


import com.fitness.ApiGateway.user.DTO.request.RegisterRequest;
import com.fitness.ApiGateway.user.DTO.response.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId) {
        try {
           return userServiceWebClient.get()
                    .uri("/users/{id}/validate", userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .onErrorResume(WebClientResponseException.class, e -> {
                       if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                           return Mono.error(new RuntimeException("User not found in User Service"));
                       } else {
                           return Mono.error(e);
                       }
                   });

        } catch (WebClientResponseException e) {
            if (e.getStatusCode().is4xxClientError()) {
                return Mono.just(false);
            } else {
                return Mono.error(e);
            }
        }
    }

    public Mono<UserResponse> registerUser(RegisterRequest request) {
        log.info("Calling User Registration Api for {}",request.getEmail());
        return userServiceWebClient.post()
                .uri("/users/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.error(new RuntimeException("Bad Request: "+ e.getMessage()));
                    } else {
                        return Mono.error(new RuntimeException("Unexpected Error: "+ e.getMessage()));
                    }
                });
    }
}
