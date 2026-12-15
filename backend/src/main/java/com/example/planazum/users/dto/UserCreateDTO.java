package com.example.planazum.users.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserCreateDTO(

    @NotBlank(message = "El email no puede estar vacío")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 254, message = "El email es demasiado largo")
    String email,

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
         message = "La contraseña debe contener al menos una letra y un número")
    String password,     

    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    @Size(min = 3, max = 20, message = "El nombre de usuario debe tener entre 3 y 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._]+$",
             message = "El nombre de usuario solo puede tener letras, números, punto y guion bajo")
    String username,

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 50,
        message = "El nombre no puede superar los 50 caracteres"
    )
    String name,

    @NotBlank(message = "El apellido no puede estar vacío")
    @Size(max = 80,
        message = "El apellido no puede superar los 80 caracteres"
    )
    String surname,

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento tiene que ser anterior a hoy")
    LocalDate birthdate
) {}