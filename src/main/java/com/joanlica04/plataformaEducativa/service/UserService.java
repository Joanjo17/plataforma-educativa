package com.joanlica04.plataformaEducativa.service;

import com.joanlica04.plataformaEducativa.dto.CreateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UpdateUserRequestDTO;
import com.joanlica04.plataformaEducativa.dto.UserResponseDTO;
import com.joanlica04.plataformaEducativa.exception.ResourceNotFoundException;
import com.joanlica04.plataformaEducativa.exception.UsernameAlreadyExistsException;
import com.joanlica04.plataformaEducativa.model.Role;
import com.joanlica04.plataformaEducativa.model.UserSec;
import com.joanlica04.plataformaEducativa.repository.IRoleRepository;
import com.joanlica04.plataformaEducativa.repository.IUserRepository;
import com.joanlica04.plataformaEducativa.dto.UpdateUserRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.stream.Collectors;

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
    public Page<UserResponseDTO> findAll(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user -> new UserResponseDTO(user.getId(),user.getUsername(),
                        user.getRolesList().stream()
                                .map(Role::getRoleName)
                                .collect(Collectors.toSet())));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {

        var user = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
        return new UserResponseDTO(user.getId(),user.getUsername(),
                                user.getRolesList().stream()
                                        .map(Role::getRoleName)
                                        .collect(Collectors.toSet()));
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
        return new UserResponseDTO(userSaved.getId(),
                            userSaved.getUsername(),
                        userSaved.getRolesList()
                                .stream()
                                .map(Role::getRoleName)
                                .collect(Collectors.toSet()));
    }

    @Override
    @Transactional
    public void deleteById(Long id) { userRepository.deleteById(id); }

    @Override
    @Transactional
    public UserResponseDTO update(Long id, UpdateUserRequestDTO req){
        var u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found. Id: "+id));

        if (req.username()!=null) u.setUsername(req.username());
        if (req.password()!=null && !req.password().isBlank()) u.setPassword(passwordEncoder.encode(req.password()));
        if (req.roleIds()!=null){
            var roles = new HashSet<>(roleRepository.findAllById(req.roleIds()));
            if (roles.size()!=req.roleIds().size()) throw new ResourceNotFoundException("Some roles not found");
            u.setRolesList(roles);
        }
        var userSaved = userRepository.save(u);
        return new UserResponseDTO(userSaved.getId(),
                userSaved.getUsername(),
                userSaved.getRolesList()
                        .stream()
                        .map(Role::getRoleName)
                        .collect(Collectors.toSet()));
    }

    @Override
    public String encriptPassword(String password) {
        return passwordEncoder.encode(password);
    }

}