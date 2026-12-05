
package com.smarthire.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.smarthire.dto.request.LoginRequest;
import com.smarthire.dto.response.LoginResponse;
import com.smarthire.entity.User;
import com.smarthire.security.CustomUserDetails;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {
	private static final Logger logger =
	        LoggerFactory.getLogger(AuthService.class);
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
   

    

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
		super();
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		
	}

    public LoginResponse login(LoginRequest request) {

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                        )
                    );

            CustomUserDetails userDetails =
                    (CustomUserDetails) authentication.getPrincipal();

            String token = jwtService.generateToken(
                    getUserFromDetails(userDetails)
            );

            logger.info("User login successful");

            return new LoginResponse(
                    "Login successful",
                    userDetails.getUsername(),
                    userDetails.getAuthorities()
                            .iterator()
                            .next()
                            .getAuthority()
                            .replace("ROLE_", ""),
                    token
            );

        } catch (org.springframework.security.core.AuthenticationException exception) {

        	logger.warn("Failed login attempt");

            throw exception;
        }
    }

    private com.smarthire.entity.User getUserFromDetails(
            CustomUserDetails userDetails) {

        return userDetails.getUser();
    }
}
