package com.universidad.hotel.dto;

import lombok.Builder;
import lombok.Getter;
import java.util.Set;

/**
 * Respuesta de login/registro/me. "rol" (rol principal) se mantiene para que la web HTML actual
 * siga funcionando; Angular usara "roles" y "permisos" para mostrar u ocultar opciones.
 */
@Getter
@Builder
public class AuthResponse {
    private String token;
    private String email;
    private String nombres;
    private String rol;
    private Set<String> roles;
    private Set<String> permisos;
}
