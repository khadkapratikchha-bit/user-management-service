package com.usermanagementservice.service;

import com.usermanagementservice.dto.UserRequestDTO;
import com.usermanagementservice.dto.UserResponseDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO getUser(Long id);

    UserResponseDTO updateEmail(Long id, UserRequestDTO request);

    void deleteUser(Long id);

    List<UserResponseDTO> getAllUsers();
}
