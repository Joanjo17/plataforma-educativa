package com.joanlica04.plataformaEducativa.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequestDTO(
        @NotBlank(message = "El nombre de usuario no puede estar en blanco")
        String username,
        @NotBlank(message = "La contraseña no puede estar en blanco")
        String password) {
}