package com.example.planazum.users.dto;

import java.time.LocalDate;

import com.example.planazum.users.Role;

public record UserResponseDTO(
    Long id,
    String email,
    String username,
    String name,
    String surname,
    LocalDate birthdate,
    Role role
){
    
}