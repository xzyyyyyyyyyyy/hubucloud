package com.hubu.cloud.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.UserRepository;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/admin")
public class UserAdminController {
    
    private static final String SUCCESS_KEY = "success";
    private static final String MESSAGE_KEY = "message";

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isStudent,
            @RequestParam(required = false) Boolean isBlueCard,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer permissionStatus
    ) {
        try {
            // 处理前端传递的createTime字段名，转换为实体对应的字段名
            if ("createTime".equals(sortBy)) {
                sortBy = "createdAt";
            }
            
            Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<User> users;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                users = userRepository.findByKeywordAndDeleted(keyword, 0, pageable);
            } else if (status != null) {
                users = userRepository.findByStatusAndDeleted(status, 0, pageable);
            } else if (isStudent != null) {
                users = userRepository.findByIsStudentAndDeleted(isStudent, 0, pageable);
            } else if (isBlueCard != null) {
                users = userRepository.findByIsBlueCardAndDeleted(isBlueCard, 0, pageable);
            } else if (permissionStatus != null) {
                users = userRepository.findByPermissionStatusAndDeleted(permissionStatus, 0, pageable);
            } else {
                // 显示所有未删除的用户，不论状态
                users = userRepository.findByDeleted(0, pageable);
            }
            
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 创建新用户
     */
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            // 检查用户名是否已存在
            if (userRepository.existsByUsernameAndDeleted(user.getUsername(), 0)) {
                return ResponseEntity.badRequest().build();
            }
            
            // 检查邮箱是否已存在
            if (userRepository.existsByEmailAndDeleted(user.getEmail(), 0)) {
                return ResponseEntity.badRequest().build();
            }
            
            // 加密密码
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            } else {
                // 如果没有提供密码，设置默认密码
                user.setPassword(passwordEncoder.encode("123456"));
            }
            
            // 设置默认值
            if (user.getStatus() == null) {
                user.setStatus(1);
            }
            if (user.getPermissionStatus() == null) {
                user.setPermissionStatus(0);
            }
            if (user.getIsStudent() == null) {
                user.setIsStudent(false);
            }
            if (user.getIsBlueCard() == null) {
                user.setIsBlueCard(false);
            }
            
            User savedUser = userRepository.save(user);
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            Optional<User> optionalUser = userRepository.findById(id);
            if (!optionalUser.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = optionalUser.get();
            
            // 更新用户信息
            user.setNickname(userDetails.getNickname());
            user.setEmail(userDetails.getEmail());
            user.setStudentId(userDetails.getStudentId());
            user.setMajor(userDetails.getMajor());
            user.setGradeYear(userDetails.getGradeYear());
            user.setIsStudent(userDetails.getIsStudent());
            user.setIsBlueCard(userDetails.getIsBlueCard());
            user.setPermissionStatus(userDetails.getPermissionStatus());
            user.setStatus(userDetails.getStatus());
            
            User updatedUser = userRepository.save(user);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/users/{id}/status")
    public ResponseEntity<Map<String, Object>> updateUserStatus(
            @PathVariable Long id, 
            @RequestBody Map<String, Integer> request) {
        try {
            Optional<User> optionalUser = userRepository.findById(id);
            if (!optionalUser.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = optionalUser.get();
            user.setStatus(request.get("status"));
            userRepository.save(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "状态更新成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 批量更新用户状态
     */
    @PutMapping("/users/batch/status")
    public ResponseEntity<Map<String, Object>> batchUpdateUserStatus(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status");
            
            List<User> users = userRepository.findAllById(ids);
            for (User user : users) {
                user.setStatus(status);
            }
            userRepository.saveAll(users);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "批量更新成功");
            response.put("count", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            
            userRepository.deleteById(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "用户删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取用户统计信息
     */
    @GetMapping("/users/statistics")
    public ResponseEntity<Map<String, Object>> getUserStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            long totalUsers = userRepository.count();
            long totalStudents = userRepository.countByIsStudentAndDeleted(true, 0);
            long totalBlueCardUsers = userRepository.countByIsBlueCardAndDeleted(true, 0);
            
            stats.put("totalUsers", totalUsers);
            stats.put("totalStudents", totalStudents);
            stats.put("totalBlueCardUsers", totalBlueCardUsers);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
