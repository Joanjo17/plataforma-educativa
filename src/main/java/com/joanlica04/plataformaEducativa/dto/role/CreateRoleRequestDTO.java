package com.joanlica04.plataformaEducativa.dto.role;

import jakarta.validation.constraints.NotBlank;

public record CreateRoleRequestDTO(
        @NotBlank
        String roleName
) {
}