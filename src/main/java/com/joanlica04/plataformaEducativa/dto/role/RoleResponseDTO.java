package com.joanlica04.plataformaEducativa.dto.role;

import com.joanlica04.plataformaEducativa.model.Role;

public record RoleResponseDTO(
        Long id,
        String roleName
) {
    public static RoleResponseDTO from(Role role) {
        return new RoleResponseDTO(role.getId(), role.getRoleName());
    }
}