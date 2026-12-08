package com.techmanage.dto;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

/** Explicit writable fields; a legacy body ID is accepted but never trusted. */
public record UserRequest(
        Long id,
        @NotBlank(message = "Nome completo é obrigatório") String fullName,
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email precisa ser valido") String email,
        @NotBlank(message = "Telefone é obrigatório")
        @Pattern(regexp = "^\\+\\d{2}\\s\\d{2}\\s\\d{5}-\\d{4}$",
                message = "Formato de telefone valido. ex: +55 11 99999-9999") String phone,
        @NotNull(message = "Data de nascimento é obrigatório") LocalDate birthDate,
        @NotNull(message = "Tipo de usuario é obrigatório") UserType userType) {

    public User toEntity() {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setBirthDate(birthDate);
        user.setUserType(userType);
        return user;
    }
}
