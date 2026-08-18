package com.ecommerce.ims.notification;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.ecommerce.ims.notification.dto.NotificationRequestDto;
import com.ecommerce.ims.notification.dto.NotificationResponseDto;
import com.ecommerce.ims.notification.entity.NotificationRecord;
import com.ecommerce.ims.notification.exception.ResourceNotFoundException;
import com.ecommerce.ims.notification.repository.NotificationRepository;
import com.ecommerce.ims.notification.service.NotificationServiceImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NotificationServiceApplicationTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private NotificationRecord testRecord;
    private NotificationRequestDto requestDto;

    @BeforeEach
    void setUp() {
        testRecord = new NotificationRecord();
        testRecord.setId(1L);
        testRecord.setMessage("LOW STOCK ALERT: Item 100");
        testRecord.setStatus("UNREAD");
        testRecord.setReceivedAt(LocalDateTime.now());

        requestDto = new NotificationRequestDto();
        requestDto.setMessage("Manual System Alert");
    }

    // ==========================================
    // TESTS FOR: getAllNotifications()
    // ==========================================

    @Test
    void getAllNotifications_ShouldReturnListOfDtos_WhenRecordsExist() {
        // Arrange
        when(notificationRepository.findAll()).thenReturn(Arrays.asList(testRecord));

        // Act
        List<NotificationResponseDto> responseList = notificationService.getAllNotifications();

        // Assert
        assertNotNull(responseList);
        assertEquals(1, responseList.size());
        assertEquals("LOW STOCK ALERT: Item 100", responseList.get(0).getMessage());
        verify(notificationRepository, times(1)).findAll();
    }

    @Test
    void getAllNotifications_ShouldReturnEmptyList_WhenNoRecordsExist() {
        // Arrange
        when(notificationRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<NotificationResponseDto> responseList = notificationService.getAllNotifications();

        // Assert
        assertNotNull(responseList);
        assertTrue(responseList.isEmpty());
        verify(notificationRepository, times(1)).findAll();
    }

    // ==========================================
    // TESTS FOR: getNotificationById()
    // ==========================================

    @Test
    void getNotificationById_ShouldReturnDto_WhenRecordExists() {
        // Arrange
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(testRecord));

        // Act
        NotificationResponseDto response = notificationService.getNotificationById(1L);

        // Assert
        assertNotNull(response);
        assertEquals("LOW STOCK ALERT: Item 100", response.getMessage());
        assertEquals("UNREAD", response.getStatus());
    }

    @Test
    void getNotificationById_ShouldThrowException_WhenRecordDoesNotExist() {
        // Arrange
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            notificationService.getNotificationById(99L);
        });

        assertTrue(exception.getMessage().contains("not found"));
    }

    // ==========================================
    // TESTS FOR: createNotification()
    // ==========================================

    @Test
    void createNotification_ShouldSaveWithDefaultStatus_WhenStatusNotProvided() {
        // Arrange: requestDto has no status set initially
        when(notificationRepository.save(any(NotificationRecord.class))).thenAnswer(invocation -> {
            NotificationRecord saved = invocation.getArgument(0);
            saved.setId(2L);
            saved.setReceivedAt(LocalDateTime.now());
            return saved;
        });

        // Act
        NotificationResponseDto response = notificationService.createNotification(requestDto);

        // Assert
        assertNotNull(response);
        assertEquals("Manual System Alert", response.getMessage());
        assertEquals("UNREAD", response.getStatus()); // Verify default logic
        verify(notificationRepository, times(1)).save(any(NotificationRecord.class));
    }

    @Test
    void createNotification_ShouldSaveWithProvidedStatus_WhenStatusIsProvided() {
        // Arrange
        requestDto.setStatus("ARCHIVED");
        when(notificationRepository.save(any(NotificationRecord.class))).thenAnswer(invocation -> {
            NotificationRecord saved = invocation.getArgument(0);
            saved.setId(3L);
            saved.setReceivedAt(LocalDateTime.now());
            return saved;
        });

        // Act
        NotificationResponseDto response = notificationService.createNotification(requestDto);

        // Assert
        assertNotNull(response);
        assertEquals("ARCHIVED", response.getStatus());
    }

    // ==========================================
    // TESTS FOR: updateNotification()
    // ==========================================

    @Test
    void updateNotification_ShouldUpdateAndReturnDto_WhenRecordExists() {
        // Arrange
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(testRecord));
        when(notificationRepository.save(any(NotificationRecord.class))).thenReturn(testRecord);
        
        requestDto.setMessage("Updated Message");
        requestDto.setStatus("READ");

        // Act
        NotificationResponseDto response = notificationService.updateNotification(1L, requestDto);

        // Assert
        assertNotNull(response);
        assertEquals("Updated Message", response.getMessage());
        assertEquals("READ", response.getStatus());
    }

    @Test
    void updateNotification_ShouldThrowException_WhenRecordDoesNotExist() {
        // Arrange
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            notificationService.updateNotification(99L, requestDto);
        });
        verify(notificationRepository, never()).save(any());
    }

    // ==========================================
    // TESTS FOR: deleteNotification()
    // ==========================================

    @Test
    void deleteNotification_ShouldDelete_WhenRecordExists() {
        // Arrange
        when(notificationRepository.existsById(1L)).thenReturn(true);

        // Act & Assert
        assertDoesNotThrow(() -> notificationService.deleteNotification(1L));
        verify(notificationRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteNotification_ShouldThrowException_WhenRecordDoesNotExist() {
        // Arrange
        when(notificationRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            notificationService.deleteNotification(99L);
        });
        verify(notificationRepository, never()).deleteById(anyLong());
    }

    // ==========================================
    // TESTS FOR: processAndSaveAlert() (Kafka)
    // ==========================================

    @Test
    void processAndSaveAlert_ShouldSaveKafkaMessageAsUnread() {
        // Arrange
        String kafkaMessage = "KAFKA EVENT: Immediate Action Required";

        // Act
        notificationService.processAndSaveAlert(kafkaMessage);

        // Assert
        // Verify the repository's save method was called with a newly mapped record
        verify(notificationRepository, times(1)).save(argThat(record -> 
            record.getMessage().equals("KAFKA EVENT: Immediate Action Required") &&
            record.getStatus().equals("UNREAD")
        ));
    }
}