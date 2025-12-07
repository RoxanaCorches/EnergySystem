package com.example.monitoringservice.services;

import com.example.monitoringservice.config.RabbitMQConfig;
import com.example.monitoringservice.dtos.DeviceDTO;
import com.example.monitoringservice.entities.Device;
import com.example.monitoringservice.repositories.DeviceRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DeviceService {
    private final DeviceRepository deviceRepository;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_DEVICE_CREATED)
    public void receiveCreated(DeviceDTO deviceDTO) {
        Optional<Device> device = deviceRepository.findById(deviceDTO.getId());
        if (device.isEmpty()) {
            Device newDevice = new Device();
            newDevice.setId(deviceDTO.getId());
            newDevice.setName(deviceDTO.getName());
            newDevice.setMaxConsumption(deviceDTO.getMaxConsumption());
            newDevice.setDescription(deviceDTO.getDescription());
            System.out.println("Device creat în device: " + newDevice.getId());
            deviceRepository.save(newDevice);
        } else{
            System.out.println("Device deja există: " + deviceDTO.getId());
        }
    }


    @RabbitListener(queues = RabbitMQConfig.QUEUE_DEVICE_UPDATED)
    public void receiveUpdated(DeviceDTO deviceDTO) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceDTO.getId());
        if (deviceOptional.isPresent()) {
            Device existingDevice = deviceOptional.get();
            existingDevice.setName(deviceDTO.getName());
            existingDevice.setMaxConsumption(deviceDTO.getMaxConsumption());
            existingDevice.setDescription(deviceDTO.getDescription());
            deviceRepository.save(existingDevice);
            System.out.println("Device actualizat în Monitoring Service: " + existingDevice.getId());
        } else {
            Device newDevice = new Device();
            newDevice.setId(deviceDTO.getId());
            newDevice.setName(deviceDTO.getName());
            newDevice.setMaxConsumption(deviceDTO.getMaxConsumption());
            newDevice.setDescription(deviceDTO.getDescription());
            deviceRepository.save(newDevice);
            System.out.println("Device creat în Monitoring Service: " + newDevice.getId());
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_DEVICE_DELETED)
    public void receiveDeleted(DeviceDTO deviceDTO) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceDTO.getId());
        if (deviceOptional.isPresent()) {
            deviceRepository.delete(deviceOptional.get());
            System.out.println("Device șters în Monitoring Service: " + deviceDTO.getId());
        } else {
            System.out.println("Device de șters nu există în Monitoring Service: " + deviceDTO.getId());
        }
    }
}
