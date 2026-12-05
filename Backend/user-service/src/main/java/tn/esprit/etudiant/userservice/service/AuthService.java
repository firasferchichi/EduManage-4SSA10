package tn.esprit.etudiant.userservice.service;

import tn.esprit.etudiant.userservice.dto.AuthResponse;
import tn.esprit.etudiant.userservice.dto.LoginRequest;
import tn.esprit.etudiant.userservice.dto.RegisterRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
