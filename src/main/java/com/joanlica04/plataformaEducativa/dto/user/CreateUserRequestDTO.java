package com.joanlica04.plataformaEducativa.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record CreateUserRequestDTO(
        @NotBlank
        String username,
        @NotBlank
        String password,
        @NotEmpty
        Set<Long> roleIds
) {
}