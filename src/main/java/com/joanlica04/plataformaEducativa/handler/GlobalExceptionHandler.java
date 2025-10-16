package com.joanlica04.plataformaEducativa.handler;

import com.joanlica04.plataformaEducativa.exception.ProfileNotExistsException;
import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.exception.StudentProfileAlreadyExistsException;
import com.joanlica04.plataformaEducativa.exception.UsernameAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private ResponseEntity<Object> body(HttpStatus status,
                                        String error,
                                        String message,
                                        String path,
                                        Map<String, Object> details) {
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

    // 401: credenciales malas o usuario inexistente al hacer /auth/login
    @ExceptionHandler({BadCredentialsException.class,
            UsernameNotFoundException.class})
    public ResponseEntity<Object> handleAuthFailures(RuntimeException ex, HttpServletRequest req) {
        return body(HttpStatus.UNAUTHORIZED, "unauthorized",
                "Invalid username or password", req.getRequestURI(), Map.of());
    }

    // 401: usuario deshabilitado
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Object> handleDisabled(DisabledException ex,
                                                 HttpServletRequest req) {
        return body(HttpStatus.UNAUTHORIZED, "disabled", ex.getMessage(), req.getRequestURI(), Map.of());
    }

    // 423: cuenta bloqueada
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<Object> handleLocked(LockedException ex,
                                               HttpServletRequest req) {
        return body(HttpStatus.LOCKED, "locked", "Account locked", req.getRequestURI(), Map.of());
    }

    // 401: credenciales expiradas
    @ExceptionHandler(CredentialsExpiredException.class)
    public ResponseEntity<Object> handleCredsExpired(CredentialsExpiredException ex,
                                                     HttpServletRequest req) {
        return body(HttpStatus.UNAUTHORIZED, "credentials_expired", "Credentials expired", req.getRequestURI(), Map.of());
    }

    // 403:
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<Object> handleAuthzDenied(
            org.springframework.security.authorization.AuthorizationDeniedException ex,
            jakarta.servlet.http.HttpServletRequest req) {
        return body(HttpStatus.FORBIDDEN, "forbidden", "Access denied", req.getRequestURI(), Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex,
                                                     HttpServletRequest req) {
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

    // 409: error al crear estudiante. valores pasados al modelo o estudiante con usuario ya relacionado
    @ExceptionHandler(StudentProfileAlreadyExistsException.class)
    public ResponseEntity<Object> handleUserExists(StudentProfileAlreadyExistsException ex, HttpServletRequest req) {
        return body(HttpStatus.CONFLICT, "conflict", ex.getMessage(), req.getRequestURI(), Map.of());
    }

    // 404: Acción que requiere de un perfil de usuario, no solo auth, no tiene profile, no existe.
    @ExceptionHandler(ProfileNotExistsException.class)
    public ResponseEntity<Object> handleProfileExists(ProfileNotExistsException ex, HttpServletRequest req) {
        return body(HttpStatus.NOT_FOUND, "not_found", ex.getMessage(), req.getRequestURI(), Map.of());
    }

    // 500: catch-all
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleAll(RuntimeException ex, HttpServletRequest req) {
        log.error("Unhandled error at {}:", req.getRequestURI(), ex);
        return body(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Unexpected error", req.getRequestURI(), Map.of());
    }
}