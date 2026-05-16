package com.simplebank.demo.Controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.simplebank.demo.DTO.request.CreateUserRequest;
import com.simplebank.demo.DTO.response.AccountResponse;
import com.simplebank.demo.DTO.response.UserResponse;
import com.simplebank.demo.Service.AdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @PostMapping("/users")
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return adminService.createUser(request);
    }

    @PostMapping("/users/{id}/approve")
    public void approve(@PathVariable Long id) {
        adminService.approveUser(id);
    }

    @PostMapping("/users/{id}/make-admin")
    public void makeAdmin(@PathVariable Long id) {
        adminService.makeAdmin(id);
    }

    @PostMapping("/users/{id}/block")
    public void block(@PathVariable Long id) {
        adminService.blockUser(id);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
    }

    @GetMapping("/accounts/pending")
    public List<AccountResponse> getPendingAccounts() {
        return adminService.getPendingAccounts();
    }

    @GetMapping("/users/get-panding")
    public List<AccountResponse> getPandingAlias() {
        return adminService.getPendingAccounts();
    }
}
