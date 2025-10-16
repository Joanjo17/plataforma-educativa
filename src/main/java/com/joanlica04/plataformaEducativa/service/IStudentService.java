package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.pages.PageResponse;
import com.joanlica04.plataformaEducativa.dto.student.CreateStudentRequestDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentPrivateResponseDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentResponseDTO;
import org.springframework.data.domain.Pageable;

public interface IStudentService {

    PageResponse<StudentResponseDTO> findAll(Pageable pageable);

    StudentResponseDTO findById(Long id);

    StudentResponseDTO findByUsername(String username);

    StudentPrivateResponseDTO findMe(String email);

    StudentResponseDTO save(CreateStudentRequestDTO student, String username);
}