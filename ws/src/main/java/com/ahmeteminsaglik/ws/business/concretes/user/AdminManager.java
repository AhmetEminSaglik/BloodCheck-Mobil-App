package com.ahmeteminsaglik.ws.business.concretes.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.AdminService;
import com.ahmeteminsaglik.ws.dataaccess.user.UserRepository;
import com.ahmeteminsaglik.ws.model.users.Admin;
import org.springframework.beans.factory.annotation.Autowired;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AdminManager implements AdminService {
    private final UserRepository userRepository;

    @Autowired
    public AdminManager(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Admin findById(long id) {
        User user = userRepository.findById(id).orElse(null);
        if (!(user instanceof Admin admin)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Admin is not found.");
        }
        return admin;
    }
}
