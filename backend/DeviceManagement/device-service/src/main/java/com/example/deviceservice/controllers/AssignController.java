package com.example.deviceservice.controllers;

import com.example.deviceservice.dtos.DeviceDTO;
import com.example.deviceservice.dtos.ViewUsersDevicesDTO;
import com.example.deviceservice.services.UserDeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sync/assign")
public class AssignController {
    private final UserDeviceService userDeviceService;

    public AssignController(UserDeviceService userDeviceService) {
        this.userDeviceService = userDeviceService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceDTO>> getDevicesForUser(@PathVariable UUID userId) {
        try {
            List<DeviceDTO> devices = userDeviceService.getDevicesForUser(userId);
            return ResponseEntity.ok(devices);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.emptyList());
        }
    }

    @GetMapping("/allUsersDevices")
    public ResponseEntity<List<ViewUsersDevicesDTO>> getAllUsersDevices() {
        List<ViewUsersDevicesDTO> result = userDeviceService.viewDevicesForUsers() ;
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{userId}/{deviceId}")
    public ResponseEntity<String> assignDevice(@PathVariable UUID userId, @PathVariable UUID deviceId) {
        String result = userDeviceService.assignDeviceToUser(userId, deviceId);
        return ResponseEntity.ok(result);
    }
}
