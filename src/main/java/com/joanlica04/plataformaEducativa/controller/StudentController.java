package com.joanlica04.plataformaEducativa.controller;

import com.joanlica04.plataformaEducativa.dto.pages.PageResponse;
import com.joanlica04.plataformaEducativa.dto.student.CreateStudentRequestDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentPrivateResponseDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentResponseDTO;
import com.joanlica04.plataformaEducativa.service.IStudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/students")
public class StudentController {

    private final IStudentService studentService;

    @GetMapping
    public ResponseEntity<PageResponse<StudentResponseDTO>> getAllStudents(@PageableDefault Pageable pageable) {
        PageResponse<StudentResponseDTO> studentList = studentService.findAll(pageable);
        return ResponseEntity.ok(studentList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(@PathVariable Long id) {
        StudentResponseDTO student = studentService.findById(id);
        return ResponseEntity.ok(student);
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasAnyRole('ADMIN','PROFESSOR')")
    public ResponseEntity<StudentResponseDTO> getStudentByUsername(@PathVariable String name) {
        StudentResponseDTO student = studentService.findByUsername(name);
        return ResponseEntity.ok(student);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentPrivateResponseDTO> getMe(Authentication authentication) {
        StudentPrivateResponseDTO student = studentService.findMe(authentication.getName());
        return ResponseEntity.ok(student);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN')")
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Valid @RequestBody CreateStudentRequestDTO studentRequestDTO
            , Authentication usuarioLogueado) {
        StudentResponseDTO student = studentService.save(studentRequestDTO,
                usuarioLogueado.getName());
        URI location = URI.create("/api/students/" + student.id());
        return ResponseEntity.created(location).body(student);
    }

}