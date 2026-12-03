package com.hubu.cloud.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.entity.StudentAuthRecord;
import com.hubu.cloud.repository.StudentAuthRecordRepository;

/**
 * 调试控制器 - 用于调试数据库问题
 */
@RestController
@RequestMapping("/debug")
public class DebugController {

    private static final Logger logger = LoggerFactory.getLogger(DebugController.class);

    private final StudentAuthRecordRepository studentAuthRecordRepository;

    public DebugController(StudentAuthRecordRepository studentAuthRecordRepository) {
        this.studentAuthRecordRepository = studentAuthRecordRepository;
    }

    /**
     * 获取所有学生认证记录
     */
    @GetMapping("/student-auth/all")
    public Result<List<StudentAuthRecord>> getAllStudentAuth() {
        try {
            List<StudentAuthRecord> allRecords = studentAuthRecordRepository.findAll();
            logger.info("数据库中的学生认证记录数量: {}", allRecords.size());
            for (StudentAuthRecord authRecord : allRecords) {
                logger.debug("记录ID: {}, 用户ID: {}, 状态: {}, 姓名: {}", 
                           authRecord.getId(), authRecord.getUserId(), authRecord.getStatus(), authRecord.getRealName());
            }
            return Result.success(allRecords);
        } catch (Exception e) {
            logger.error("查询所有学生认证记录失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取待审核的学生认证记录
     */
    @GetMapping("/student-auth/pending")
    public Result<List<StudentAuthRecord>> getPendingStudentAuth() {
        try {
            List<StudentAuthRecord> pendingRecords = studentAuthRecordRepository.findByStatus(0);
            logger.info("待审核的学生认证记录数量: {}", pendingRecords.size());
            return Result.success(pendingRecords);
        } catch (Exception e) {
            logger.error("查询待审核学生认证记录失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}
