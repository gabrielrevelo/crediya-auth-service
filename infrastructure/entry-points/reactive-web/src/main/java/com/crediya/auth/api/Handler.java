package com.crediya.auth.api;

import com.crediya.auth.api.dto.ApiResponse;
import com.crediya.auth.api.dto.RegisterUserRequestDTO;
import com.crediya.auth.api.dto.UserResponseDTO;
import com.crediya.auth.model.user.User;
import com.crediya.auth.usecase.registeruser.RegisterUserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {
    private final RegisterUserUseCase registerUserUseCase;

    public Mono<ServerResponse> registerUser(ServerRequest request) {
        log.info("Received user registration request");

        return request.bodyToMono(RegisterUserRequestDTO.class)
                .doOnNext(req -> log.info("Processing registration for email: {}", req.getEmail()))
                .map(this::toUser)
                .doOnNext(user -> log.debug("User mapped from request: {}", user))
                .flatMap(registerUserUseCase::execute)
                .doOnNext(savedUser -> log.info("User registered successfully with ID: {}", savedUser.getId()))
                .map(this::toResponse)
                .map(userResponse -> ApiResponse.success("User registered successfully", userResponse))
                .doOnNext(response -> log.debug("Response created for user registration"))
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    private User toUser(RegisterUserRequestDTO request) {
        return User.builder()
                .name(request.getName())
                .lastName(request.getLastName())
                .birthDate(request.getBirthDate())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .baseSalary(request.getBaseSalary())
                .build();
    }

    private UserResponseDTO toResponse(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .lastName(user.getLastName())
                .birthDate(user.getBirthDate())
                .address(user.getAddress())
                .phone(user.getPhone())
                .email(user.getEmail())
                .baseSalary(user.getBaseSalary())
                .build();
    }
}