package com.simplebank.demo.Service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.simplebank.demo.DTO.request.CreateUserRequest;
import com.simplebank.demo.DTO.response.AccountResponse;
import com.simplebank.demo.DTO.response.UserResponse;
import com.simplebank.demo.Entity.AccountStatus;
import com.simplebank.demo.Entity.Role;
import com.simplebank.demo.Entity.User;
import com.simplebank.demo.Repository.AccountRepository;
import com.simplebank.demo.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        userRepository.findByEmail(request.getEmail())
                .ifPresent(user -> {
                    throw new IllegalArgumentException("User with this email already exists");
                });

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() == null ? Role.USER : request.getRole());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void approveUser(Long userId) {
        User user = getUser(userId);
        user.setRole(Role.USER);
    }

    @Transactional
    public void makeAdmin(Long userId) {
        User user = getUser(userId);
        user.setRole(Role.ADMIN);
    }

    @Transactional
    public void blockUser(Long userId) {
        User user = getUser(userId);
        user.setRole(Role.BLOCKED);
    }

    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User not found");
        }
        userRepository.deleteById(userId);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getPendingAccounts() {
        return accountRepository.findByAccountStatus(AccountStatus.PENDING)
                .orElse(List.of())
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }
}
