package com.crediya.auth.model.user;
import com.crediya.auth.model.common.exception.ValidationException;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
//import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.regex.Pattern;

@Getter
@Setter
public class User {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );

    private Long id;
    private String name;
    private String lastName;
    private LocalDate birthDate;
    private String address;
    private String phone;
    private String email;
    private Double baseSalary;

    @Builder(toBuilder = true)
    public User(Long id, String name, String lastName, LocalDate birthDate, String address, String phone, String email, Double baseSalary) {
        validateRequired(name, "name");
        validateRequired(lastName, "lastName");
        validateRequired(email, "email");
        validateEmailFormat(email);
        validateBaseSalary(baseSalary);

        this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.baseSalary = baseSalary;
    }

    private void validateRequired(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("El campo " + field + " es obligatorio", field);
        }
    }

    private void validateEmailFormat(String email) {
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("El formato del email no es válido", "email");
        }
    }

    private void validateBaseSalary(Double salary) {
        if (salary == null) {
            throw new ValidationException("El campo baseSalary es obligatorio", "baseSalary");
        }
        if (salary < 0) {
            throw new ValidationException("El campo baseSalary no puede ser negativo", "baseSalary");
        }
    }
}
