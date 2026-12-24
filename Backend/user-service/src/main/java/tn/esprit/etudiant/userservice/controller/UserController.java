package tn.esprit.etudiant.userservice.controller;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.esprit.etudiant.userservice.dto.RegisterRequest;
import tn.esprit.etudiant.userservice.dto.UpdateUserRequest;
import tn.esprit.etudiant.userservice.dto.UserResponse;
import tn.esprit.etudiant.userservice.security.Roles;
import tn.esprit.etudiant.userservice.service.UserService;

@SecurityRequirement(name = "keycloak")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize(Roles.ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @GetMapping("/me")
    @PreAuthorize(Roles.TOUS)
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getCurrentUser(jwt);
    }

    @GetMapping
    @PreAuthorize(Roles.ADMIN)
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isOwner(#p0, authentication)")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurity.isOwner(#p0, authentication)")
    public UserResponse updateUser(@PathVariable Long id,
                                   @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(Roles.ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize(Roles.ADMIN)
    public UserResponse updateUserStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        return userService.updateUserStatus(id, enabled);
    }

    @GetMapping("/{id}/keycloak-id")
    @PreAuthorize(Roles.TOUS)
    public Map<String, String> keycloakId(@PathVariable Long id) {
        return Map.of("keycloakId", userService.getUserById(id).keycloakId());
    }
}