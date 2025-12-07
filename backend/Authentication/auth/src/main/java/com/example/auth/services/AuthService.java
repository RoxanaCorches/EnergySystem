package com.example.auth.services;

import com.example.auth.config.JwtService;
import com.example.auth.config.RabbitMQConfig;
import com.example.auth.dtos.*;
import com.example.auth.entities.Auth;
import com.example.auth.entities.Role;
import com.example.auth.repositories.AuthRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AuthService {
        private final AuthRepository authRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;
        private final RabbitTemplate rabbitTemplate;
        //private final RestTemplate restTemplate;

        //@Value("${user.service.url}")
        //private String userServiceUrl;

        /*
        @Autowired
        public AuthService(
                AuthRepository authRepository,
                PasswordEncoder passwordEncoder,
                JwtService jwtService,
                AuthenticationManager authenticationManager,
                RestTemplate restTemplate
        ) {
                this.authRepository = authRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
                this.authenticationManager = authenticationManager;
                this.restTemplate = restTemplate;
        }

         */

        @Autowired
        public AuthService(AuthRepository authRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager, RabbitTemplate rabbitTemplate) {
                this.authRepository = authRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
                this.authenticationManager = authenticationManager;
                this.rabbitTemplate = rabbitTemplate;
        }

        public AuthenticationResponse register(RegisterRequest request, String adminToken) {
                Auth user = new Auth();
                user.setUsername(request.getUsername());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setRole(Role.CLIENT);

                Auth savedUser = authRepository.save(user);
                UserDetailsDTO userDetailsDTO = new UserDetailsDTO(
                        savedUser.getId(),
                        request.getName(),
                        savedUser.getUsername(),
                        savedUser.getPassword(),
                        request.getEmail(),
                        request.getAddress(),
                        request.getAge(),
                        savedUser.getRole().name()
                );


                /*
                String url = userServiceUrl + "/users";
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(adminToken);
                HttpEntity<UserDetailsDTO> requestEntity = new HttpEntity<>(userDetailsDTO, headers);
                ResponseEntity<UserDetailsDTO> response = restTemplate.postForEntity(
                        url,
                        requestEntity,
                        UserDetailsDTO.class
                );
                */
              rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.USER_AUTH_CREATED,userDetailsDTO);

                AuthDTO authDTO = new AuthDTO(
                        savedUser.getId(),
                        savedUser.getUsername(),
                        savedUser.getPassword()
                );

                AuthenticationResponse authResponse = new AuthenticationResponse();
                authResponse.setToken(jwtService.generateToken(savedUser));
                authResponse.setAuthUserDTO(authDTO);

                return authResponse;
        }



        public AuthenticationResponse login(AuthenticationRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getUsername(),
                                                request.getPassword()));

                Auth user = authRepository.findByUsername(request.getUsername())
                                .orElseThrow(() -> new RuntimeException("User not found"));

                String token = jwtService.generateToken(user);

                AuthDTO userDTO = new AuthDTO(
                                user.getId(),
                                user.getUsername(),
                                user.getPassword(),
                                user.getRole());

                AuthenticationResponse response = new AuthenticationResponse();
                response.setToken(token);
                response.setAuthUserDTO(userDTO);
                return response;
        }
}
