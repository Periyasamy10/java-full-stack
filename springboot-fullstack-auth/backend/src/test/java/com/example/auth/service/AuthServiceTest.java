package com.example.auth.service;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Test
    void testRegisterAndLogin() {
        UserRepository repo = mock(UserRepository.class);
        when(repo.existsByUsername("bob")).thenReturn(false);

        AuthService svc = new AuthService(repo);
        RegisterRequest r = new RegisterRequest();
        r.setUsername("bob"); r.setPassword("secret");
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);

        var res = svc.register(r);
        assertTrue(res.isSuccess());

        // now simulate repository find
        User stored = new User("bob", new BCryptPasswordEncoder().encode("secret"));
        when(repo.findByUsername("bob")).thenReturn(Optional.of(stored));

        LoginRequest l = new LoginRequest();
        l.setUsername("bob"); l.setPassword("secret");
        var lr = svc.login(l);
        assertTrue(lr.isSuccess());
    }

    @Test
    void testLoginFailsWithWrongPassword() {
        UserRepository repo = mock(UserRepository.class);
        User stored = new User("alice", new BCryptPasswordEncoder().encode("pw"));
        when(repo.findByUsername("alice")).thenReturn(Optional.of(stored));

        AuthService svc = new AuthService(repo);
        var req = new LoginRequest();
        req.setUsername("alice"); req.setPassword("wrong");
        var res = svc.login(req);
        assertFalse(res.isSuccess());
    }
}
