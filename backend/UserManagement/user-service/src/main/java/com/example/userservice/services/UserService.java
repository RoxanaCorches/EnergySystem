package com.example.userservice.services;

import com.example.userservice.config.RabbitMQConfig;
import com.example.userservice.dtos.*;
import com.example.userservice.dtos.builders.UserBuilder;
import com.example.userservice.entities.Role;
import com.example.userservice.entities.User;
import com.example.userservice.handlers.exceptions.model.ResourceNotFoundException;
import com.example.userservice.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public UserService(UserRepository userRepository, RabbitTemplate rabbitTemplate) {
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

/*
    private final RestTemplate restTemplate;

    @Value("${device.service.url}")
    private String deviceServiceUrl;
    @Value("${auth.service.url}")
    private String authServiceUrl;

    @Autowired
    public UserService(UserRepository userRepository, RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.restTemplate = restTemplate;
    }
*/

    public List<UserGetDTO> findUsers() {
        List<User> userList = userRepository.findAll();
        return userList.stream()
                .filter(user -> !user.getRole().equals(Role.ADMIN))
                .map(UserBuilder::toUserGetDTO)
                .collect(Collectors.toList());
    }

    public UserDetailsDTO findUserById(UUID id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        return UserBuilder.toUserDetailsDTO(userOptional.get());
    }


    @RabbitListener(queues = RabbitMQConfig.AUTH_USER_QUEUE)
    public UUID insert(UserDetailsDTO userDTO) {
        User user = UserBuilder.toEntity(userDTO);
        user = userRepository.save(user);
        LOGGER.debug("User with id {} was inserted in db", user.getId());

        /*
        try {
            //sincronizarea cu device-service, in functie de id si name
            String url = deviceServiceUrl + "/sync/users";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            UserSyncDTO syncDTO = new UserSyncDTO(user.getId(), user.getName());
            HttpEntity<UserSyncDTO> request = new HttpEntity<>(syncDTO, headers);
            //RestTemplate pentru a face un request HTTP POST către device-service.
            ResponseEntity<Void> response = restTemplate.postForEntity(url, request, Void.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                LOGGER.info("Utilizatorul cu id {} a fost adaugat cu success", user.getId());
            } else {
                LOGGER.warn("Utilizatorul cu id {} nu a putut fi adaugat in baza de date user din device-service", user.getId());
            }
        } catch (Exception e) {
            LOGGER.error("Sincronizarea utilizatorului {} cu serviciul device-service a eșuat: {}", user.getId(), e.getMessage());
            userRepository.delete(user);
            throw new RuntimeException("Sincronizarea utilizatorului cu serviciul device-service a eșuat. Inserarea a fost anulată (rollback).", e);
        }
        */

        try {
            UserSyncDTO syncDTO = new UserSyncDTO(user.getId(), user.getName());
            System.out.println("Trimit mesaj device.userCreated către Device Service: " + syncDTO.getId());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.DEVICE_USER_CREATED,
                    syncDTO
            );

            System.out.println("Mesaj trimis cu succes către Device Service!");
        } catch (Exception e) {
            System.err.println("Eroare la trimiterea mesajului către Device Service: " + e.getMessage());
        }
        return user.getId();
    }

    @Transactional
    public UUID update(UserUpdateDTO userDTO) {
        UUID userId = userDTO.getId();
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User with id " + userId + " not found"));
        if (userDTO.getName() != null) {
            existingUser.setName(userDTO.getName());
        }
        if (userDTO.getUsername() != null) {
            existingUser.setUsername(userDTO.getUsername());
        }
        if (userDTO.getPassword() != null) {
            existingUser.setPassword(userDTO.getPassword());
        }

        User updatedUser = userRepository.saveAndFlush(existingUser);
        LOGGER.debug("User with id {} was updated in db", updatedUser.getId());

        try {
            //sincronizare device
            UserSyncDTO syncDTO = new UserSyncDTO(updatedUser.getId(), updatedUser.getName());
            System.out.println("Trimit mesaj device.userUpdated către Device Service: " + syncDTO.getId());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.DEVICE_USER_UPDATED,
                    syncDTO
            );
            System.out.println("Mesaj trimis cu succes către Device Service!");

            //sincronizare auth
            AuthUserSyncDTO authDTO = new AuthUserSyncDTO(
                    updatedUser.getId(),
                    updatedUser.getUsername(),
                    updatedUser.getPassword()
            );
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.AUTH_USER_UPDATED,
                    authDTO
            );
            System.out.println("Mesaj trimis cu succes către Auth Service!");

        } catch (Exception e) {
            LOGGER.error("Eroare la trimiterea mesajului către Device Service sau Auth Service: {}", e.getMessage(), e);
        }

        /*
        try {
            //sincronizare device-service
            String deviceUrl = deviceServiceUrl + "/sync/users/" + updatedUser.getId();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            UserSyncDTO syncDTO = new UserSyncDTO(updatedUser.getId(), updatedUser.getName());
            HttpEntity<UserSyncDTO> request = new HttpEntity<>(syncDTO, headers);
            restTemplate.exchange(deviceUrl, HttpMethod.PUT, request, Void.class);
            LOGGER.info("User with id {} synchronized update with device-service", updatedUser.getId());

            //sincronizare auth-service
            String authUrl = authServiceUrl + "/sync/users/" + updatedUser.getId();
            AuthUserSyncDTO authDTO = new AuthUserSyncDTO(
                    updatedUser.getId(),
                    updatedUser.getUsername(),
                    updatedUser.getPassword()
            );
            HttpEntity<AuthUserSyncDTO> authRequest = new HttpEntity<>(authDTO, headers);
            restTemplate.exchange(authUrl, HttpMethod.PUT, authRequest, Void.class);
            LOGGER.info("User with id {} synchronized update with auth-service", updatedUser.getId());
        } catch (Exception e) {
            LOGGER.error("Failed to sync update for user {}: {}", updatedUser.getId(), e.getMessage());
            throw new RuntimeException("Failed to sync update with device-service.", e);
        }

         */

        return updatedUser.getId();
    }

    public UUID delete(UUID id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isEmpty()) {
            LOGGER.warn("User with id {} not found in DB", id);
            throw new EntityNotFoundException("User-ul cu id-ul " + id + " nu există în baza de date.");
        }
        userRepository.delete(userOptional.get());
        LOGGER.info("User with id {} was deleted from DB", id);

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.DEVICE_USER_DELETED,
                    id
            );
            LOGGER.info("User with id {} deleted also in device-service", id);
        } catch (Exception e) {
            LOGGER.error("Failed to delete user {} from device-service: {}", id, e.getMessage());
        }

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.AUTH_USER_DELETED,
                    id
            );
            LOGGER.info("User with id {} deleted also in auth-service", id);
        } catch (Exception e) {
            LOGGER.error("Failed to delete user {} from auth-service: {}", id, e.getMessage());
        }

        /*
        //Sincronizare device-service
        try {
            String deviceUrl = deviceServiceUrl + "/sync/users/" + id;
            restTemplate.delete(deviceUrl);
            LOGGER.info("User with id {} deleted also in device-service", id);
        } catch (Exception e) {
            LOGGER.error("Failed to delete user {} from device-service: {}", id, e.getMessage());
        }

        // Sincronizare auth-service
        try {
            String authUrl = authServiceUrl + "/sync/users/" + id;
            restTemplate.delete(authUrl);
            LOGGER.info("User with id {} deleted also in auth-service", id);
        } catch (Exception e) {
            LOGGER.error("Failed to delete user {} from auth-service: {}", id, e.getMessage());
        }

         */
        return id;
    }
}
