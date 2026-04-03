package com.zorvyn.finance.service;

import com.zorvyn.finance.dto.UserDto;
import com.zorvyn.finance.exception.AppException;
import com.zorvyn.finance.model.User;
import com.zorvyn.finance.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto.UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserDto.UserResponse getUserById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public UserDto.UserResponse updateRole(Long id, UserDto.UpdateRoleRequest request) {
        User user = findOrThrow(id);
        user.setRole(request.getRole());
        return toResponse(userRepository.save(user));
    }

    public UserDto.UserResponse updateStatus(Long id, UserDto.UpdateStatusRequest request) {
        User user = findOrThrow(id);
        user.setStatus(request.getStatus());
        return toResponse(userRepository.save(user));
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AppException("User not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    public UserDto.UserResponse toResponse(User user) {
        return new UserDto.UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getCreatedAt()
        );
    }
}
