package com.crediya.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@Schema(description = "Datos del usuario registrado")
public class UserResponseDTO {
    
    @Schema(description = "ID del usuario", example = "1")
    private Long id;
    
    @Schema(description = "Nombre", example = "Gabriel")
    private String name;
    
    @Schema(description = "Apellido", example = "Revelo")
    private String lastName;
    
    @Schema(description = "Fecha nacimiento", example = "2000-01-01")
    private LocalDate birthDate;
    
    @Schema(description = "Dirección", example = "Calle 123")
    private String address;
    
    @Schema(description = "Teléfono", example = "3001234567")
    private String phone;
    
    @Schema(description = "Email", example = "user@email.com")
    private String email;
    
    @Schema(description = "Salario", example = "1000000")
    private Double baseSalary;
}
