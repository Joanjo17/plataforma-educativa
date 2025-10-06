package com.joanlica04.plataformaEducativa.dto;

import java.util.Set;

public record UpdateUserRequestDTO(
        String username,
        String password,
        Set<Long> roleIds
) {
}