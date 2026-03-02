package com.example.dataservice.service;

import com.example.dataservice.model.Role;
import com.example.dataservice.model.TablePermission;
import com.example.dataservice.model.User;
import com.example.dataservice.model.dto.PasswordChangeRequest;
import com.example.dataservice.repository.RoleRepository;
import com.example.dataservice.repository.TablePermissionRepository; 
import com.example.dataservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TablePermissionRepository tablePermissionRepository; 
    private final PasswordEncoder passwordEncoder;

    // 构造函数
    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       TablePermissionRepository tablePermissionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tablePermissionRepository = tablePermissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 原有方法保持不变
    public List<User> findAll() { return userRepository.findAll(); }
    public User findById(Long id) { return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found")); }

    @Transactional
    public User createUser(User user, List<Long> roleIds) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setEnabled(true);
        Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
        user.setRoles(roles);
        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, User userDetails, List<Long> roleIds) {
        User user = findById(id);
        user.setUsername(userDetails.getUsername());
        user.setEnabled(userDetails.getEnabled());
        Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
        user.setRoles(roles);
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) { userRepository.deleteById(id); }

    @Transactional
    public void changePassword(Long id, PasswordChangeRequest request) {
        User user = findById(id);
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // 新增：获取当前用户的表权限
    public Map<String, List<String>> getUserPermissions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN"));
        Map<String, List<String>> result = new HashMap<>();
        if (isAdmin) {
            result.put("__isAdmin", List.of("true"));
            return result;
        }
        List<TablePermission> permissions = tablePermissionRepository.findByUserId(user.getId());
        for (TablePermission tp : permissions) {
            String tableName = tp.getTable().getTableName();
            result.computeIfAbsent(tableName, k -> new ArrayList<>()).add(tp.getId().getPermission());
        }
        return result;
    }
}
