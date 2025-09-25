package com.example.auth.controller;

import com.example.auth.dto.AuthResponse;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Test
    void testRegisterEndpoint() {
        AuthService svc = mock(AuthService.class);
        when(svc.register(any())).thenReturn(new AuthResponse(true, "ok"));
        AuthController c = new AuthController(svc);

        RegisterRequest r = new RegisterRequest();
        r.setUsername("x"); r.setPassword("y");
        ResponseEntity<?> resp = c.register(r);
        assertEquals(200, resp.getStatusCodeValue());
    }

    @Test
    void testLoginEndpointFailure() {
        AuthService svc = mock(AuthService.class);
        when(svc.login(any())).thenReturn(new AuthResponse(false, "bad"));
        AuthController c = new AuthController(svc);

        LoginRequest l = new LoginRequest();
        l.setUsername("x"); l.setPassword("y");
        ResponseEntity<?> resp = c.login(l);
        assertEquals(401, resp.getStatusCodeValue());
    }
}
