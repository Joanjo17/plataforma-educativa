package com.joanlica04.plataformaEducativa.handler;

import com.joanlica04.plataformaEducativa.controller.AuthenticationController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = AuthenticationController.class)
@Order(1)
public class AuthenticationExceptionHandler{
    @ExceptionHandler({ BadCredentialsException.class, UsernameNotFoundException.class })
    public ResponseEntity<Map<String, Object>> handleAuthFailures(RuntimeException ex,
                                                                  HttpServletRequest req) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("error", "unauthorized");
        body.put("message", "Invalid username or password"); // genérico
        body.put("path", req.getRequestURI());
        body.put("timestamp", OffsetDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Map<String,Object>> handleDisableUser(DisabledException ex,
                                                                HttpServletRequest req) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("error", "disabled");
        body.put("message", ex.getMessage());
        body.put("path", req.getRequestURI());
        body.put("timestamp", OffsetDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }
}