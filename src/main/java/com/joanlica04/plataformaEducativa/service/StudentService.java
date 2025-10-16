package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.pages.PageResponse;
import com.joanlica04.plataformaEducativa.dto.student.CreateStudentRequestDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentPrivateResponseDTO;
import com.joanlica04.plataformaEducativa.dto.student.StudentResponseDTO;
import com.joanlica04.plataformaEducativa.exception.ProfileNotExistsException;
import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.exception.StudentProfileAlreadyExistsException;
import com.joanlica04.plataformaEducativa.model.Student;
import com.joanlica04.plataformaEducativa.model.UserSec;
import com.joanlica04.plataformaEducativa.repository.IStudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudentService implements IStudentService {

    private final IStudentRepository studentRepository;
    private final IUserService userService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponseDTO> findAll(Pageable pageable) {
        return PageResponse.from(studentRepository.findAll(pageable)
                .map(StudentResponseDTO::from));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        return StudentResponseDTO.from(student);
    }

    @Transactional(readOnly = true)
    protected Optional<Student> findStudentByUsername(String username) {
        return studentRepository.findByUser_Username(username);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO findByUsername(String username) {
        Student student = this.findStudentByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with username: " + username));
        return StudentResponseDTO.from(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentPrivateResponseDTO findMe(String username) {
        Student student = this.findStudentByUsername(username)
                .orElseThrow(() -> new ProfileNotExistsException("Student not found with username: " + username));

        return StudentPrivateResponseDTO.from(student);
    }

    @Override
    @Transactional
    public StudentResponseDTO save(CreateStudentRequestDTO studentCreate, String username) {
        UserSec userSec = userService.getEntityByUsername(username);

        if (studentRepository.existsByUser_Id(userSec.getId())) {
            throw new StudentProfileAlreadyExistsException("Student profile already exists");
        }

        Student student = new Student();
        student.setFirstName(studentCreate.firstName());
        student.setLastName(studentCreate.lastName());
        // convertir el email a minusculas antes de guardar.
        student.setEmail(studentCreate.email().toLowerCase().trim());
        student.setUser(userSec);

        try {
            Student studentSaved = studentRepository.save(student);

            return StudentResponseDTO.from(studentSaved);
        } catch (DataIntegrityViolationException e) {
            throw new StudentProfileAlreadyExistsException("Error while creating student");
        }
    }
}