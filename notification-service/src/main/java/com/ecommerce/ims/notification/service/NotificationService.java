package com.ecommerce.ims.notification.service;

import com.ecommerce.ims.notification.dto.NotificationRequestDto;
import com.ecommerce.ims.notification.dto.NotificationResponseDto;
import java.util.List;

/**
 * Domain Service interface outlining logic for notification operations.
 */
public interface NotificationService {
    
    List<NotificationResponseDto> getAllNotifications();
    
    NotificationResponseDto getNotificationById(Long id);
    
    NotificationResponseDto createNotification(NotificationRequestDto requestDto);
    
    NotificationResponseDto updateNotification(Long id, NotificationRequestDto requestDto);
    
    void deleteNotification(Long id);
    
    /**
     * Processes an incoming Kafka alert string and saves it to the database.
     * @param message the alert message payload
     */
    void processAndSaveAlert(String message);
}