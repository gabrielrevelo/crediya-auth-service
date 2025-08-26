package com.crediya.auth.r2dbc;

import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRowRepository extends ReactiveCrudRepository<UserRow, Long>, ReactiveQueryByExampleExecutor<UserRow> {
    Mono<Boolean> existsByEmail(String email);
    Mono<UserRow> findByEmail(String email);
}
