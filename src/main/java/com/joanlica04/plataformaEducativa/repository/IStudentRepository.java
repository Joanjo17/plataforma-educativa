package com.joanlica04.plataformaEducativa.repository;

import com.joanlica04.plataformaEducativa.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IStudentRepository extends JpaRepository<Student, Long> {
    Boolean existsByUser_Id(Long id);

    Optional<Student> findByUser_Username(String userName);
}