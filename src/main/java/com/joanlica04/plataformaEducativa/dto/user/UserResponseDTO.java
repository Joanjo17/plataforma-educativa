package com.joanlica04.plataformaEducativa.dto.user;

import com.joanlica04.plataformaEducativa.model.Role;
import com.joanlica04.plataformaEducativa.model.UserSec;

import java.util.Set;
import java.util.stream.Collectors;

public record UserResponseDTO(
        Long id,
        String username,
        Set<String> roles
) {
    public static UserResponseDTO from(UserSec userSec) {
        return new UserResponseDTO(userSec.getId(), userSec.getUsername(),
                userSec.getRolesList().stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.toSet()));
    }
}