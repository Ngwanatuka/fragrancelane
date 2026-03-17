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

    private final EmailService emailService;
    private final UserRepository userRepository;

    public void sendContactMessage(com.perfume.ecom.payload.ContactRequest request) {
        emailService.sendContactMessage(request.getName(), request.getEmail(), request.getMessage());
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByCognitoSub(String sub) {
        return userRepository.findByCognitoSub(sub);
    }

    public User updateProfile(String sub, User profileData) {
        User user = userRepository.findByCognitoSub(sub)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (profileData.getDateOfBirth() != null) {
            if (user.getDateOfBirth() != null && !user.getDateOfBirth().equals(profileData.getDateOfBirth())) {
                throw new RuntimeException(
                        "Birthday is already set and cannot be changed. Please contact support at ngwanatuka@fragrancelane.online for assistance.");
            }
            user.setDateOfBirth(profileData.getDateOfBirth());
        }
        // Add other fields if necessary
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User syncUser(String username, String email, String cognitoSub) {
        System.out.println("Syncing user: username=" + username + ", email=" + email + ", sub=" + cognitoSub);
        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isEmpty()) {
            existingUser = userRepository.findByUsername(username);
        }

        Role role = ("ngwanatuka@gmail.com".equalsIgnoreCase(email)
                || "ngwanatuka@fragrancelane.online".equalsIgnoreCase(email)) ? Role.ADMIN : Role.USER;

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            boolean changed = false;

            // Update sub if new or different (e.g. re-created user pool)
            if (cognitoSub != null && !cognitoSub.equals(user.getCognitoSub())) {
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
