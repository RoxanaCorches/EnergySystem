package com.example.deviceservice.dtos;

import java.io.Serializable;
import java.util.UUID;

public class UserDTO implements Serializable {
    private UUID id;
    private String name;

    public UserDTO() {}

    public UserDTO(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }
}
