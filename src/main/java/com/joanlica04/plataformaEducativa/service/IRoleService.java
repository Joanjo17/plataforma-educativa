package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.role.CreateRoleRequestDTO;
import com.joanlica04.plataformaEducativa.dto.role.RoleResponseDTO;
import com.joanlica04.plataformaEducativa.dto.role.UpdateRoleRequestDTO;

import java.util.List;

public interface IRoleService {
    List<RoleResponseDTO> findAll();

    RoleResponseDTO findById(Long id);

    RoleResponseDTO findByName(String name);

    RoleResponseDTO save(CreateRoleRequestDTO newRole);

    void deleteById(Long id);

    RoleResponseDTO update(Long id, UpdateRoleRequestDTO roleUpdate);
}