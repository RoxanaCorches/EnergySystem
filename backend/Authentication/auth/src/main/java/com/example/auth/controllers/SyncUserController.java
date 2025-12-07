package com.example.auth.controllers;

import com.example.auth.dtos.AuthSyncDTO;
import com.example.auth.services.SyncUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/sync/users")
public class SyncUserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncUserController.class);
    private final SyncUserService syncUserService;

    @Autowired
    public SyncUserController(SyncUserService syncUserService) {
        this.syncUserService = syncUserService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> syncUserUpdate(@PathVariable UUID id, @RequestBody AuthSyncDTO dto) {
        syncUserService.syncUserUpdate(dto);
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        try {
            syncUserService.syncDelete(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            LOGGER.error("Error deleting user with id {} in sync endpoint: {}", id, e.getMessage(), e);
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
