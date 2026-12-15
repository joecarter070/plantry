package com.plantry.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.plantry.dto.AuthDTO;
import com.plantry.model.User;
import com.plantry.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String TEST_SECRET = "PlantryDemo4SuperSecretKeyForJwtSigning2026!";
    private static final long TEST_EXPIRATION_MS = 1800000L; // 30 minutes

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, TEST_SECRET, TEST_EXPIRATION_MS);
    }

    @Test
    void register_validUser_hashesPasswordAndReturnsJwt() {
        AuthDTO request = new AuthDTO();
        request.setName("Joe Carter");
        request.setEmail("Joe@Plantry.com");
        request.setPassword("Secret1234");

        when(userRepository.findByEmail("joe@plantry.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setUserId("user-123");
            return saved;
        });

        AuthDTO response = userService.register(request);

        assertEquals("user-123", response.getUserId());
        assertEquals("joe@plantry.com", response.getEmail());
        assertNotNull(response.getToken());
        assertTrue(response.getExpiresAt() > System.currentTimeMillis());

        verify(userRepository).save(argThat(user ->
                user.getPasswordHash().startsWith("$2") &&
                !user.getPasswordHash().equals("Secret1234")
        ));
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        AuthDTO request = new AuthDTO();
        request.setName("Joe");
        request.setEmail("joe@plantry.com");
        request.setPassword("Secret1234");

        when(userRepository.findByEmail("joe@plantry.com")).thenReturn(Optional.of(new User()));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.register(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void register_shortPassword_throwsBadRequest() {
        AuthDTO request = new AuthDTO();
        request.setName("Joe");
        request.setEmail("joe@plantry.com");
        request.setPassword("short");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void login_validBcryptCredentials_returnsUserAndValidJwt() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User existing = new User();
        existing.setUserId("user-123");
        existing.setName("Joe");
        existing.setEmail("joe@plantry.com");
        existing.setPasswordHash(encoder.encode("Secret1234"));

        AuthDTO request = new AuthDTO();
        request.setEmail("joe@plantry.com");
        request.setPassword("Secret1234");

        when(userRepository.findByEmail("joe@plantry.com")).thenReturn(Optional.of(existing));

        AuthDTO response = userService.login(request);

        assertEquals("user-123", response.getUserId());
        assertEquals("user-123", userService.validateAndExtractUserId(response.getToken()));
    }

    @Test
    void login_wrongPassword_throwsUnauthorized() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User existing = new User();
        existing.setEmail("joe@plantry.com");
        existing.setPasswordHash(encoder.encode("Secret1234"));

        AuthDTO request = new AuthDTO();
        request.setEmail("joe@plantry.com");
        request.setPassword("WrongPass99");

        when(userRepository.findByEmail("joe@plantry.com")).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.login(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void login_legacyPlaintextPassword_upgradesHashToBcrypt() {
        User legacyUser = new User();
        legacyUser.setUserId("legacy-1");
        legacyUser.setName("Legacy User");
        legacyUser.setEmail("legacy@plantry.com");
        legacyUser.setPasswordHash("Test1234");

        AuthDTO request = new AuthDTO();
        request.setEmail("legacy@plantry.com");
        request.setPassword("Test1234");

        when(userRepository.findByEmail("legacy@plantry.com")).thenReturn(Optional.of(legacyUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthDTO response = userService.login(request);

        assertEquals("legacy-1", response.getUserId());
        assertTrue(legacyUser.getPasswordHash().startsWith("$2"));
        verify(userRepository).save(legacyUser);
    }

    @Test
    void validateAndExtractUserId_tamperedOrExpiredToken_throwsUnauthorized() {
        assertThrows(ResponseStatusException.class,
                () -> userService.validateAndExtractUserId("invalid.jwt.token"));

        UserService expiredService = new UserService(userRepository, TEST_SECRET, -1000L);
        User user = new User();
        user.setUserId("user-123");
        user.setEmail("joe@plantry.com");
        user.setName("Joe");
        String expiredToken = expiredService.generateToken(user);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userService.validateAndExtractUserId(expiredToken));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }
}