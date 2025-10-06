package com.joanlica04.plataformaEducativa.handler;

import com.joanlica04.plataformaEducativa.controller.UserController;
import com.joanlica04.plataformaEducativa.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.Map;

@RestControllerAdvice(assignableTypes = UserController.class)
@Order(1)
public class UserExceptionHandler {

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<Map<String,Object>> usernameAlreadyExists(UsernameAlreadyExistsException ex,
                                                                    HttpServletRequest req){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "error","conflict",
                "message", ex.getMessage(),
                "path", req.getRequestURI(),
                "timestamp", OffsetDateTime.now().toString()
        ));
    }
}