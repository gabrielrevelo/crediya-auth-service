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
        return userRepository.existsByEmail(user.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BusinessException("Email is already registered", "EMAIL_ALREADY_EXISTS"));
                    }
                    if (user.getBaseSalary() > 15000000) {
                        return Mono.error(new BusinessException("Salary exceeds the maximum allowed limit", "SALARY_LIMIT_EXCEEDED"));
                    }
                    return userRepository.save(user);
                });
    }
}
