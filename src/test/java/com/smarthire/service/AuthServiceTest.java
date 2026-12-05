package com.smarthire.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.smarthire.dto.request.LoginRequest;
import com.smarthire.dto.response.LoginResponse;
import com.smarthire.entity.User;
import com.smarthire.security.CustomUserDetails;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @Mock
    private CustomUserDetails userDetails;

    @Mock
    private User user;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_shouldReturnLoginResponse_whenCredentialsAreValid() {

        LoginRequest request = new LoginRequest();
        request.setEmail("candidate@example.com");
        request.setPassword("password123");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUser()).thenReturn(user);
        when(userDetails.getUsername()).thenReturn("candidate@example.com");
        when(userDetails.getAuthorities()).thenReturn(
                Collections.singleton(
                        new SimpleGrantedAuthority("ROLE_CANDIDATE")
                )
        );

        when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);

        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(jwtService).generateToken(user);
    }

    @Test
    void login_shouldPassEmailAndPasswordToAuthenticationManager() {

        LoginRequest request = new LoginRequest();
        request.setEmail("candidate@example.com");
        request.setPassword("password123");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUser()).thenReturn(user);
        when(userDetails.getUsername()).thenReturn("candidate@example.com");
        when(userDetails.getAuthorities()).thenReturn(
                Collections.singleton(
                        new SimpleGrantedAuthority("ROLE_CANDIDATE")
                )
        );

        when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");

        authService.login(request);

        ArgumentCaptor<Authentication> captor =
                ArgumentCaptor.forClass(Authentication.class);

        verify(authenticationManager).authenticate(captor.capture());

        UsernamePasswordAuthenticationToken authToken =
                (UsernamePasswordAuthenticationToken) captor.getValue();

        org.junit.jupiter.api.Assertions.assertEquals(
                "candidate@example.com", authToken.getPrincipal()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "password123", authToken.getCredentials()
        );
    }

    @Test
    void login_shouldRethrowAuthenticationException_whenCredentialsAreInvalid() {

        LoginRequest request = new LoginRequest();
        request.setEmail("candidate@example.com");
        request.setPassword("wrong-password");

        BadCredentialsException exception =
                new BadCredentialsException("Invalid email or password");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(exception);

        BadCredentialsException thrown =
                org.junit.jupiter.api.Assertions.assertThrows(
                        BadCredentialsException.class,
                        () -> authService.login(request)
                );

        assertSame(exception, thrown);
    }
}