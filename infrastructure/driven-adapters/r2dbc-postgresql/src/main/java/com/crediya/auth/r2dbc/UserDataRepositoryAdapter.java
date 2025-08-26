package com.crediya.auth.r2dbc;

import com.crediya.auth.model.user.User;
import com.crediya.auth.model.user.gateways.UserRepository;
import com.crediya.auth.r2dbc.helper.ReactiveAdapterOperations;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Slf4j
@Repository
public class UserDataRepositoryAdapter
        extends ReactiveAdapterOperations<User, UserData, Long, UserDataRepository>
        implements UserRepository {
    public UserDataRepositoryAdapter (UserDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.mapBuilder(d,User.UserBuilder.class).build());
    }

    @Override
    public Mono<User> save(User user) {
        log.info("Saving user to database: {}", user);
        return super.save(user)
                .doOnSuccess(savedUser -> log.info("User saved successfully: {}", savedUser))
                .doOnError(error -> log.error("Error saving user to database: {}", error.getMessage(), error))
                .onErrorMap(error -> {
                    log.error("Database save operation failed for user: {}", user.getEmail(), error);
                    return new RuntimeException("Database operation failed", error);
                });
    }

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        log.info("Checking if email exists: {}", email);
        return repository.existsByEmail(email)
                .doOnNext(exists -> log.debug("Email exists check result: {}", exists))
                .doOnError(error -> log.error("Error checking email existence: {}", error.getMessage(), error))
                .onErrorReturn(false);
    }

    @Override
    public Mono<User> findByEmail(String email) {
        log.info("Finding user by email: {}", email);
        return repository.findByEmail(email)
                .map(this::toEntity)
                .doOnSuccess(user -> log.info("User found: {}", user))
                .doOnError(error -> log.error("Error finding user by email: {}", error.getMessage(), error))
                .onErrorResume(error -> {
                    log.warn("Failed to find user by email {}: {}", email, error.getMessage());
                    return Mono.empty();
                });
    }
}
