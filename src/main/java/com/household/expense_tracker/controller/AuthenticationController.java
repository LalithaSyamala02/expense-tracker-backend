package com.household.expense_tracker.controller;

import com.household.expense_tracker.dto.request.AuthenticationRequest;
import com.household.expense_tracker.dto.response.AuthenticationResponse;
import com.household.expense_tracker.security.jwt.JwtService;
import com.household.expense_tracker.service.impl.AuthenticationService;
import io.jsonwebtoken.Jwt;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    private final AuthenticationService authService;

    public AuthenticationController(AuthenticationService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Authenticate a user and generate jwt token")
    @PostMapping("/login")
    public AuthenticationResponse login(@Valid @RequestBody AuthenticationRequest authRequest){
        logger.info("Inside login controller");
        return authService.login(authRequest);
    }

    @Operation(summary = "Register a new user")
    @PostMapping("/register")
    public AuthenticationResponse register(@Valid @RequestBody AuthenticationRequest authRequest){
        logger.info("Inside register controller");
        return authService.register(authRequest);
    }
}
