package com.universidad.hotel.controller;

import com.universidad.hotel.dto.AuthRequest;
import com.universidad.hotel.dto.AuthResponse;
import com.universidad.hotel.dto.RegistroRequest;
import com.universidad.hotel.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }

    /** Datos del usuario de la sesion actual (Angular lo usa al recargar la pagina). */
    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {
        return authService.yo(authentication.getName());
    }
}
