package spring_lab3_notifications.demo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import spring_lab3_notifications.demo.model.dto.NotificationDto;
import spring_lab3_notifications.demo.model.entity.Notification;
import spring_lab3_notifications.demo.model.entity.User;
import spring_lab3_notifications.demo.model.enums.NotificationChannel;
import spring_lab3_notifications.demo.model.enums.NotificationStatus;
import spring_lab3_notifications.demo.repository.NotificationRepository;
import spring_lab3_notifications.demo.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldCreateNotification() {
        // Подготовка
        User user = new User();
        user.setId(1L);
        user.setEmail("ivan@example.com");

        NotificationDto dto = NotificationDto.builder()
                .title("Напоминание")
                .message("Завтра занятие по Spring")
                .channel(NotificationChannel.EMAIL)
                .recipientId(1L)
                .build();

        Notification savedNotification = new Notification();
        savedNotification.setId(1L);
        savedNotification.setTitle(dto.getTitle());
        savedNotification.setMessage(dto.getMessage());
        savedNotification.setChannel(dto.getChannel());
        savedNotification.setStatus(NotificationStatus.CREATED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenReturn(savedNotification);

        // Вызов
        NotificationDto result = notificationService.createNotification(dto);

        // Проверки
        assertNotNull(result);
        assertEquals("Напоминание", result.getTitle());
        assertEquals("Завтра занятие по Spring", result.getMessage());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void shouldGetNotificationById() {
        // Подготовка
        User user = new User();
        user.setId(1L);

        Notification notification = new Notification();
        notification.setId(1L);
        notification.setTitle("Тест");
        notification.setMessage("Сообщение");
        notification.setRecipient(user);

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        // Вызов
        NotificationDto result = notificationService.getNotificationById(1L);

        // Проверки
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Тест", result.getTitle());
        verify(notificationRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenNotificationNotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> notificationService.getNotificationById(99L));
        verify(notificationRepository).findById(99L);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundForNotification() {
        NotificationDto dto = NotificationDto.builder()
                .title("Тест")
                .message("Сообщение")
                .channel(NotificationChannel.EMAIL)
                .recipientId(99L)
                .build();

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> notificationService.createNotification(dto));
    }

    @Test
    void shouldUpdateNotification() {
        // Подготовка
        User user = new User();
        user.setId(1L);

        Notification existingNotification = new Notification();
        existingNotification.setId(1L);
        existingNotification.setTitle("Старый заголовок");
        existingNotification.setMessage("Старое сообщение");
        existingNotification.setRecipient(user);

        NotificationDto updateDto = NotificationDto.builder()
                .title("Новый заголовок")
                .message("Новое сообщение")
                .channel(NotificationChannel.SMS)
                .status(NotificationStatus.SENT)
                .build();

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(existingNotification));
        when(notificationRepository.save(any(Notification.class))).thenReturn(existingNotification);

        // Вызов
        NotificationDto result = notificationService.updateNotification(1L, updateDto);

        // Проверки
        assertEquals("Новый заголовок", result.getTitle());
        assertEquals("Новое сообщение", result.getMessage());
        verify(notificationRepository).save(any(Notification.class));
    }
}