package com.joanlica04.plataformaEducativa.model;

import jakarta.persistence.*;

import java.util.Set;

@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nameCourse;
    private String description;

    @ManyToMany(mappedBy = "courseList")
    private Set<Professor> professorList;


}