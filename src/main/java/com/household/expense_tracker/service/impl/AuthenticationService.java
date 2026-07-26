package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.dto.request.AuthenticationRequest;
import com.household.expense_tracker.dto.response.AuthenticationResponse;
import com.household.expense_tracker.entity.User;
import com.household.expense_tracker.repository.UserRepository;
import com.household.expense_tracker.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtService jwtService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public AuthenticationResponse login(AuthenticationRequest request){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),request.getPassword()));

        UserDetails user = (UserDetails) authentication.getPrincipal();
        String jwt = jwtService.generateToken(user);

        return new AuthenticationResponse(jwt);
    }

    public AuthenticationResponse register(AuthenticationRequest request){
        String encodePassword = passwordEncoder.encode(request.getPassword());
        User user = new User();
        user.setFullname(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encodePassword);
        user.setPhoneNumber(request.getPhoneNumber());

        userRepository.save(user);

        String jwt = jwtService.generateToken(user);
        return new AuthenticationResponse(jwt);

         }
}
