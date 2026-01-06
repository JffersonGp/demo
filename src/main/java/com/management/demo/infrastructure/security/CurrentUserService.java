package com.management.demo.infrastructure.security;

import com.management.demo.application.port.out.CurrentUserPort;
import com.management.demo.domain.model.UserId;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CurrentUserService implements CurrentUserPort {

    @Override
    public Optional<UserId> getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal userPrincipal) {
            return Optional.of(userPrincipal.getUserId());
        }

        return Optional.empty();
    }
}
