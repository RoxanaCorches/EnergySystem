package com.example.auth.services;

import com.example.auth.config.RabbitMQConfig;
import com.example.auth.dtos.AuthSyncDTO;
import com.example.auth.entities.Auth;
import com.example.auth.repositories.AuthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class SyncUserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SyncUserService.class);
    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public SyncUserService(AuthRepository authRepository, PasswordEncoder passwordEncoder) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_AUTH_UPDATED)
    public void syncUserUpdate(AuthSyncDTO authSyncDTO) {
        Auth user = authRepository.findById(authSyncDTO.getId())
                .orElseThrow(() -> new RuntimeException("User with id " + authSyncDTO.getId() + " not found"));

        user.setUsername(authSyncDTO.getUsername());
        user.setPassword(passwordEncoder.encode(authSyncDTO.getPassword()));
        authRepository.save(user);
        System.out.println("User " + authSyncDTO.getId() + " sincronizat: username + parolă actualizate");
        }


    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_AUTH_DELETED)
    public void syncDelete(UUID id) {
        Optional<Auth> auth = authRepository.findById(id);
        if (auth.isPresent()) {
            authRepository.deleteById(id);
        }
        else {
            throw new RuntimeException("User with id " + id + " not found");
        }
    }
}
