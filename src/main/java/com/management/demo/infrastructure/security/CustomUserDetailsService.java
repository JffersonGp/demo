package com.management.demo.infrastructure.security;

import com.management.demo.domain.model.UserId;
import com.management.demo.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.management.demo.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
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
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return new UserPrincipal(
            UserId.of(user.getId()),
            user.getUsername(),
            user.getEmail(),
            user.getPassword()
        );
    }
}
