package com.perfume.ecom.config;

import com.perfume.ecom.entity.Role;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        for (String adminEmail : new String[] { "ngwanatuka@gmail.com", "ngwanatuka@fragrancelane.online" }) {
            Optional<User> userOpt = userRepository.findByEmail(adminEmail);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (user.getRole() != Role.ADMIN) {
                    user.setRole(Role.ADMIN);
                    userRepository.save(user);
                    System.out.println("Successfully granted ADMIN role to " + adminEmail);
                } else {
                    System.out.println("User " + adminEmail + " is already an ADMIN.");
                }
            } else {
                System.out.println(
                        "Could not find user " + adminEmail + " to grant ADMIN role. They must sign up first.");
            }
        }
    }
}
