package com.joanlica04.plataformaEducativa.repository;

import com.joanlica04.plataformaEducativa.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProfessorRepository extends JpaRepository<Professor, Long> {

}