package com.shopit.service;

import com.shopit.dto.UserResponse;
import com.shopit.model.User;
import com.shopit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getProfilePicture(),
                user.getAddresses()
        );
    }

    public User updateUser(String id, Map<String, Object> updates) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (updates.containsKey("name"))           user.setName((String) updates.get("name"));
        if (updates.containsKey("profilePicture")) user.setProfilePicture((String) updates.get("profilePicture"));
        if (updates.containsKey("addresses"))      user.setAddresses((java.util.List) updates.get("addresses"));
        return userRepository.save(user);
    }
}
