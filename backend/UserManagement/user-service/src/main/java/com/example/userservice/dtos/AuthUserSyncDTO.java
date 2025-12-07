package com.example.userservice.dtos;

import java.io.Serializable;
import java.util.UUID;

public class AuthUserSyncDTO implements Serializable {
    private UUID id;
    private String username;
    private String password;
    public AuthUserSyncDTO() {}

    public AuthUserSyncDTO(UUID id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
}
