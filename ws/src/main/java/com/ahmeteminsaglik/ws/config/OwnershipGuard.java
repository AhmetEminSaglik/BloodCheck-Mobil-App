package com.ahmeteminsaglik.ws.config;

import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Sahiplik (ownership) kurallari. Controller metotlarinda
 * {@code @PreAuthorize("@ownership.canAccessPatient(#id)")} seklinde kullanilir.
 * Kural saglanmazsa Spring Security 403 doner.
 */
@Component("ownership")
public class OwnershipGuard {
    private static final String ADMIN_AUTHORITY = "ROLE_" + EnumAuthority.ROLE_ADMIN.getName();
    private static final String DOCTOR_AUTHORITY = "ROLE_" + EnumAuthority.ROLE_DOCTOR.getName();

    private final UserService userService;
    private final PatientService patientService;

    public OwnershipGuard(UserService userService, PatientService patientService) {
        this.userService = userService;
        this.patientService = patientService;
    }

    /** Hedef hesap kullanicinin kendisi mi, ya da kullanici ADMIN mi? */
    public boolean isSelfOrAdmin(Long targetUserId) {
        Authentication auth = currentAuthentication();
        if (auth == null) {
            return false;
        }
        if (hasAuthority(auth, ADMIN_AUTHORITY)) {
            return true;
        }
        User currentUser = userService.findByUsername(auth.getName());
        return currentUser != null && targetUserId != null && Objects.equals(currentUser.getId(), targetUserId);
    }

    public boolean isSelfOrAdminByUsername(String targetUsername) {
        Authentication auth = currentAuthentication();
        if (auth == null) {
            return false;
        }
        return hasAuthority(auth, ADMIN_AUTHORITY) || (targetUsername != null && targetUsername.equals(auth.getName()));
    }

    /** Hasta verisine: hastanin kendisi, hastadan sorumlu doktor veya ADMIN erisebilir. */
    public boolean canAccessPatient(Long patientId) {
        Authentication auth = currentAuthentication();
        if (auth == null || patientId == null) {
            return false;
        }
        if (hasAuthority(auth, ADMIN_AUTHORITY)) {
            return true;
        }
        User currentUser = userService.findByUsername(auth.getName());
        if (currentUser == null) {
            return false;
        }
        if (Objects.equals(currentUser.getId(), patientId)) {
            return true;
        }
        if (!hasAuthority(auth, DOCTOR_AUTHORITY)) {
            return false;
        }
        Patient patient = patientService.findById(patientId);
        return patient != null && patient.getDoctorId() == currentUser.getId();
    }

    /** Doktor bilgisine: doktorun kendisi, o doktora bagli hasta veya ADMIN erisebilir. */
    public boolean canAccessDoctor(Long doctorId) {
        Authentication auth = currentAuthentication();
        if (auth == null || doctorId == null) {
            return false;
        }
        if (hasAuthority(auth, ADMIN_AUTHORITY)) {
            return true;
        }
        User currentUser = userService.findByUsername(auth.getName());
        if (currentUser == null) {
            return false;
        }
        if (Objects.equals(currentUser.getId(), doctorId)) {
            return true;
        }
        Patient patient = patientService.findById(currentUser.getId());
        return patient != null && patient.getDoctorId() == doctorId;
    }

    private Authentication currentAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth;
    }

    private boolean hasAuthority(Authentication auth, String authority) {
        for (GrantedAuthority granted : auth.getAuthorities()) {
            if (authority.equals(granted.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
