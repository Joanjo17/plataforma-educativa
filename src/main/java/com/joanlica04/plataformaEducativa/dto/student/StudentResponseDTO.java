package com.joanlica04.plataformaEducativa.dto.student;

import com.joanlica04.plataformaEducativa.model.Student;

public record StudentResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email
) {
    // de entidad a DTO
    public static StudentResponseDTO from(Student e) {
        if (e == null) return null;
        return new StudentResponseDTO(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail());
    }

}