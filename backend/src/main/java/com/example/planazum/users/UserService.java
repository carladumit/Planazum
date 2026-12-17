package com.example.planazum.users;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.example.planazum.users.dto.UserCreateDTO;
import com.example.planazum.users.dto.UserResponseDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private UserResponseDTO mapToDTO(User user){
        return new UserResponseDTO(
            user.getId(),
            user.getEmail(),
            user.getUsername(),
            user.getName(),
            user.getSurname(),
            user.getBirthdate(),
            user.getRole());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id){
        return userRepository.findById(id)
        .map(this::mapToDTO)
        .orElseThrow(() -> new ResponseStatusException
            (HttpStatus.NOT_FOUND, "Usuario con id " + id + " no encontrado"));
    }

    @Transactional
    public UserResponseDTO create(UserCreateDTO dto){
        User user = new User();
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole(Role.USER);
        user.setUsername(dto.username());
        user.setName(dto.name());
        user.setSurname(dto.surname());
        user.setBirthdate(dto.birthdate());
        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    @Transactional
    public UserResponseDTO update(Long id, UserCreateDTO dto){
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el ID" + id + "en la base de datos"));
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole(Role.USER);
        user.setUsername(dto.username());
        user.setName(dto.name());
        user.setSurname(dto.surname());
        user.setBirthdate(dto.birthdate());
        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAll(){
        return userRepository.findAll().stream()
            .map(this::mapToDTO)
            .toList();

    }

    @Transactional
    public void delete(Long id){
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el ID " + id + " en la base de datos"));
        userRepository.delete(user);
    }

    @Transactional
    public void disable(Long id){
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el ID " + id + " en la base de datos"));
        user.setEnabled(false);
    }

        @Transactional
    public void enable(Long id){
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se ha encontrado el ID " + id + " en la base de datos"));
        user.setEnabled(true);
    }




}
