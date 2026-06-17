package spring_lab3_notifications.demo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import spring_lab3_notifications.demo.model.dto.UserDto;
import spring_lab3_notifications.demo.model.entity.User;
import spring_lab3_notifications.demo.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUser() {
        // Подготовка данных
        UserDto dto = UserDto.builder()
                .name("Иван Иванов")
                .email("ivan@example.com")
                .phone("+79990001122")
                .deviceToken("device-token-123")
                .telegramChatId("123456789")
                .build();

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName(dto.getName());
        savedUser.setEmail(dto.getEmail());
        savedUser.setPhone(dto.getPhone());
        savedUser.setDeviceToken(dto.getDeviceToken());
        savedUser.setTelegramChatId(dto.getTelegramChatId());

        // Настройка mock
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Вызов метода
        UserDto result = userService.createUser(dto);

        // Проверки
        assertNotNull(result);
        assertEquals("Иван Иванов", result.getName());
        assertEquals("ivan@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldGetUserById() {
        // Подготовка
        User user = new User();
        user.setId(1L);
        user.setName("Иван");
        user.setEmail("ivan@mail.ru");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Вызов
        UserDto result = userService.getUserById(1L);

        // Проверки
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Иван", result.getName());
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.getUserById(99L));
        verify(userRepository).findById(99L);
    }

    @Test
    void shouldUpdateUser() {
        // Подготовка
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setName("Старое имя");
        existingUser.setEmail("old@mail.ru");

        UserDto updateDto = UserDto.builder()
                .name("Новое имя")
                .email("new@mail.ru")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);

        // Вызов
        UserDto result = userService.updateUser(1L, updateDto);

        // Проверки
        assertEquals("Новое имя", result.getName());
        assertEquals("new@mail.ru", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldDeleteUser() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }
    @Test
    void shouldCallSaveOnRepository() {
        UserDto dto = UserDto.builder()
                .name("Иван")
                .email("ivan@example.com")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(new User());

        userService.createUser(dto);

        verify(userRepository, times(1)).save(any(User.class));
    }
}