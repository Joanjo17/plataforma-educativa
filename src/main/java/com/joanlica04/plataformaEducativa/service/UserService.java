package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.pages.PageResponse;
import com.joanlica04.plataformaEducativa.dto.user.CreateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.user.UpdateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.user.UserResponseDTO;
import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.exception.UsernameAlreadyExistsException;
import com.joanlica04.plataformaEducativa.model.UserSec;
import com.joanlica04.plataformaEducativa.repository.IRoleRepository;
import com.joanlica04.plataformaEducativa.repository.IUserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(IUserRepository userRepository
            , IRoleRepository roleRepository
            , PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> findAll(Pageable pageable) {
        return PageResponse.from(userRepository.findAll(pageable)
                .map(UserResponseDTO::from));
    }

    @Override
    @Transactional(readOnly = true)
    public UserSec getEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {

        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserResponseDTO.from(user);
    }

    @Override
    @Transactional
    public UserResponseDTO create(CreateUserRequestDTO userCreate) {
        if (userRepository.findByUsername(userCreate.username()).isPresent())
            throw new UsernameAlreadyExistsException("Username already exists");
        var roles = new HashSet<>(roleRepository.findAllById(userCreate.roleIds()));
        if (roles.size() != userCreate.roleIds().size()) throw new ResourceNotFoundException("Some roles not found");

        var u = new UserSec();
        u.setUsername(userCreate.username());
        u.setPassword(passwordEncoder.encode(userCreate.password()));
        u.setRolesList(roles);

        var userSaved = userRepository.save(u);

        return UserResponseDTO.from(userSaved);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserResponseDTO update(Long id, UpdateUserRequestDTO req) {
        var u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found. Id: " + id));

        if (req.username() != null) u.setUsername(req.username());
        if (req.password() != null && !req.password().isBlank()) u.setPassword(passwordEncoder.encode(req.password()));
        if (req.roleIds() != null) {
            var roles = new HashSet<>(roleRepository.findAllById(req.roleIds()));
            if (roles.size() != req.roleIds().size()) throw new ResourceNotFoundException("Some roles not found");
            u.setRolesList(roles);
        }
        var userSaved = userRepository.save(u);

        return UserResponseDTO.from(userSaved);
    }
}