package com.example.deviceservice.services;

import com.example.deviceservice.dtos.UserDTO;
import com.example.deviceservice.config.RabbitMQConfig;
import com.example.deviceservice.entities.UserD;
import com.example.deviceservice.repositories.UserRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserD> getAll() {
        return userRepository.findAll();
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_CREATED)
    public void syncCreate(UserDTO userSync) {
        System.out.println("Device Service: primit user " + userSync.getId() + " / " + userSync.getName());
        Optional<UserD> existing = userRepository.findById(userSync.getId());
        if (existing.isEmpty()) {
            UserD newUser = new UserD();
            newUser.setId(userSync.getId());
            newUser.setName(userSync.getName());
            userRepository.save(newUser);
            System.out.println("User creat în device-service: " + newUser.getId());
        } else {
            System.out.println("User deja există: " + userSync.getId());
        }

    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_UPDATED)
    public void syncUpdate(UserDTO userSync) {
        System.out.println("Device Service: primit UPDATE user " + userSync.getId() + " / " + userSync.getName());
        Optional<UserD> existing = userRepository.findById(userSync.getId());
        if (existing.isPresent()) {
            UserD existingUser = existing.get();
            existingUser.setName(userSync.getName());
            userRepository.save(existingUser);
            System.out.println("User actualizat în device-service: " + existingUser.getId());
        } else {
            System.out.println("User nu există, îl creez: " + userSync.getId());
            UserD newUser = new UserD();
            newUser.setId(userSync.getId());
            newUser.setName(userSync.getName());
            userRepository.save(newUser);
            System.out.println("User creat nou în device-service: " + newUser.getId());
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_USER_DELETED)
    public void syncDelete(UUID id) {
        userRepository.deleteById(id);
        System.out.println("Deleted user from device service: " + id);
    }
}
