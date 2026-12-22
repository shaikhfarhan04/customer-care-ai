package com.customercareai.controller;

import com.customercareai.entity.AppUser;
import com.customercareai.repository.BusinessRepository;
import com.customercareai.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final CurrentUser currentUser;
    private final BusinessRepository businesses;
    public UserController(CurrentUser currentUser, BusinessRepository businesses) {
        this.currentUser = currentUser; this.businesses = businesses;
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        AppUser user = currentUser.require();
        var business = businesses.findById(user.getTenantId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));
        return Map.of(
            "id", user.getId(), "tenantId", user.getTenantId(),
            "fullName", user.getFullName(), "email", user.getEmail(),
            "role", user.getRole(), "businessName", business.getName(),
            "businessType", business.getBusinessType()
        );
    }
}
