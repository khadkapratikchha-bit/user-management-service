package com.usermanagementservice.service;

import com.usermanagementservice.dto.UserRequestDTO;
import com.usermanagementservice.dto.UserResponseDTO;
import com.usermanagementservice.entity.User;
import com.usermanagementservice.exception.UserNotFoundException;
import com.usermanagementservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRequestDTO userRequest;
    private User user;

    @BeforeEach
    void setUp() {
        userRequest = new UserRequestDTO();
        userRequest.setName("John Doe");
        userRequest.setEmail("john@example.com");
        user = new UserWithId("John Doe", "john@example.com", 1L);
    }

    private static class UserWithId extends User {
        public UserWithId(String name, String email, Long id) {
            super(name, email);
            setId(id);
        }

        public void setId(Long id) {
            try {
                java.lang.reflect.Field idField = User.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(this, id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    void getAllUsers_ShouldReturnListOfUsers() {
        User user2 = new UserWithId("Jane Doe", "jane@example.com", 2L);
        when(userRepository.findAll()).thenReturn(Arrays.asList(user, user2));

        List<UserResponseDTO> result = userService.getAllUsers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).getName()).isEqualTo("John Doe");
        assertThat(result.get(0).getEmail()).isEqualTo("john@example.com");
        assertThat(result.get(1).getId()).isEqualTo(2L);
        assertThat(result.get(1).getName()).isEqualTo("Jane Doe");
        assertThat(result.get(1).getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    void createUser_WithValidRequest_ShouldReturnCreatedUser() {
        User expectedSavedUser = new UserWithId("John Doe", "john@example.com", 1L);
        when(userRepository.save(any(User.class))).thenReturn(expectedSavedUser);

        UserResponseDTO result = userService.createUser(userRequest);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUser_WithExistingId_ShouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserResponseDTO result = userService.getUser(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        verify(userRepository).findById(1L);
    }

    @Test
    void getUser_WithNonExistingId_ShouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User with id 99 not found");
    }

    @Test
    void updateEmail_WithExistingId_ShouldReturnUpdatedUser() {
        User existingUser = new UserWithId("John Doe", "john@example.com", 1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        
        UserRequestDTO updateRequest = new UserRequestDTO();
        updateRequest.setName("John Doe");
        updateRequest.setEmail("john.new@example.com");
        
        User updatedUser = new UserWithId("John Doe", "john.new@example.com", 1L);
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        UserResponseDTO result = userService.updateEmail(1L, updateRequest);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.new@example.com");
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateEmail_WithNonExistingId_ShouldThrowException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        UserRequestDTO updateRequest = new UserRequestDTO();
        updateRequest.setEmail("john.new@example.com");
        assertThatThrownBy(() -> userService.updateEmail(99L, updateRequest))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User with id 99 not found");
    }

    @Test
    void deleteUser_WithExistingId_ShouldDeleteSuccessfully() {
        when(userRepository.existsById(1L)).thenReturn(true);
        userService.deleteUser(1L);
        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_WithNonExistingId_ShouldThrowException() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> userService.deleteUser(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User with id 99 not found");
        verify(userRepository).existsById(99L);
    }
}