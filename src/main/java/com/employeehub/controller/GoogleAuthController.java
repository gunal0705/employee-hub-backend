package com.employeehub.controller;


import com.employeehub.repository.RoleRepository;
import com.employeehub.repository.UserRepository;
import com.employeehub.security.JwtUtil;
import com.employeehub.service.CustomUserDetailsService;
import com.employeehub.dto.AuthResponse;
import com.employeehub.entity.Role;
import com.employeehub.entity.User;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class GoogleAuthController {
	private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    private final String CLIENT_ID = "194365421195-fefi6kga4f32r0657pki6h2v8m5l4umc.apps.googleusercontent.com";

    @PostMapping("/google-login")
    public AuthResponse googleLogin(@RequestBody GoogleLoginRequest request) throws Exception {

        GoogleIdToken idToken = GoogleIdToken.parse(
            JacksonFactory.getDefaultInstance(),
            request.getToken()
        );

        GoogleIdToken.Payload payload = idToken.getPayload();

        if (!CLIENT_ID.equals(payload.getAudience())) {
            throw new RuntimeException("Invalid Google ID token audience");
        }

        String email = payload.getEmail();
        String name = (String) payload.get("name");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    Role userRole = roleRepository.findByName("ADMIN")
                            .orElseThrow(() -> new RuntimeException("Role USER not found"));
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setFullName(name);
                    newUser.setRoles(Collections.singleton(userRole));
                    newUser.setPassword("GOOGLE_USER"); 
                    return userRepository.save(newUser);
                });

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token);
    }

    public static class GoogleLoginRequest {
        private String token;
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}	
