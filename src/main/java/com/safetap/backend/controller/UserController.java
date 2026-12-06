package com.safetap.backend.controller;

import com.safetap.backend.dto.UserResponse;
import com.safetap.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Used by the app to refresh the balance. */
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(u -> new UserResponse(u.getId(), u.getName(), u.getPhone(), u.getBalance()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
