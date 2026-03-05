package com.neodev.payments_orders.service;

import com.neodev.payments_orders.dto.AuthResponse;
import com.neodev.payments_orders.dto.LoginRequest;
import com.neodev.payments_orders.dto.RegisterRequest;
import com.neodev.payments_orders.entity.AppUser;
import com.neodev.payments_orders.entity.UserRole;
import com.neodev.payments_orders.repository.AppUserRepository;
import com.neodev.payments_orders.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;

/**
 * Hola Mundo: Servicio de autenticación y registro de usuarios.
 *
 * Responsabilidad: Manejar login, registro y generación de tokens JWT.
 * Relación: Usa JwtService para tokens, AppUserRepository para persistencia.
 * Por qué existe: Centraliza la lógica de autenticación del sistema.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(AppUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     */
    public AuthResponse register(RegisterRequest request) {
        log.info("Registrando nuevo usuario: {}", request.email());

        // Validar que el email no exista
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        // Validar rol
        UserRole role;
        try {
            role = UserRole.valueOf(request.role().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Rol inválido. Use ADMIN u OPERATOR");
        }

        // Crear usuario
        AppUser user = AppUser.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(role)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();

        AppUser savedUser = userRepository.save(user);
        log.info("Usuario registrado con ID: {}", savedUser.getId());

        // Generar token
        UserDetails userDetails = createUserDetails(savedUser);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getRole().name()
        );
    }

    /**
     * Autentica un usuario y retorna un token JWT.
     */
    public AuthResponse login(LoginRequest request) {
        log.info("Intento de login: {}", request.email());

        // Autenticar credenciales
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // Buscar usuario
        AppUser user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // Generar token
        UserDetails userDetails = createUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        log.info("Login exitoso para: {}", request.email());

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );
    }

    /**
     * Crea UserDetails a partir de AppUser.
     */
    private UserDetails createUserDetails(AppUser user) {
        return new User(
                user.getEmail(),
                user.getPassword(),
                Collections.emptyList()
        );
    }
}

