package com.example.demo.dto;

import com.example.demo.User;
import lombok.Getter;

@Getter
public class UserResponseDTO {
	private Long id;
    private String name;
    private String email;
    private String role;

    public UserResponseDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole();
    }
}
