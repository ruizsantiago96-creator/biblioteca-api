package com.biblioteca.bibliotecaapi.controller;

import com.biblioteca.bibliotecaapi.dto.AuthRequest;
import com.biblioteca.bibliotecaapi.dto.AuthResponse;
import com.biblioteca.bibliotecaapi.model.Usuario;
import com.biblioteca.bibliotecaapi.repository.UsuarioRepository;
import com.biblioteca.bibliotecaapi.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión para obtener el token JWT")
public class AuthController {

    private static final int MAX_PASSWORD_BYTES = 72;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar usuario", description = "Crea un usuario con contraseña protegida por BCrypt")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "409", description = "El nombre de usuario ya existe")
    })
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest request) {
        if (excedeLimitePassword(request.getPassword())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", 400, "error", "Bad Request",
                            "message", "La contraseña no puede superar los 72 bytes en UTF-8"));
        }

        String username = request.getUsername();
        if (usuarioRepository.existsByUsername(username)) {
            return usuarioDuplicado();
        }

        Usuario nuevo = new Usuario();
        nuevo.setUsername(username);
        nuevo.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevo.setRole("USER");

        try {
            usuarioRepository.save(nuevo);
        } catch (DataIntegrityViolationException e) {
            if (usuarioRepository.existsByUsername(username)) {
                return usuarioDuplicado();
            }
            throw e;
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Usuario registrado correctamente"));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida credenciales y devuelve un token JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso, devuelve el token JWT"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        Optional<Usuario> usuario = usuarioRepository.findByUsername(request.getUsername());
        if (usuario.isEmpty() || excedeLimitePassword(request.getPassword())
                || !passwordEncoder.matches(request.getPassword(), usuario.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Unauthorized",
                            "message", "Usuario o contraseña incorrectos"));
        }

        return ResponseEntity.ok(new AuthResponse(jwtService.generarToken(usuario.get().getUsername())));
    }

    private boolean excedeLimitePassword(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }

    private ResponseEntity<Map<String, Object>> usuarioDuplicado() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", 409, "error", "Conflict", "message", "El usuario ya existe"));
    }
}
