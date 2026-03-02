package com.example.dataservice.controller;

import com.example.dataservice.model.User;
import com.example.dataservice.model.dto.PasswordChangeRequest;
import com.example.dataservice.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {  
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public User getUser(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public User createUser(@RequestBody Map<String, Object> payload) {
        String username = (String) payload.get("username");
        String password = (String) payload.get("password");
        Boolean enabled = (Boolean) payload.getOrDefault("enabled", true);
        List<Long> roleIds = (List<Long>) payload.get("roleIds");
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEnabled(enabled);
        return userService.createUser(user, roleIds);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public User updateUser(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        String username = (String) payload.get("username");
        Boolean enabled = (Boolean) payload.getOrDefault("enabled", true);
        List<Long> roleIds = (List<Long>) payload.get("roleIds");
        User user = new User();
        user.setUsername(username);
        user.setEnabled(enabled);
        return userService.updateUser(id, user, roleIds);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public void changePassword(@PathVariable Long id, @RequestBody PasswordChangeRequest request) {
        userService.changePassword(id, request);
    }

    @GetMapping("/permissions")
    @PreAuthorize("isAuthenticated()")  // 允许所有已认证用户
    public Map<String, List<String>> getUserTablePermissions() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.getUserPermissions(username);
    }
}
