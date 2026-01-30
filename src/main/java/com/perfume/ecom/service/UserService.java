package com.perfume.ecom.service;

import com.perfume.ecom.entity.Role;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User syncUser(String username, String email, String cognitoSub) {
        Optional<User> existingUser = userRepository.findByEmail(email);

        Role role = "ngwanatuka@gmail.com".equalsIgnoreCase(email) ? Role.ADMIN : Role.USER;

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            boolean changed = false;

            if (user.getCognitoSub() == null) {
                user.setCognitoSub(cognitoSub);
                changed = true;
            }
            // Enforce role update if it mismatches (e.g. if rule changed)
            if (!user.getRole().equals(role)) {
                user.setRole(role);
                changed = true;
            }

            if (changed) {
                return userRepository.save(user);
            }
            return user;
        } else {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setCognitoSub(cognitoSub);
            newUser.setRole(role);
            return userRepository.save(newUser);
        }
    }
}
