package com.joanlica04.plataformaEducativa.service;


import com.joanlica04.plataformaEducativa.dto.pages.PageResponse;
import com.joanlica04.plataformaEducativa.dto.user.CreateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.user.UpdateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.user.UserResponseDTO;
import com.joanlica04.plataformaEducativa.model.UserSec;
import org.springframework.data.domain.Pageable;


public interface IUserService {
    PageResponse<UserResponseDTO> findAll(Pageable pageable);

    /**
     * Función para obtener un usuario por su username, no exponer a los controllers.
     */
    UserSec getEntityByUsername(String username);

    UserResponseDTO findById(Long id);

    UserResponseDTO create(CreateUserRequestDTO userCreate);

    void deleteById(Long id);

    UserResponseDTO update(Long id, UpdateUserRequestDTO req);

}