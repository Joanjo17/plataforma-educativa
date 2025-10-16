package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.auth.AuthLoginRequestDTO;
import com.joanlica04.plataformaEducativa.dto.auth.AuthResponseDTO;
import com.joanlica04.plataformaEducativa.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtils jwtUtils;

    public AuthResponseDTO login(AuthLoginRequestDTO req) {

        Authentication authentication = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password())
        ); // aquí se validan password + flags

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = jwtUtils.createToken(authentication);
        return new AuthResponseDTO(req.username(), "login ok", accessToken, true);
    }
}