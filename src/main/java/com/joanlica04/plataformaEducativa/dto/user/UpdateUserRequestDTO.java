package com.joanlica04.plataformaEducativa.dto.user;

import java.util.Set;

public record UpdateUserRequestDTO(
        String username,
        String password,
        Set<Long> roleIds
) {
}