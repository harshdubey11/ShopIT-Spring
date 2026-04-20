package com.shopit.service;

import com.shopit.dto.*;
import com.shopit.model.User;
import com.shopit.repository.UserRepository;
import com.shopit.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;

    @Value("${app.frontend.url:https://shopit-dun.vercel.app}")
    private String frontendUrl;

    public AuthResponse signup(SignupRequest request)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        byte[] salt = passwordService.generateSalt();
        String hashedPassword = passwordService.hashPassword(request.getPassword(), salt);

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(hashedPassword);
        user.setSalt(passwordService.encodeSalt(salt));
        user.setName(request.getName());
        user.setRole("user");

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getId(), saved.getRole());
        return new AuthResponse(saved.getId(), saved.getRole(), token);
    }

    public AuthResponse login(String email, String rawPassword)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        boolean valid = passwordService.verifyPassword(rawPassword, user.getPassword(), user.getSalt());
        if (!valid) throw new RuntimeException("Invalid credentials");

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        return new AuthResponse(user.getId(), user.getRole(), token);
    }

    public void resetPasswordRequest(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString().replace("-", "") +
                       UUID.randomUUID().toString().replace("-", "");
        user.setResetPasswordToken(token);
        userRepository.save(user);

        String resetLink = frontendUrl + "/reset-password?token=" + token + "&email=" + email;
        String html = "<p>Click <a href='" + resetLink + "'>here</a> to Reset Password</p>";
        emailService.sendMail(email, "reset password for Shop-It", html);
    }

    public void resetPassword(ResetPasswordRequest request)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        User user = userRepository
                .findByEmailAndResetPasswordToken(request.getEmail(), request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid token or email"));

        byte[] salt = passwordService.generateSalt();
        String hashed = passwordService.hashPassword(request.getPassword(), salt);
        user.setPassword(hashed);
        user.setSalt(passwordService.encodeSalt(salt));
        user.setResetPasswordToken("");
        userRepository.save(user);

        emailService.sendMail(request.getEmail(),
                "Password successfully reset for Shop-IT",
                "<p>Password was changed.</p>");
    }
}
