package com.crediya.auth.api;

import com.crediya.auth.api.dto.RegisterUserRequestDTO;
import com.crediya.auth.api.dto.UserResponseDTO;
import com.crediya.auth.model.common.exception.BusinessException;
import com.crediya.auth.model.common.exception.ValidationException;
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
                .flatMap(registerUserUseCase::execute)
                .map(this::toResponse)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .onErrorResume(this::handleError);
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

    private Mono<ServerResponse> handleError(Throwable error) {
        log.error("Error in user registration: {}", error.getMessage(), error);

        if (error instanceof ValidationException validationError) {
            return ServerResponse.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue("Error de validación: " + validationError.getMessage());
        }

        if (error instanceof BusinessException businessError) {
            return ServerResponse.status(HttpStatus.CONFLICT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue("Error de negocio: " + businessError.getMessage());
        }

        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("Error interno del servidor");
    }

}
