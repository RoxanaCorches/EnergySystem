package com.example.userservice.dtos;

import java.io.Serializable;
import java.util.UUID;

public class UserSyncDTO implements Serializable {
    private UUID id;
    private String name;

    public UserSyncDTO() {}

    public UserSyncDTO(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
