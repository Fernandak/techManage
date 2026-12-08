package com.techmanage.dto;

import com.techmanage.entity.User;
import org.springframework.data.domain.Page;
import java.util.List;

public record UserPageResponse(List<UserResponse> content, int page, int size,
                               long totalElements, int totalPages) {
    public static UserPageResponse from(Page<User> source) {
        return new UserPageResponse(source.getContent().stream().map(UserResponse::from).toList(),
                source.getNumber(), source.getSize(), source.getTotalElements(), source.getTotalPages());
    }
}
