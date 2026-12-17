package com.example.planazum.users;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.planazum.users.dto.LoginRequestDTO;
import com.example.planazum.users.dto.LoginResponseDTO;
import com.example.planazum.users.dto.UserCreateDTO;
import com.example.planazum.users.dto.UserResponseDTO;
import com.example.planazum.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    @Operation(summary = "Registrar un nuevo usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
        @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
        @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese nombre")
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserCreateDTO dto){

            return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(dto));
    }

    @Operation(summary = "Autenticarse y obtener un token JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login correcto, token generado"),
        @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
        @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login (@Valid @RequestBody LoginRequestDTO dto){
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(dto.username(), dto.password())
        );
        String token = jwtService.generateToken(authentication);
        return ResponseEntity.ok(new LoginResponseDTO(token, "Bearer", jwtService.getExpiresInSeconds()));
        
    }

    @Operation(summary = "Actualizar datos de un usuario registrado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
        @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese id")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id,@Valid @RequestBody UserCreateDTO dto) {
        return ResponseEntity.ok(userService.update(id, dto));
    }

    @Operation(summary = "Listar todos los usuarios registrados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de usuarios")
    })
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAll(){
        return ResponseEntity.ok(userService.findAll());
    }

    @Operation(summary = "Eliminar un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese id")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Desactivar un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario desactivado"),
        @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese id")
    })
    @PostMapping("/{id}/disable")
    public ResponseEntity<Void> disable(@PathVariable Long id){
        userService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reactivar un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario reactivado"),
        @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese id")
    })
    @PostMapping("/{id}/enable")
    public ResponseEntity<Void> enable(@PathVariable Long id){
        userService.enable(id);
        return ResponseEntity.noContent().build();
    }

    
 
   

}
