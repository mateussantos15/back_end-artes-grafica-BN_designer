package com.bndesigner.service.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bndesigner.dto.request.login.LoginRequest;
import com.bndesigner.dto.response.login.LoginResponse;
import com.bndesigner.service.security.impl.AuthenticationServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthenticationService authenticationService;

    @BeforeEach
    void configurar() {
        authenticationService =
                new AuthenticationServiceImpl(
                        authenticationManager,
                        jwtService
                );
    }

    @Test
    void deveAutenticarUsuarioComCredenciaisValidas() {

        LoginRequest request = new LoginRequest(
                "cliente@email.com",
                "senha123"
        );

        Authentication authentication = org.mockito.Mockito.mock(
                Authentication.class
        );

        when(authenticationManager.authenticate(any()))
                .thenReturn(authentication);

        when(jwtService.gerarToken(authentication))
                .thenReturn("token-jwt-teste");

        LoginResponse response =
                authenticationService.autenticar(request);

        assertEquals(
                "Login realizado com sucesso",
                response.mensagem()
        );

        assertEquals(
                "token-jwt-teste",
                response.token()
        );

        assertEquals(
                "Bearer",
                response.tipo()
        );

        verify(authenticationManager).authenticate(any());

        verify(jwtService).gerarToken(authentication);
    }

    @Test
    void deveFalharQuandoCredenciaisForemInvalidas() {

        LoginRequest request = new LoginRequest(
                "cliente@email.com",
                "senhaerrada"
        );

        when(authenticationManager.authenticate(any()))
                .thenThrow(
                        new BadCredentialsException("Credenciais inválidas")
                );

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.autenticar(request)
        );

        verify(authenticationManager).authenticate(any());

        verifyNoInteractions(jwtService);
    }
}