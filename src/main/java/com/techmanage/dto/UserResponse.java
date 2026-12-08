package com.techmanage.dto;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import java.time.LocalDate;

/** Public HTTP representation independent of persistence fields. */
public record UserResponse(Long id, String fullName, String email, String phone,
                           LocalDate birthDate, UserType userType) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getPhone(), user.getBirthDate(), user.getUserType());
    }
}
