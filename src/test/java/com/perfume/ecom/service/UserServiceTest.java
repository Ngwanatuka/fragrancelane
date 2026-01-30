package com.perfume.ecom.service;

import com.perfume.ecom.entity.Role;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    public void testSyncUser_AdminUser() {
        String username = "admin";
        String email = "ngwanatuka@gmail.com";
        String sub = "cognito-sub-admin";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.syncUser(username, email, sub);

        assertEquals(Role.ADMIN, result.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testSyncUser_NewUser_Regular() {
        String username = "testuser";
        String email = "test@example.com";
        String sub = "cognito-sub-123";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.syncUser(username, email, sub);

        assertEquals(Role.USER, result.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    public void testSyncUser_ExistingUser() {
        String username = "testuser";
        String email = "test@example.com";
        String sub = "cognito-sub-123";

        User existingUser = new User();
        existingUser.setUsername(username);
        existingUser.setEmail(email);
        existingUser.setRole(Role.USER);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.syncUser(username, email, sub);

        assertEquals(sub, result.getCognitoSub());
        // Verify role enforcement didn't change it for regular user
        assertEquals(Role.USER, result.getRole());
    }
}
