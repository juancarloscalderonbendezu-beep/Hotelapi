package com.universidad.hotel.service.impl;

import com.universidad.hotel.dto.AuthRequest;
import com.universidad.hotel.dto.AuthResponse;
import com.universidad.hotel.dto.RegistroRequest;
import com.universidad.hotel.entity.Cliente;
import com.universidad.hotel.entity.Rol;
import com.universidad.hotel.entity.Usuario;
import com.universidad.hotel.exception.ApiException;
import com.universidad.hotel.repository.ClienteRepository;
import com.universidad.hotel.repository.RolRepository;
import com.universidad.hotel.repository.UsuarioRepository;
import com.universidad.hotel.security.JwtService;
import com.universidad.hotel.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    /** Orden para elegir el "rol principal" cuando un usuario tiene varios. */
    private static final List<String> PRIORIDAD_ROLES = List.of("ADMIN", "RECEPCIONISTA", "CLIENTE");

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        } catch (DisabledException e) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta está desactivada");
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos"));
        usuario.setUltimoAcceso(LocalDateTime.now());
        return respuesta(usuario, jwtService.generateToken(usuario));
    }

    @Override
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Rol CLIENTE no configurado"));

        Usuario u = new Usuario();
        u.setNombres(request.getNombres().trim());
        u.setApellidos(request.getApellidos());
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.setRoles(new HashSet<>(Set.of(rolCliente)));
        u = usuarioRepository.save(u);

        Cliente c = new Cliente();
        c.setUsuario(u);
        c.setNombres(u.getNombres());
        c.setEmail(email);
        c.setDocumento(request.getDocumento());
        c.setTelefono(request.getTelefono());
        clienteRepository.save(c);

        return respuesta(u, jwtService.generateToken(u));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse yo(String email) {
        Usuario u = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        return respuesta(u, null);
    }

    private AuthResponse respuesta(Usuario u, String token) {
        Set<String> roles = u.getRoles().stream()
                .filter(Rol::isEstado).map(Rol::getNombre).collect(Collectors.toSet());
        Set<String> permisos = u.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> !a.startsWith("ROLE_"))
                .collect(Collectors.toSet());
        String rolPrincipal = PRIORIDAD_ROLES.stream().filter(roles::contains).findFirst()
                .orElse(roles.stream().findFirst().orElse(null));
        return AuthResponse.builder()
                .token(token)
                .email(u.getEmail())
                .nombres(u.getNombres())
                .rol(rolPrincipal)
                .roles(roles)
                .permisos(permisos)
                .build();
    }
}
