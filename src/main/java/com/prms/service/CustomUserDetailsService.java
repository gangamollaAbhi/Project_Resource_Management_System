package com.prms.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.prms.entity.User;
import com.prms.repository.UserRepository;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login)
            throws UsernameNotFoundException {

        User user =
                userRepository
                        .findByEmailOrUsername(login, login)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "User not found"));

        System.out.println("USER FOUND = " + user.getUsername());
        System.out.println("ROLE = " + user.getRole());
        System.out.println("PASSWORD FROM DB = " + user.getPassword());
        
        System.out.println("LOGIN INPUT = " + login);
        System.out.println("USER FOUND = " + user.getUsername());
        System.out.println("ROLE = " + user.getRole());

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}