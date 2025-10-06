package com.joanlica04.plataformaEducativa.controller;


import com.joanlica04.plataformaEducativa.dto.CreateRoleRequestDTO;
import com.joanlica04.plataformaEducativa.dto.RoleResponseDTO;
import com.joanlica04.plataformaEducativa.dto.UpdateRoleRequestDTO;
import com.joanlica04.plataformaEducativa.model.Role;
import com.joanlica04.plataformaEducativa.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;


    @GetMapping
    public ResponseEntity<List<RoleResponseDTO>> getAllRoles() {
        List<RoleResponseDTO> roles = roleService.findAll();
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> getRoleById(@PathVariable Long id) {
        RoleResponseDTO role = roleService.findById(id);
        return ResponseEntity.ok(role);
    }

    @GetMapping("/name/{roleName}")
    public ResponseEntity<RoleResponseDTO> getRoleByName(@PathVariable String roleName) {
        RoleResponseDTO role = roleService.findByName(roleName);
        return ResponseEntity.ok(role);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponseDTO> createRole(@RequestBody CreateRoleRequestDTO role) {
        RoleResponseDTO newRole = roleService.save(role);
        return ResponseEntity.ok(newRole);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponseDTO> updateRole(@PathVariable Long id,
                                                      @RequestBody UpdateRoleRequestDTO role) {
        RoleResponseDTO newRole = roleService.update(id, role);
        return ResponseEntity.ok(newRole);
    }
}