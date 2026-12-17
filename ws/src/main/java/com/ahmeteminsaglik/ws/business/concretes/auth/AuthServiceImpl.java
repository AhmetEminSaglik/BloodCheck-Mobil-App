package com.ahmeteminsaglik.ws.business.concretes.auth;

import com.ahmeteminsaglik.ws.business.abstracts.auth.AuthService;
import com.ahmeteminsaglik.ws.business.abstracts.login.LoginAttemptService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.LoginCredentials;
import com.ahmeteminsaglik.ws.model.dto.ModelMapper;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.JwtUtil;
import com.ahmeteminsaglik.ws.utility.exception.response.TooManyLoginAttemptsException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final LoginAttemptService loginAttemptService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserService userService, LoginAttemptService loginAttemptService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public JwtAuthResponse login(LoginCredentials credentials, String clientAddress) {
        String username = credentials.getUsername();
        String attemptKey = (username == null ? "" : username.toLowerCase(Locale.ROOT)) + "|" + clientAddress;

        if (loginAttemptService.isBlocked(attemptKey)) {
            throw new TooManyLoginAttemptsException();
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, credentials.getPassword()));
        } catch (AuthenticationException e) {
            loginAttemptService.loginFailed(attemptKey);
            throw e;
        }
        loginAttemptService.loginSucceeded(attemptKey);

        User user = userService.findByUsername(authentication.getName());
        if (user == null) {
            throw new BadCredentialsException("User not found after authentication.");
        }
        String token = jwtUtil.generateToken(user.getUsername());
        return new JwtAuthResponse(ModelMapper.convertByRole(user), token);
    }
}
