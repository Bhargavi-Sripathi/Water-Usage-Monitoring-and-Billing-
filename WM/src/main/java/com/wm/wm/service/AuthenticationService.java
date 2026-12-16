package com.wm.wm.service;

import com.wm.wm.entity.User;
import com.wm.wm.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException(
                    "User is not authenticated"
            );
        }

        Object principal =
                authentication.getPrincipal();

        Long userId = null;

        if (principal instanceof Long) {

            userId = (Long) principal;

        } else if (principal instanceof Number) {

            userId = ((Number) principal).longValue();

        } else if (principal instanceof String) {

            try {
                userId = Long.parseLong(
                        (String) principal
                );
            } catch (NumberFormatException e) {

                throw new RuntimeException(
                        "Invalid authenticated user"
                );
            }
        }

        if (userId == null) {

            throw new RuntimeException(
                    "Invalid authenticated user"
            );
        }

        return userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Authenticated user not found"
                        ));
    }

    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public String getCurrentUserEmail() {
        return getCurrentUser().getEmail();
    }

    public String getCurrentUserRole() {
        return getCurrentUser().getRole();
    }

    public Long getCurrentCommunityId() {
        User user = getCurrentUser();

        if (user.getCommunity() == null) {
            return null;
        }

        return user.getCommunity().getId();
    }

    public boolean hasRole(String role) {
        return role != null &&
                role.equalsIgnoreCase(getCurrentUserRole());
    }

    public boolean isAdmin() {
        return hasRole("ADMIN") ||
                hasRole("COMMUNITY_ADMIN") ||
                hasRole("MAIN_ADMIN");
    }

    public boolean isResident() {
        return hasRole("RESIDENT");
    }
}