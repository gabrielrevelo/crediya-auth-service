package com.crediya.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos para registrar usuario")
public class RegisterUserRequestDTO {
    
    @Schema(description = "Nombre", example = "Gabriel", required = true)
    private String name;
    
    @Schema(description = "Apellido", example = "Revelo", required = true)
    private String lastName;
    
    @Schema(description = "Fecha nacimiento", example = "2000-01-01")
    private LocalDate birthDate;
    
    @Schema(description = "Dirección", example = "Calle 123")
    private String address;
    
    @Schema(description = "Teléfono", example = "3001234567")
    private String phone;
    
    @Schema(description = "Email", example = "user@email.com", required = true)
    private String email;
    
    @Schema(description = "Salario base", example = "1000000", required = true)
    private Double baseSalary;
}
