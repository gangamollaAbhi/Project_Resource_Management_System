package com.prms.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.prms.dto.RegisterRequest;
import com.prms.entity.User;
import com.prms.enums.Role;
import com.prms.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerAdmin(RegisterRequest request) {

        System.out.println("REGISTER CALLED");
        System.out.println(request.getUsername());
        System.out.println(request.getEmail());

        User user = new User();

        user.setFullName(request.getFullName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(Role.ADMIN);
        user.setStatus("ACTIVE");

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        userRepository.save(user);

        System.out.println("USER SAVED");
    }
}