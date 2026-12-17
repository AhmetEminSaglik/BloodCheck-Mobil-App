package com.ahmeteminsaglik.ws.business.concretes.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.dto.ModelMapper;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.JwtUtil;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserProfileManager implements UserProfileService {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserProfileManager(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public JwtAuthResponse updateProfile(User incoming) {
        if (incoming.getId() == null) {
            throw new ApiRequestException(HttpStatus.BAD_REQUEST, "User id is required.");
        }
        User existing = userService.findByIdWithoutMasking(incoming.getId());

        if (hasText(incoming.getUsername())) {
            existing.setUsername(incoming.getUsername());
        }
        if (hasText(incoming.getName())) {
            existing.setName(incoming.getName());
        }
        if (hasText(incoming.getLastname())) {
            existing.setLastname(incoming.getLastname());
        }
        if (hasText(incoming.getPassword())) {
            existing.setPassword(passwordEncoder.encode(incoming.getPassword()));
        }

        User saved = userService.save(existing);
        String token = jwtUtil.generateToken(saved.getUsername());
        return new JwtAuthResponse(ModelMapper.convertByRole(saved), token);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }
}
