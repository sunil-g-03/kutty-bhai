package com.ecommerce.ims.notification.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.ecommerce.ims.notification.dto.NotificationRequestDto;
import com.ecommerce.ims.notification.dto.NotificationResponseDto;
import com.ecommerce.ims.notification.entity.NotificationRecord;
import com.ecommerce.ims.notification.exception.ResourceNotFoundException;
import com.ecommerce.ims.notification.repository.NotificationRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public List<NotificationResponseDto> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationResponseDto getNotificationById(Long id) {
        NotificationRecord record = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification with ID " + id + " not found."));
        return mapToDto(record);
    }

    @Override
    public NotificationResponseDto createNotification(NotificationRequestDto requestDto) {
        NotificationRecord record = new NotificationRecord();
        record.setMessage(requestDto.getMessage());
        // Default to UNREAD if the user doesn't provide a status
        record.setStatus(requestDto.getStatus() != null ? requestDto.getStatus() : "UNREAD");
        
        NotificationRecord savedRecord = notificationRepository.save(record);
        return mapToDto(savedRecord);
    }

    @Override
    public NotificationResponseDto updateNotification(Long id, NotificationRequestDto requestDto) {
        NotificationRecord record = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification with ID " + id + " not found."));

        record.setMessage(requestDto.getMessage());
        if (requestDto.getStatus() != null) {
            record.setStatus(requestDto.getStatus());
        }

        NotificationRecord updatedRecord = notificationRepository.save(record);
        return mapToDto(updatedRecord);
    }

    @Override
    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete; Notification with ID " + id + " not found.");
        }
        notificationRepository.deleteById(id);
    }

    @Override
    @KafkaListener(topics = "inventory-events-topic", groupId = "inventory-alerts-group")
    public void processAndSaveAlert(String message) {
        System.out.println("🚨 KAFKA ALERT RECEIVED: " + message);

        NotificationRecord record = new NotificationRecord();
        record.setMessage(message);
        record.setStatus("UNREAD");

        notificationRepository.save(record);
    }

    private NotificationResponseDto mapToDto(NotificationRecord record) {
        NotificationResponseDto dto = new NotificationResponseDto();
        dto.setId(record.getId());
        dto.setMessage(record.getMessage());
        dto.setReceivedAt(record.getReceivedAt());
        dto.setStatus(record.getStatus());
        return dto;
    }
}