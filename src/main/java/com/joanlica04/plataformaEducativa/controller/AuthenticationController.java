package com.joanlica04.plataformaEducativa.controller;

import com.joanlica04.plataformaEducativa.dto.auth.AuthLoginRequestDTO;
import com.joanlica04.plataformaEducativa.dto.auth.AuthResponseDTO;
import com.joanlica04.plataformaEducativa.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthLoginRequestDTO req) {
        AuthResponseDTO responseDTO = authService.login(req);
        return ResponseEntity.ok(responseDTO);
    }
}