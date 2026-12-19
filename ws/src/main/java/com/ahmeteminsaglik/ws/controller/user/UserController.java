package com.ahmeteminsaglik.ws.controller.user;

import com.ahmeteminsaglik.ws.business.abstracts.account.AccountDeletionService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.LoginCredentials;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.CustomUTCTime;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/users")
@CrossOrigin
public class UserController {
    private final UserService userService;
    private final UserProfileService userProfileService;
    private final AccountDeletionService accountDeletionService;

    public UserController(UserService userService, UserProfileService userProfileService, AccountDeletionService accountDeletionService) {
        this.userService = userService;
        this.userProfileService = userProfileService;
        this.accountDeletionService = accountDeletionService;
    }

    /** Tum kullanicilar: sadece ADMIN (SecurityConfig). */
    @GetMapping()
    public ResponseEntity<DataResult<List<User>>> findAllUserList() {
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(userService.findAll(), "All users retrieved Successfully."));
    }

    /** Son X dakikada kaydolan kullanicilar: sadece ADMIN (SecurityConfig). */
    @GetMapping("/time/minutes/{min}")
    public ResponseEntity<DataResult<List<User>>> findByLastCreatedMinusMinutes(@PathVariable int min) {
        LocalDateTime localDateTime = CustomUTCTime.getUTCTime().minusMinutes(min);
        List<User> users = userService.findAllByCreatedAtAfter(localDateTime);
        String msg = "Retrieved all users that created last in  (" + min + ") minutes (Size:" + users.size() + ")";
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(users, msg));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.isSelfOrAdmin(#id)")
    public DataResult<User> findById(@PathVariable long id) {
        return new SuccessDataResult<>(userService.findById(id), "User retrieved Successfully.");
    }

    @PutMapping()
    @PreAuthorize("@ownership.isSelfOrAdmin(#newUser.id)")
    public ResponseEntity<DataResult<JwtAuthResponse>> updateUser(@RequestBody User newUser) {
        JwtAuthResponse response = userProfileService.updateProfile(newUser);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(response, "User is updated"));
    }

    @DeleteMapping()
    @PreAuthorize("@ownership.isSelfOrAdminByUsername(#creds.username)")
    public ResponseEntity<?> deleteUser(@RequestBody LoginCredentials creds) {
        User user = userService.findByUsername(creds.getUsername());
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        accountDeletionService.deleteAccount(user);
        return ResponseEntity.ok().build();
    }
}
