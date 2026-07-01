package com.fitness.ApiGateway;

import com.fitness.ApiGateway.user.DTO.request.RegisterRequest;
import com.fitness.ApiGateway.user.UserService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeycloakUserSyncFilter implements WebFilter {

    private final UserService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
       String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
         String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        RegisterRequest request = getUserDetails(token);
       if(userId == null) {
           userId = request.getKeycloakId();
           }
       if(userId!= null && token!=null){
           String finalUserId = userId;
           return userService.validateUser(userId).flatMap(exist ->{
               if(!exist){
                   if(request!=null){
                       return userService.registerUser(request).then(Mono.empty());
                   }
                   else{
                          return Mono.empty();
                   }
               }
               else{
                   log.info("User already exists in User Service");
                     return Mono.empty();
               }

           }).then(Mono.defer(() ->{
               ServerHttpRequest mutatedRequest = exchange.getRequest()
                       .mutate()
                       .header("X-User-Id", finalUserId)
                       .build();

               return chain.filter(
                       exchange.mutate()
                               .request(mutatedRequest)
                               .build()
               );           }));
       }
        return null;
    }

    private RegisterRequest getUserDetails(String token) {
        try {
         String tokenWithoutBearer = token.replace("Bearer ", "").trim();
         SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
         JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
         RegisterRequest request = new RegisterRequest();
            request.setKeycloakId(claims.getStringClaim("sub"));
            request.setPassword("dummyPassword"); // Keycloak handles authentication, so we can set a dummy password
            request.setEmail(claims.getStringClaim("email"));
            request.setFirstName(claims.getStringClaim("given_name"));
            request.setLastName(claims.getStringClaim("family_name"));
            return request;

        } catch (Exception e) {
            log.error("Error fetching user details from Keycloak: {}", e.getMessage());
            return null;
        }
    }
}
