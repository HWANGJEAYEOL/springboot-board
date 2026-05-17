package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.User;
import com.example.demo.dto.UserResponseDTO;

@Component
public class UserMapper {

    public UserResponseDTO toDto(User user) {
        return new UserResponseDTO(user);
    }
}
