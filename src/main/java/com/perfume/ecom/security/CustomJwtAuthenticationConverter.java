package com.perfume.ecom.security;

import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String sub = jwt.getSubject();
        List<GrantedAuthority> authorities = new ArrayList<>();

        // 1. Try to find user in DB
        Optional<User> user = userRepository.findByCognitoSub(sub);

        if (user.isPresent()) {
            // Load role from DB
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.get().getRole().name()));
        } else {
            // Fallback: Check for email claim if available (mainly for ID tokens or custom
            // configured Access Tokens)
            String email = jwt.getClaimAsString("email");
            if ("ngwanatuka@gmail.com".equalsIgnoreCase(email)
                    || "ngwanatuka@fragrancelane.online".equalsIgnoreCase(email)) {
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            }
        }

        return new JwtAuthenticationToken(jwt, authorities);
    }
}
