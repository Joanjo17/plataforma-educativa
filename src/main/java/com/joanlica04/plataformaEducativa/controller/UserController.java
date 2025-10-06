package com.joanlica04.plataformaEducativa.controller;

import com.joanlica04.plataformaEducativa.dto.CreateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UpdateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UserResponseDTO;
import com.joanlica04.plataformaEducativa.service.IUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final IUserService userService;

    public UserController(IUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(@PageableDefault(size=20) Pageable pageable) {
        Page<UserResponseDTO> users = userService.findAll(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        UserResponseDTO user = userService.findById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createUser( @Valid @RequestBody CreateUserRequestDTO userCreate) {
        UserResponseDTO newUser = userService.create(userCreate);
        return ResponseEntity.created(URI.create("/api/users/" + newUser.id())).body(newUser);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> patchUser(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateUserRequestDTO userUpdate) {
        UserResponseDTO newUser = userService.update(id,userUpdate);
        return ResponseEntity.ok(newUser);
    }

}