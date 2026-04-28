package com.esmt.researchplatform.service;

import com.esmt.researchplatform.dto.CreateUserRequest;
import com.esmt.researchplatform.dto.UserDTO;
import com.esmt.researchplatform.model.Role;
import com.esmt.researchplatform.model.User;
import com.esmt.researchplatform.repository.RoleRepository;
import com.esmt.researchplatform.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository  = userRepository;
        this.roleRepository  = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream().map(this::toDTO).toList();
    }

    public UserDTO getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    public UserDTO createUser(CreateUserRequest req) {
        if (userRepository.existsByUsername(req.username()))
            throw new RuntimeException("Ce nom d'utilisateur existe déjà");

        Role role = roleRepository.findByName(req.roleName())
                .orElseThrow(() -> new RuntimeException(
                        "Rôle introuvable : " + req.roleName()));

        User user = User.builder()
                .username(req.username())
                .password(passwordEncoder.encode(req.password()))
                .email(req.email())
                .fullName(req.fullName())
                .role(role)
                .build();

        return toDTO(userRepository.save(user));
    }

    public UserDTO updateRole(Long id, String roleName) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle introuvable"));
        user.setRole(role);
        return toDTO(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public UserDTO toDTO(User u) {
        return new UserDTO(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getRole() != null ? u.getRole().getName() : null
        );
    }
}