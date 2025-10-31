package com.usermanagementservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.usermanagementservice.dto.UserRequestDTO;
import com.usermanagementservice.dto.UserResponseDTO;
import com.usermanagementservice.exception.UserNotFoundException;
import com.usermanagementservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @org.springframework.boot.test.mock.mockito.MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserRequestDTO userRequest;
    private UserResponseDTO userResponse;
    private static final String BASE_URL = "/users/api/v1";

    @BeforeEach
    void setUp() {
        userRequest = new UserRequestDTO();
        userRequest.setName("John Doe");
        userRequest.setEmail("john@example.com");
        userResponse = new UserResponseDTO(1L, "John Doe", "john@example.com");
    }

    @Test
    void createNewUser_WithValidRequest_ShouldReturnCreatedStatus() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(userResponse);

        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
        verify(userService).createUser(any(UserRequestDTO.class));
    }

    @Test
    void getUserById_WithExistingId_ShouldReturnUser() throws Exception {
        when(userService.getUser(1L)).thenReturn(userResponse);
        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(userService).getUser(1L);
    }

    @Test
    void getUserById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        when(userService.getUser(99L)).thenThrow(new UserNotFoundException("User with id 99 not found"));

        mockMvc.perform(get(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
        verify(userService).getUser(99L);
    }

    @Test
    void updateEmail_WithValidRequest_ShouldReturnUpdatedUser() throws Exception {
        UserRequestDTO updateRequest = new UserRequestDTO();
        updateRequest.setName("John Doe");
        updateRequest.setEmail("john.new@example.com");
        UserResponseDTO updatedResponse = new UserResponseDTO(1L, "John Doe", "john.new@example.com");

        when(userService.updateEmail(eq(1L), any(UserRequestDTO.class))).thenReturn(updatedResponse);

        mockMvc.perform(put(BASE_URL + "/1/email")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("john.new@example.com"));

        verify(userService).updateEmail(eq(1L), any(UserRequestDTO.class));
    }

    @Test
    void deleteUser_WithExistingId_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
    void deleteUser_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        doThrow(new UserNotFoundException("User with id 99 not found"))
                .when(userService).deleteUser(99L);
        mockMvc.perform(delete(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
        verify(userService).deleteUser(99L);
    }
}