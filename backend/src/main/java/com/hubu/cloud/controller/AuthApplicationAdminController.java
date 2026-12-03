package com.hubu.cloud.controller;

import java.time.LocalDateTime;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.entity.AuthApplication;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.AuthApplicationRepository;
import com.hubu.cloud.repository.UserRepository;

/**
 * 认证审核管理控制器
 */
@RestController
@RequestMapping("/admin/auth-applications")
public class AuthApplicationAdminController {

    private static final String SUCCESS_KEY = "success";
    private static final String MESSAGE_KEY = "message";

    @Autowired
    private AuthApplicationRepository authApplicationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取认证申请列表（分页）
     */
    @GetMapping("")
    public ResponseEntity<Page<AuthApplication>> getAuthApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type
    ) {
        try {
            // 处理前端传递的createTime字段名，转换为实体对应的字段名
            if ("createTime".equals(sortBy)) {
                sortBy = "createdAt";
            }
            
            Sort sort = Sort.by(sortDir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<AuthApplication> applications;
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                applications = authApplicationRepository.findByKeywordAndDeleted(keyword, 0, pageable);
            } else if (status != null && type != null) {
                applications = authApplicationRepository.findByStatusAndTypeAndDeleted(status, type, 0, pageable);
            } else if (status != null) {
                applications = authApplicationRepository.findByStatusAndDeleted(status, 0, pageable);
            } else if (type != null) {
                applications = authApplicationRepository.findByTypeAndDeleted(type, 0, pageable);
            } else {
                applications = authApplicationRepository.findByDeleted(0, pageable);
            }
            
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据ID获取认证申请详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuthApplication> getAuthApplication(@PathVariable Long id) {
        Optional<AuthApplication> application = authApplicationRepository.findById(id);
        return application.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 审核认证申请
     */
    @PostMapping("/{id}/review")
    public ResponseEntity<Map<String, Object>> reviewAuthApplication(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Optional<AuthApplication> optionalApplication = authApplicationRepository.findById(id);
            if (!optionalApplication.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            AuthApplication application = optionalApplication.get();
            Integer status = (Integer) request.get("status");
            String comment = (String) request.get("comment");
            
            application.setStatus(status);
            application.setReviewComment(comment);
            application.setReviewTime(LocalDateTime.now());
            
            authApplicationRepository.save(application);
            
            // 如果审核通过，更新用户的认证状态
            if (status == 1) {
                updateUserAuthStatus(application);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, status == 1 ? "审核通过" : "审核拒绝");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 批量审核认证申请
     */
    @PostMapping("/batch/review")
    public ResponseEntity<Map<String, Object>> batchReviewAuthApplications(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status");
            String comment = (String) request.get("comment");
            
            List<AuthApplication> applications = authApplicationRepository.findAllById(ids);
            for (AuthApplication application : applications) {
                application.setStatus(status);
                application.setReviewComment(comment);
                application.setReviewTime(LocalDateTime.now());
                
                // 如果批量审核通过，更新用户的认证状态
                if (status == 1) {
                    updateUserAuthStatus(application);
                }
            }
            authApplicationRepository.saveAll(applications);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "批量审核完成");
            response.put("count", applications.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取审核统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getReviewStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            long pending = authApplicationRepository.countByStatusAndDeleted(0, 0);
            long approved = authApplicationRepository.countByStatusAndDeleted(1, 0);
            long rejected = authApplicationRepository.countByStatusAndDeleted(2, 0);
            long total = authApplicationRepository.countByDeleted(0);
            
            stats.put("pending", pending);
            stats.put("approved", approved);
            stats.put("rejected", rejected);
            stats.put("total", total);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除认证申请（软删除）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAuthApplication(@PathVariable Long id) {
        try {
            Optional<AuthApplication> optionalApplication = authApplicationRepository.findById(id);
            if (!optionalApplication.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            AuthApplication application = optionalApplication.get();
            application.setDeleted(1);
            authApplicationRepository.save(application);
            
            Map<String, Object> response = new HashMap<>();
            response.put(SUCCESS_KEY, true);
            response.put(MESSAGE_KEY, "申请删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 更新用户认证状态
     */
    private void updateUserAuthStatus(AuthApplication application) {
        Optional<User> optionalUser = userRepository.findById(application.getUserId());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            // 根据认证类型更新对应的状态
            if ("student".equals(application.getType())) {
                user.setIsStudent(true);
                // 如果有学号和真实姓名等信息，也可以同步更新
                if (application.getStudentId() != null) {
                    user.setStudentId(application.getStudentId());
                }
                if (application.getRealName() != null) {
                    user.setRealName(application.getRealName());
                }
                if (application.getMajor() != null) {
                    user.setMajor(application.getMajor());
                }
                if (application.getGradeYear() != null) {
                    user.setGradeYear(application.getGradeYear());
                }
            } else if ("bluecard".equals(application.getType())) {
                user.setIsBlueCard(true);
                // 黑卡认证同样可以同步真实姓名等信息
                if (application.getRealName() != null) {
                    user.setRealName(application.getRealName());
                }
            }
            
            userRepository.save(user);
        }
    }
}
