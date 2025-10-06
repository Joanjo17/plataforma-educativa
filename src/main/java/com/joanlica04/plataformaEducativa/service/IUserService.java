package com.joanlica04.plataformaEducativa.service;


import com.joanlica04.plataformaEducativa.dto.CreateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UpdateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface IUserService {
    Page<UserResponseDTO> findAll(Pageable pageable);
    UserResponseDTO findById(Long id);
    UserResponseDTO create(CreateUserRequestDTO userCreate);
    void deleteById(Long id);
    UserResponseDTO update(Long id, UpdateUserRequestDTO req);

    String encriptPassword(String password);

}