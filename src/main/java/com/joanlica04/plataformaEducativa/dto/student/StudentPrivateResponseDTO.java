package com.joanlica04.plataformaEducativa.dto.student;

import com.joanlica04.plataformaEducativa.model.Student;

public record StudentPrivateResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String username
) {
    // de entidad a DTO
    public static StudentPrivateResponseDTO from(Student e) {
        if (e == null) return null;
        return new StudentPrivateResponseDTO(e.getId(),
                e.getFirstName(), e.getLastName(), e.getEmail(), e.getUser().getUsername());
    }

}