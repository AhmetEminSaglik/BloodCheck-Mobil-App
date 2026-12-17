package com.ahmeteminsaglik.ws.business.concretes.signup;

import com.ahmeteminsaglik.ws.business.abstracts.singup.SignupValidationService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.business.concretes.login.SignupCredentialsValidation;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.Result;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class SignupUser {
    private static final Logger log = LoggerFactory.getLogger(SignupUser.class);
    private final UserService service;
    private final PasswordEncoder passwordEncoder;
    private final SignupValidationService signupValidationService;

    public SignupUser(UserService service, PasswordEncoder passwordEncoder) {
        this.service = service;
        this.passwordEncoder = passwordEncoder;
        this.signupValidationService = new SignupCredentialsValidation(service);
    }

    public DataResult<User> signup(User user) {
        Result result = signupValidationService.validateSingupCredentials(user.getUsername());
        if (!result.isSuccess()) {
            log.info("Signup rejected: {}", result.getMessage());
            throw new ApiRequestException(HttpStatus.CONFLICT, result.getMessage());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user = service.save(user);
        DataResult<User> dataResult = new SuccessDataResult<>(user, user.getClass().getSimpleName() + " is created successfully.");
        log.info(dataResult.getMessage());
        return dataResult;
    }
}
