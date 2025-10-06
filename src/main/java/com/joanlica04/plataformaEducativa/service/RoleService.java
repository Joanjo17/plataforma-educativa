package com.joanlica04.plataformaEducativa.service;


import com.joanlica04.plataformaEducativa.dto.CreateRoleRequestDTO;
import com.joanlica04.plataformaEducativa.dto.RoleResponseDTO;
import com.joanlica04.plataformaEducativa.dto.UpdateRoleRequestDTO;
import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.model.Role;
import com.joanlica04.plataformaEducativa.repository.IRoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleService implements IRoleService {

    private final IRoleRepository roleRepository;

    public RoleService(IRoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public List<RoleResponseDTO> findAll() {

        return roleRepository.findAll().stream()
                .map(role -> new RoleResponseDTO(role.getId(), role.getRoleName()))
                .collect(Collectors.toList());
    }

    @Override
    public RoleResponseDTO findById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: "+ id));
        return new RoleResponseDTO(role.getId(), role.getRoleName());
    }

    @Override
    public RoleResponseDTO findByName(String name) {
        Role role = roleRepository.findByRoleName(name.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with name: "+ name));
        return new RoleResponseDTO(role.getId(), role.getRoleName());
    }

    @Override
    public RoleResponseDTO save(CreateRoleRequestDTO role) {
        Role newRole = new Role();
        newRole.setRoleName(role.roleName().trim().toUpperCase());
        Role roleSaved = roleRepository.save(newRole);
        return new RoleResponseDTO(roleSaved.getId(), roleSaved.getRoleName());
    }

    @Override
    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    public RoleResponseDTO update(Long id, UpdateRoleRequestDTO roleUpdate) {
        Role role = roleRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Role not found with id: "+ id));
        if(roleUpdate.roleName() != null) role.setRoleName(roleUpdate.roleName().trim().toUpperCase());
        Role roleSaved = roleRepository.save(role);
        return new RoleResponseDTO(roleSaved.getId(), roleSaved.getRoleName());
    }
}