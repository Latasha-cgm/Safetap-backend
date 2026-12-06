package com.safetap.backend.controller;

import com.safetap.backend.dto.LoginRequest;
import com.safetap.backend.dto.UserResponse;
import com.safetap.backend.model.User;
import com.safetap.backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Simulated login: the PIN is not checked. First login binds the trusted device. */
    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByPhone(request.phone())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No account for that phone number"));

        boolean hasDevice = request.deviceId() != null && !request.deviceId().isBlank();
        if (user.getTrustedDeviceId() == null && hasDevice) {
            user.setTrustedDeviceId(request.deviceId());
            user = userRepository.save(user);
        }
        return new UserResponse(user.getId(), user.getName(), user.getPhone(), user.getBalance());
    }
}
