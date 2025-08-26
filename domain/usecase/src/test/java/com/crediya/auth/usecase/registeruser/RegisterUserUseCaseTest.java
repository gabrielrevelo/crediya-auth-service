package com.crediya.auth.usecase.registeruser;

import com.crediya.auth.model.common.exception.BusinessException;
import com.crediya.auth.model.user.User;
import com.crediya.auth.model.user.gateways.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterUserUseCaseTest {

    private UserRepository userRepository;
    private RegisterUserUseCase useCase;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        useCase = new RegisterUserUseCase(userRepository);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        User user = User.builder()
                .name("Gabriel")
                .lastName("Revelo")
                .email("gabriel@email.com")
                .baseSalary(1000000.0)
                .birthDate(LocalDate.of(2000, 1, 1))
                .address("Avenida Siempre Viva 742")
                .phone("3000000000")
                .build();

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));
        when(userRepository.save(user)).thenReturn(Mono.just(user));

        StepVerifier.create(useCase.execute(user))
                .expectNext(user)
                .verifyComplete();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository).save(user);
    }

    @Test
    void shouldFailIfEmailAlreadyExists() {
        User user = User.builder()
                .name("Gabriel")
                .lastName("Revelo")
                .email("gabriel@email.com")
                .baseSalary(1000000.0)
                .birthDate(LocalDate.of(2000, 1, 1))
                .address("Avenida Siempre Viva 742")
                .phone("3000000000")
                .build();

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.execute(user))
                .expectErrorSatisfies(error -> {
                    assert error instanceof BusinessException;
                    assert ((BusinessException) error).getCode().equals("EMAIL_ALREADY_EXISTS");
                })
                .verify();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldFailIfSalaryExceedsLimit() {
        User user = User.builder()
                .name("Gabriel")
                .lastName("Revelo")
                .email("gabriel@email.com")
                .baseSalary(16000000.0) // Valor que pasa la validación del constructor pero falla en el caso de uso
                .birthDate(LocalDate.of(2000, 1, 1))
                .address("Avenida Siempre Viva 742")
                .phone("3000000000")
                .build();

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));

        StepVerifier.create(useCase.execute(user))
                .expectErrorSatisfies(error -> {
                    assert error instanceof BusinessException;
                    assert ((BusinessException) error).getCode().equals("SALARY_LIMIT_EXCEEDED");
                })
                .verify();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(userRepository, never()).save(any());
    }
}
