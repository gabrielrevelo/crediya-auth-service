package com.crediya.auth.usecase.registeruser;

import com.crediya.auth.model.common.exception.BusinessException;
import com.crediya.auth.model.user.User;
import com.crediya.auth.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class RegisterUserUseCase {

    private final UserRepository userRepository;

    public Mono<User> execute(User user) {
        return checkEmailUniqueness(user.getEmail())
                .then(checkBusinessRules(user))
                .then(userRepository.save(user));
    }

    private Mono<Void> checkEmailUniqueness(String email) {
        return userRepository.existsByEmail(email)
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(new BusinessException(
                        "El correo electrónico ya está registrado", "EMAIL_ALREADY_EXISTS")))
                .then();
    }

    private Mono<Void> checkBusinessRules(User user) {
        return Mono.fromRunnable(() -> {
            if (user.getBaseSalary() > 15000000) {
                throw new BusinessException("El salario excede el límite máximo permitido", "SALARY_LIMIT_EXCEEDED");
            }
        });
    }
}
