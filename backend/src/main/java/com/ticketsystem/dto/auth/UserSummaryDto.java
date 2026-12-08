package com.ticketsystem.dto.auth;

import com.ticketsystem.entity.Role;
import com.ticketsystem.entity.User;

/**
 * Lightweight user summary for nesting inside ticket and message responses.
 * Avoids exposing sensitive data like hashed passwords.
 */
public class UserSummaryDto {

    private Long id;
    private String name;
    private String email;
    private Role role;

    public UserSummaryDto() {
    }

    public UserSummaryDto(Long id, String name, String email, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public static UserSummaryDto fromEntity(User user) {
        if (user == null) return null;
        return new UserSummaryDto(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
