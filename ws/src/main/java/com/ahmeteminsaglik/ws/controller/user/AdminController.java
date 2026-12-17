package com.ahmeteminsaglik.ws.controller.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.users.Admin;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admins")
@CrossOrigin
public class AdminController {
    private final UserService userService;
    private final UserProfileService userProfileService;

    public AdminController(UserService userService, UserProfileService userProfileService) {
        this.userService = userService;
        this.userProfileService = userProfileService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<DataResult<Admin>> findById(@PathVariable long id) {
        User user = userService.findById(id);
        if (!(user instanceof Admin admin)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Admin is not found.");
        }
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(admin, "Admin retrieved Successfully."));
    }

    @PutMapping()
    @PreAuthorize("@ownership.isSelfOrAdmin(#newUser.id)")
    public ResponseEntity<DataResult<JwtAuthResponse>> updateAdmin(@RequestBody Admin newUser) {
        JwtAuthResponse response = userProfileService.updateProfile(newUser);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(response, "Admin is updated"));
    }
}
