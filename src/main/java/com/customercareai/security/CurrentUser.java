package com.customercareai.security;

import com.customercareai.entity.AppUser;
import com.customercareai.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    private final AppUserRepository users;
    public CurrentUser(AppUserRepository users) { this.users = users; }

    public AppUser require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) throw new IllegalStateException("Unauthenticated");
        return users.findByEmailIgnoreCase(auth.getName())
            .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists"));
    }
}
