package com.usermanagementservice.service;

import com.usermanagementservice.dto.UserRequestDTO;
import com.usermanagementservice.dto.UserResponseDTO;
import com.usermanagementservice.entity.User;
import com.usermanagementservice.exception.UserNotFoundException;
import com.usermanagementservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private static final String USER_NOT_FOUND_MSG = "User with id %d not found";

    public UserServiceImpl(UserRepository repo) {
        this.userRepository = repo;
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponseDTO(user.getId(), user.getName(), user.getEmail()))
                .toList();
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        User saved = userRepository.save(new User(request.getName(), request.getEmail()));
        return new UserResponseDTO(saved.getId(), saved.getName(), saved.getEmail());
    }

    @Override
    public UserResponseDTO getUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND_MSG, id)));
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
    }

    @Override
    public UserResponseDTO updateEmail(Long id, UserRequestDTO request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND_MSG, id)));
        user.setEmail(request.getEmail());
        User updated = userRepository.save(user);
        return new UserResponseDTO(updated.getId(), updated.getName(), updated.getEmail());
    }

    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id))
            throw new UserNotFoundException(String.format(USER_NOT_FOUND_MSG, id));
        userRepository.deleteById(id);
    }
}
