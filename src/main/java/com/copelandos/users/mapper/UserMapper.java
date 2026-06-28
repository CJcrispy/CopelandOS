package com.copelandos.users.mapper;

import com.copelandos.users.dto.UserResponse;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .toList();

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.isEnabled(),
                user.isMustChangePassword(),
                roles,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
