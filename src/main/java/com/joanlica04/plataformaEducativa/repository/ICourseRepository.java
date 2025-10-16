package com.joanlica04.plataformaEducativa.repository;

import com.joanlica04.plataformaEducativa.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ICourseRepository extends JpaRepository<Course, Long> {

}