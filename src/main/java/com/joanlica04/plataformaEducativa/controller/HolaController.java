package com.joanlica04.plataformaEducativa.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hola")
public class HolaController {

    @GetMapping
    public String hola() {
        return "Hola";
    }

    @GetMapping("/sec")
    @PreAuthorize("isAuthenticated() && hasAnyRole('PROFESSOR')")
    public String holaSec() {
        return "Hola Seguro";
    }
}