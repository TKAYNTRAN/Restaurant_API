package com.tkayn.restaurant.dto.auth;

import com.tkayn.restaurant.enums.Role;
import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private Role role;

    public AuthResponse(String token, Long userId, String username, String fullName, String email, Role role) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }
}
