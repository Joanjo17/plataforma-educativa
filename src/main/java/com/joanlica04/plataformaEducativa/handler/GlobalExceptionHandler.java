package com.joanlica04.plataformaEducativa.handler;

import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Order(2)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Object> body(HttpStatus status,
                                        String error,
                                        String message,
                                        String path,
                                        Map<String,Object> details) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("error", error);
        m.put("message", message);
        m.put("path", path);
        m.put("timestamp", OffsetDateTime.now().toString());
        if (details != null && !details.isEmpty()) m.put("details", details);
        if (status.is5xxServerError()) log.error("{} - {}", error, message);
        else log.warn("{} - {}", error, message);
        return ResponseEntity.status(status).body(m);
    }
    // 403:
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<Object> handleAuthzDenied(
            org.springframework.security.authorization.AuthorizationDeniedException ex,
            jakarta.servlet.http.HttpServletRequest req) {
        return body(HttpStatus.FORBIDDEN, "forbidden", "Access denied", req.getRequestURI(), Map.of());
    }

    // 400: JSON mal formado (@RequestBody)
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        String msg = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : "Malformed JSON";
        String path = (request instanceof ServletWebRequest sw) ? sw.getRequest().getRequestURI() : "";
        log.debug("Malformed JSON at {}: {}", path, msg);
        return body(HttpStatus.BAD_REQUEST, "bad_request", "Malformed JSON request", path, Map.of());
    }

    // 400: Bean Validation en @RequestBody
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe -> fields.put(fe.getField(), fe.getDefaultMessage()));
        String path = (request instanceof ServletWebRequest sw) ? sw.getRequest().getRequestURI() : "";
        log.debug("Validation failed at {}: {}", path, fields);
        return body(HttpStatus.BAD_REQUEST, "bad_request", "Validation failed", path, Map.of("fields", fields));
    }

    // 404 de dominio
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        return body(HttpStatus.NOT_FOUND, "not_found", ex.getMessage(), req.getRequestURI(), Map.of());
    }

    // 409: username duplicado
    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<Object> handleUsernameExists(UsernameAlreadyExistsException ex, HttpServletRequest req) {
        return body(HttpStatus.CONFLICT, "conflict", ex.getMessage(), req.getRequestURI(), Map.of());
    }

    // 409: integridad de datos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {
        String hint = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        log.debug("DataIntegrityViolation at {}: {}", req.getRequestURI(), hint);
        return body(HttpStatus.CONFLICT, "conflict", "Data integrity violation", req.getRequestURI(), Map.of());
    }

    // 500: catch-all
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleAll(RuntimeException ex, HttpServletRequest req) {
        log.error("Unhandled error at {}:", req.getRequestURI(), ex);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Unexpected error", req.getRequestURI(), Map.of());
    }
}