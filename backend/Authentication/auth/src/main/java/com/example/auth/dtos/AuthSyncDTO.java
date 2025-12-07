package com.example.auth.dtos;

import java.io.Serializable;
import java.util.UUID;

public class AuthSyncDTO  {
    private UUID id;
    private String username;
    private String password;
    public AuthSyncDTO() {}

    public AuthSyncDTO(UUID id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }
    public UUID getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
