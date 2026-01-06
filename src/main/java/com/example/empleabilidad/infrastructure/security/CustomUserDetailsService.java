package com.example.empleabilidad.infrastructure.security;

import com.example.empleabilidad.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserJpaRepository userRepository;

    public CustomUserDetailsService(UserJpaRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .map(user -> {
                    String role = user.getRole();
                    com.example.empleabilidad.domain.model.UserRole userRole = role == null
                            ? com.example.empleabilidad.domain.model.UserRole.USER
                            : com.example.empleabilidad.domain.model.UserRole.valueOf(role);
                    return new UserPrincipal(user.getId(), user.getUsername(), user.getPassword(), userRole);
                })
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
