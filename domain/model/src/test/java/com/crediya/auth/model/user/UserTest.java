package com.crediya.auth.model.user;

import com.crediya.auth.model.common.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void shouldCreateUserWithValidData() {
        User user = User.builder()
                .id(1L)
                .name("Gabriel")
                .lastName("Revelo")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address("Avenida Siempre Viva 742")
                .phone("3000000000")
                .email("gabriel.revelo@email.com")
                .baseSalary(2000000.0)
                .build();
        assertEquals("Gabriel", user.getName());
        assertEquals("Revelo", user.getLastName());
        assertEquals("gabriel.revelo@email.com", user.getEmail());
        assertEquals(2000000.0, user.getBaseSalary());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                User.builder()
                        .name(null)
                        .lastName("Revelo")
                        .email("gabriel@email.com")
                        .baseSalary(2000000.0)
                        .build()
        );
        assertTrue(ex.getMessage().contains("name"));
    }

    @Test
    void shouldThrowExceptionWhenLastNameIsEmpty() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                User.builder()
                        .name("Gabriel")
                        .lastName("")
                        .email("gabriel@email.com")
                        .baseSalary(2000000.0)
                        .build()
        );
        assertTrue(ex.getMessage().contains("lastName"));
    }

    @Test
    void shouldThrowExceptionWhenEmailIsInvalid() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                User.builder()
                        .name("Gabriel")
                        .lastName("Revelo")
                        .email("gabrielrevelo.com")
                        .baseSalary(2000000.0)
                        .build()
        );
        assertTrue(ex.getMessage().contains("email"));
    }

    @Test
    void shouldThrowExceptionWhenBaseSalaryIsNegative() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                User.builder()
                        .name("Gabriel")
                        .lastName("Revelo")
                        .email("gabriel@email.com")
                        .baseSalary(-2000000.0)
                        .build()
        );
        assertTrue(ex.getMessage().contains("baseSalary"));
    }

    @Test
    void shouldThrowExceptionWhenBaseSalaryIsNull() {
        ValidationException ex = assertThrows(ValidationException.class, () ->
                User.builder()
                        .name("Gabriel")
                        .lastName("Revelo")
                        .email("gabriel@email.com")
                        .baseSalary(null)
                        .build()
        );
        assertTrue(ex.getMessage().contains("baseSalary"));
    }
}
