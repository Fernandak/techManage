package com.techmanage.dto;

import com.techmanage.entity.User;
import com.techmanage.entity.UserType;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.util.List;

public record UserPageResponse(List<UserItem> content, int page, int size, long totalElements, int totalPages) {
    public static UserPageResponse from(Page<User> source) {
        return new UserPageResponse(source.getContent().stream().map(UserItem::from).toList(),
                source.getNumber(), source.getSize(), source.getTotalElements(), source.getTotalPages());
    }

    public record UserItem(Long id, String fullName, String email, String phone, LocalDate birthDate, UserType userType) {
        static UserItem from(User user) {
            return new UserItem(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(),
                    user.getBirthDate(), user.getUserType());
        }
    }
}
