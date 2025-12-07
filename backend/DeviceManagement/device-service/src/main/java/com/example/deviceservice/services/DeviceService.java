package com.example.deviceservice.services;

import com.example.deviceservice.config.RabbitMQConfig;
import com.example.deviceservice.dtos.DeviceDTO;
import com.example.deviceservice.dtos.DeviceDetailsDTO;
import com.example.deviceservice.dtos.builders.DeviceBuilder;
import com.example.deviceservice.entities.Device;
import com.example.deviceservice.handlers.exceptions.model.ResourceNotFoundException;
import com.example.deviceservice.repositories.DeviceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, RabbitTemplate rabbitTemplate) {
        this.deviceRepository = deviceRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<DeviceDTO> findDevices() {
        List<Device> deviceList = deviceRepository.findAll();
        return deviceList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Optional<Device> optionalDevice = deviceRepository.findById(id);
        if (!optionalDevice.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        return DeviceBuilder.toDeviceDetailsDTO(optionalDevice.get());
    }

    public UUID insert(DeviceDetailsDTO deviceDTO) {
        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());

        try {
            DeviceDTO deviceDTO1 = new DeviceDTO(device.getId(), device.getName(), device.getMaxConsumption(), device.getDescription());
            System.out.println("Trimit mesaj către Monitoring Service: " + deviceDTO1.getId());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.MONITORING_DEVICE_CREATED,
                    deviceDTO1
            );
            System.out.println("Mesaj trimis cu succes către Monitoring Service!");
        } catch (Exception e) {
            System.err.println("Eroare la trimiterea mesajului către Monitoring Service: " + e.getMessage());
        }
        return device.getId();
    }

    public UUID update(DeviceDetailsDTO deviceDTO) {
        UUID deviceId = deviceDTO.getId();
        Device existingDevice = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Device with id " + deviceId + " not found"));
        if (deviceDTO.getName() != null) {
            existingDevice.setName(deviceDTO.getName());
        }
        if (deviceDTO.getMaxConsumption() != null) {
            existingDevice.setMaxConsumption(deviceDTO.getMaxConsumption());
        }
        if (deviceDTO.getDescription() != null) {
            existingDevice.setDescription(deviceDTO.getDescription());
        }
        Device updatedDevice = deviceRepository.save(existingDevice);
        LOGGER.debug("Device with id {} was updated in db", updatedDevice.getId());

        try {
            DeviceDTO deviceDTO1 = new DeviceDTO(
                    updatedDevice.getId(),
                    updatedDevice.getName(),
                    updatedDevice.getMaxConsumption(),
                    updatedDevice.getDescription()
            );
            System.out.println("Trimit mesaj către Monitoring Service: " + deviceDTO1.getId());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.MONITORING_DEVICE_UPDATED,
                    deviceDTO1
            );
            System.out.println("Mesaj trimis cu succes către Monitoring Service!");
        } catch (Exception e) {
            System.err.println("Eroare la trimiterea mesajului către Monitoring Service: " + e.getMessage());
        }

        return updatedDevice.getId();
    }

    public void delete(UUID id) {
        Device deviceDelete = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Device-ul cu id-ul " + id + " nu a fost găsit în baza de date."));

        deviceRepository.delete(deviceDelete);

        try {
            DeviceDTO deviceDTO = new DeviceDTO(
                    deviceDelete.getId(),
                    deviceDelete.getName(),
                    deviceDelete.getMaxConsumption(),
                    deviceDelete.getDescription()
            );
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    RabbitMQConfig.MONITORING_DEVICE_DELETED,
                    deviceDTO
            );
            System.out.println("Mesaj de delete trimis către Monitoring Service: " + deviceDTO.getId());
        } catch (Exception e) {
            System.err.println("Eroare la trimiterea mesajului de delete către Monitoring Service: " + e.getMessage());
        }
    }
}
