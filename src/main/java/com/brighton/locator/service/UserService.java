package com.brighton.locator.service;

import com.brighton.locator.dto.RegisterForm;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Area;
import com.brighton.locator.model.Role;
import com.brighton.locator.repository.AreaRepository;
import com.brighton.locator.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository users;
    private final AreaRepository areas;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, AreaRepository areas, PasswordEncoder encoder) {
        this.users = users;
        this.areas = areas;
        this.encoder = encoder;
    }

    public boolean usernameTaken(String username) { return users.existsByUsername(username); }

    public boolean emailTaken(String email) { return users.existsByEmail(email); }

    @Transactional(readOnly = true)
    public List<Area> findAreas() { return areas.findAll(Sort.by("name")); }

    @Transactional(readOnly = true)
    public AppUser getByUsername(String username) {
        return users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public AppUser register(RegisterForm f) {
        Role role = f.getAccountRole() == Role.VOLUNTEER ? Role.VOLUNTEER : Role.RESIDENT;
        Area area = null;
        if (role == Role.VOLUNTEER) {
            if (f.getAreaId() == null) throw new IllegalArgumentException("Choose your area");
            area = areas.findById(f.getAreaId()).orElseThrow(() -> new IllegalArgumentException("Area not found"));
        }
        AppUser u = new AppUser();
        u.setFullName(f.getFullName().trim());
        u.setUsername(f.getUsername().trim());
        u.setEmail(f.getEmail().trim().toLowerCase());
        u.setPassword(encoder.encode(f.getPassword()));
        u.setRole(role);
        u.setArea(area);
        u.setApproved(role == Role.RESIDENT);
        return users.save(u);
    }

    /** Generates a 30-minute reset token if the email exists. Returns the token or empty if not found. */
    @Transactional
    public Optional<String> createPasswordResetToken(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Please enter your registered email address.");
        }
        Optional<AppUser> userOpt = users.findByEmail(email.trim().toLowerCase());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        AppUser user = userOpt.get();
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        users.save(user);
        return Optional.of(token);
    }

    /** Verifies whether a password reset token exists and has not expired. */
    @Transactional(readOnly = true)
    public boolean isResetTokenValid(String token) {
        if (token == null || token.isBlank()) return false;
        return users.findByResetToken(token)
                .map(u -> u.getResetTokenExpiry() != null && u.getResetTokenExpiry().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    /** Validates token and password rules, then updates the user's password and invalidates the token. */
    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Invalid password reset link.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        AppUser user = users.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("This password reset link is invalid or has already been used."));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("This password reset link has expired. Please request a new one.");
        }

        user.setPassword(encoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        users.save(user);
    }

    public List<AppUser> findAll() { return users.findAllByOrderByCreatedAtDesc(); }

    @Transactional
    public boolean toggleApproval(Long id, String currentUsername) {
        AppUser u = users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (u.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("You cannot change your own account status");
        }
        u.setApproved(!u.isApproved());
        return users.save(u).isApproved();
    }

    @Transactional
    public void assignArea(Long userId, Long areaId) {
        AppUser u = users.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (u.getRole() != Role.VOLUNTEER) {
            throw new IllegalArgumentException("Only volunteers have an assigned area");
        }
        Area area = areas.findById(areaId).orElseThrow(() -> new IllegalArgumentException("Area not found"));
        u.setArea(area);
        users.save(u);
    }
}
