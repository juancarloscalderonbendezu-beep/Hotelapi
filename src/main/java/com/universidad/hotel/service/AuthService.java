package com.universidad.hotel.service;

import com.universidad.hotel.dto.AuthRequest;
import com.universidad.hotel.dto.AuthResponse;
import com.universidad.hotel.dto.RegistroRequest;

public interface AuthService {

    AuthResponse login(AuthRequest request);

    AuthResponse registrar(RegistroRequest request);

    AuthResponse yo(String email);
}
