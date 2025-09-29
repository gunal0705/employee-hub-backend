package com.employeehub.controller;

import com.employeehub.config.CryptoUtil;
import com.employeehub.dto.AuthResponse;
import com.employeehub.dto.LoginRequest;
import com.employeehub.dto.RegisterRequest;
import com.employeehub.entity.Role;
import com.employeehub.entity.User;
import com.employeehub.repository.RoleRepository;
import com.employeehub.repository.UserRepository;
import com.employeehub.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService; 

    @PostMapping("/register")
    public String register(@RequestBody Map<String, String> request) throws Exception {
    	
        String encryptedData = request.get("data");
        String decryptedJson = CryptoUtil.decrypt(encryptedData, "Y0txqhjZ3ZZjsVEn9sWliqdAZg17Ho2y");
        ObjectMapper mapper = new ObjectMapper();
        RegisterRequest registerRequest = mapper.readValue(decryptedJson, RegisterRequest.class);
        Role userRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("Role USER not found"));

        User user = new User();
        user.setFullName(registerRequest.getFullName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRoles(Set.of(userRole));
        userRepository.save(user);

        return "User registered successfully!";
    }

    
    @PostMapping("/login")
    public AuthResponse login(@RequestBody Map<String, String> request) throws Exception {
        String encryptedData = request.get("data");
        String decryptedJson = CryptoUtil.decrypt(encryptedData, "Y0txqhjZ3ZZjsVEn9sWliqdAZg17Ho2y");

        ObjectMapper mapper = new ObjectMapper();
        LoginRequest loginRequest = mapper.readValue(decryptedJson, LoginRequest.class);

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token);
    }


}
