package tn.esprit.etudiant.userservice.service.Impl;

import lombok.AllArgsConstructor;
import tn.esprit.etudiant.userservice.dto.UpdateUserRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;
import tn.esprit.etudiant.userservice.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.etudiant.userservice.entities.User;
import tn.esprit.etudiant.userservice.repository.UserRepository;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();

        if (!user.getEmail().equals(email)
                && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (!user.getUsername().equals(username)
                && userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        user.setUsername(username);
        user.setEmail(email);

        return mapToResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        userRepository.delete(user);
    }

    @Override
    public UserResponse updateUserStatus(Long id, Boolean enabled) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        user.setEnabled(enabled);

        return mapToResponse(userRepository.save(user));
    }

    private UserResponse mapToResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
}