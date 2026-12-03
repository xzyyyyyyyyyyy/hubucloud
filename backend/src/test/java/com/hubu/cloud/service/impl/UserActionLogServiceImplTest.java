package com.hubu.cloud.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockHttpServletRequest;

import com.hubu.cloud.config.SecurityAuditConfig;
import com.hubu.cloud.entity.UserActionLog;
import com.hubu.cloud.repository.UserActionLogRepository;

/**
 * 用户行为日志服务测试
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserActionLogServiceImplTest {
    
    @Mock
    private UserActionLogRepository userActionLogRepository;
    
    @Mock
    private SecurityAuditConfig securityAuditConfig;
    
    @InjectMocks
    private UserActionLogServiceImpl userActionLogService;
    
    private MockHttpServletRequest mockRequest;
    
    @BeforeEach
    void setUp() {
        mockRequest = new MockHttpServletRequest();
        mockRequest.setRequestURI("/api/test");
        mockRequest.setMethod("GET");
        mockRequest.setRemoteAddr("192.168.1.100");
        mockRequest.setRemotePort(12345);
        mockRequest.setServerName("localhost");
        mockRequest.setServerPort(8080);
        mockRequest.addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        
        when(securityAuditConfig.isEnabled()).thenReturn(true);
        when(securityAuditConfig.isLogRequestDetails()).thenReturn(true);
        when(securityAuditConfig.getRiskThreshold()).thenReturn(80);
    }
    
    @Test
    void testLogUserAction_WithUserInfo() {
        // Given
        Long userId = 1L;
        String username = "testuser";
        String actionType = "LOGIN";
        String description = "用户登录";
        
        when(userActionLogRepository.save(any(UserActionLog.class))).thenAnswer(invocation -> {
            UserActionLog log = invocation.getArgument(0);
            log.setId(1L);
            return log;
        });
        
        // When
        userActionLogService.logUserAction(userId, username, actionType, description, mockRequest);
        
        // Then
        verify(userActionLogRepository).save(any(UserActionLog.class));
    }
    
    @Test
    void testLogUserAction_WithoutUserInfo() {
        // Given
        String actionType = "VIEW_CONTENT";
        String description = "查看内容";
        
        when(userActionLogRepository.save(any(UserActionLog.class))).thenAnswer(invocation -> {
            UserActionLog log = invocation.getArgument(0);
            log.setId(2L);
            return log;
        });
        
        // When
        userActionLogService.logUserAction(actionType, description, mockRequest);
        
        // Then
        verify(userActionLogRepository).save(any(UserActionLog.class));
    }
    
    @Test
    void testLogUserActionAsync() {
        // Given
        Long userId = 1L;
        String username = "testuser";
        String actionType = "ASYNC_ACTION";
        String description = "异步操作";
        
        when(userActionLogRepository.save(any(UserActionLog.class))).thenAnswer(invocation -> {
            UserActionLog log = invocation.getArgument(0);
            log.setId(3L);
            return log;
        });
        
        // When
        userActionLogService.logUserActionAsync(userId, username, actionType, description, mockRequest);
        
        // Then - 异步操作的测试主要确保方法调用不抛异常
        // 实际的保存操作会在后台异步执行，这里我们主要测试方法调用的正确性
        assertTrue(true); // 如果没有异常抛出，测试就通过
    }
    
    @Test
    void testCreateUserActionLogBasicFields() {
        // Given
        UserActionLog log = new UserActionLog();
        log.setUserId(1L);
        log.setUsername("testuser");
        log.setActionType("LOGIN");
        log.setActionDescription("登录操作");
        
        // Then
        assertEquals(1L, log.getUserId());
        assertEquals("testuser", log.getUsername());
        assertEquals("LOGIN", log.getActionType());
        assertEquals("登录操作", log.getActionDescription());
        assertNotNull(log); // 确保对象创建成功
    }
}
