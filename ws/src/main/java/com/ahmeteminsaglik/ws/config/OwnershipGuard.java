package com.ahmeteminsaglik.ws.config;

import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Ensures that a user account can only be modified by its owner or by an ADMIN.
 */
@Component
public class OwnershipGuard {
    private static final String ADMIN_AUTHORITY = "ROLE_" + EnumAuthority.ROLE_ADMIN.getName();
    private static final String FORBIDDEN_MSG = "You can only modify your own account.";

    private final UserService userService;

    @Autowired
    public OwnershipGuard(UserService userService) {
        this.userService = userService;
    }

    public void requireSelfOrAdmin(Long targetUserId) {
        Authentication auth = getAuthentication();
        if (isAdmin(auth)) {
            return;
        }
        User currentUser = userService.findByUsername(auth.getName());
        if (currentUser == null || targetUserId == null || !Objects.equals(currentUser.getId(), targetUserId)) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN, FORBIDDEN_MSG);
        }
    }

    public void requireSelfOrAdmin(String targetUsername) {
        Authentication auth = getAuthentication();
        if (isAdmin(auth)) {
            return;
        }
        if (targetUsername == null || !targetUsername.equals(auth.getName())) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN, FORBIDDEN_MSG);
        }
    }

    private Authentication getAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ApiRequestException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        }
        return auth;
    }

    private boolean isAdmin(Authentication auth) {
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (ADMIN_AUTHORITY.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
