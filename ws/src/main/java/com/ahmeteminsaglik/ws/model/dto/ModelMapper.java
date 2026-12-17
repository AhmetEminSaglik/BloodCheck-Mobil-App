package com.ahmeteminsaglik.ws.model.dto;

import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;

public class ModelMapper {
    public static UserDto convertToUserDto(User user) {
        return new UserDto(user);
    }

    public static PatientDto convertToPatientDto(User user) {
        return new PatientDto((Patient) user);
    }

    public static DoctorDto convertToDoctorDto(User user) {
        return new DoctorDto((Doctor) user);
    }

    /** Kullanicinin rolune gore uygun DTO'yu dondurur. */
    public static UserDto convertByRole(User user) {
        if (user instanceof Patient && user.getRoleId() == EnumAuthority.ROLE_PATIENT.getId()) {
            return convertToPatientDto(user);
        }
        if (user instanceof Doctor && user.getRoleId() == EnumAuthority.ROLE_DOCTOR.getId()) {
            return convertToDoctorDto(user);
        }
        return convertToUserDto(user);
    }
}
