package tn.esprit.etudiant.userservice.service;

import tn.esprit.etudiant.userservice.dto.RegisterRequest;
import tn.esprit.etudiant.userservice.dto.UpdateUserRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;

import java.util.List;

public interface UserService {

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);

    UserResponse updateUserStatus(Long id, Boolean enabled);

    UserResponse register(RegisterRequest request);

    UserResponse getCurrentUser(org.springframework.security.oauth2.jwt.Jwt jwt);
}
