package com.customercareai.service;

import com.customercareai.dto.*;
import com.customercareai.entity.AppUser;
import com.customercareai.entity.Business;
import com.customercareai.repository.AppUserRepository;
import com.customercareai.repository.BusinessRepository;
import com.customercareai.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
import java.util.Set;

@Service
public class AuthService {
    private static final Set<String> BUSINESS_TYPES =
        Set.of("AUTOMOBILE", "BIKE", "CUSTOMER_CARE", "BPO", "OTHER");
    private final BusinessRepository businesses;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(BusinessRepository businesses, AppUserRepository users,
                       PasswordEncoder encoder, JwtService jwt) {
        this.businesses = businesses; this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        String type = request.businessType().trim().toUpperCase(Locale.ROOT);
        if (!BUSINESS_TYPES.contains(type))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported businessType");
        Business business = businesses.save(new Business(request.businessName().trim(), type));
        AppUser user = users.save(new AppUser(business.getId(), request.fullName().trim(),
            email, encoder.encode(request.password()), "OWNER"));
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().trim())
            .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
            .filter(u -> "ACTIVE".equals(u.getStatus()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return response(user);
    }

    private AuthResponse response(AppUser user) {
        return new AuthResponse(jwt.generateToken(user), "Bearer", jwt.getExpirationMs() / 1000,
            new AuthResponse.UserProfile(user.getId(), user.getTenantId(),
                user.getFullName(), user.getEmail(), user.getRole()));
    }
}
