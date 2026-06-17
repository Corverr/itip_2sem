package spring_lab3_notifications.demo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import spring_lab3_notifications.demo.model.dto.RegisterRequest;
import spring_lab3_notifications.demo.model.entity.User;
import spring_lab3_notifications.demo.model.enums.UserRole;
import spring_lab3_notifications.demo.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUser() {
        // Подготовка
        RegisterRequest request = new RegisterRequest();
        request.setName("Иван");
        request.setEmail("ivan@mail.ru");
        request.setPassword("123456");

        when(userRepository.findByEmail("ivan@mail.ru")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());

        // Вызов
        authService.register(request);

        // Проверка
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Подготовка
        RegisterRequest request = new RegisterRequest();
        request.setName("Иван");
        request.setEmail("existing@mail.ru");
        request.setPassword("123456");

        User existingUser = new User();
        existingUser.setEmail("existing@mail.ru");

        when(userRepository.findByEmail("existing@mail.ru")).thenReturn(Optional.of(existingUser));

        // Вызов и проверка
        assertThrows(RuntimeException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldEncodePassword() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Иван");
        request.setEmail("ivan@mail.ru");
        request.setPassword("mySecretPassword");

        when(userRepository.findByEmail("ivan@mail.ru")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("mySecretPassword")).thenReturn("encodedSecretPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            assertEquals("encodedSecretPassword", user.getPassword());
            assertEquals(UserRole.ROLE_USER, user.getRole());
            return user;
        });

        authService.register(request);

        verify(userRepository).save(any(User.class));
    }
}