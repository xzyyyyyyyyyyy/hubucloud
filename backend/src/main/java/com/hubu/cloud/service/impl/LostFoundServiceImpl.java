package com.hubu.cloud.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.hubu.cloud.entity.LostFound;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.repository.LostFoundRepository;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.service.LostFoundService;

@Service
public class LostFoundServiceImpl implements LostFoundService {
    private final LostFoundRepository repository;
    private final UserRepository userRepository;

    @Autowired
    public LostFoundServiceImpl(LostFoundRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public LostFound publish(LostFound lostFound) {
        // 获取当前登录用户
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        
        // 查找用户信息
        java.util.Optional<User> currentUserOpt = userRepository.findByUsernameAndDeleted(currentUsername, 0);
        
        if (!currentUserOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User currentUser = currentUserOpt.get();
        
        // 检查用户是否已通过学生认证
        if (!currentUser.getIsStudent()) {
            throw new RuntimeException("请先完成学生认证后再发布失物招领信息");
        }
        
        // 设置发布者信息
        lostFound.setPublisherId(currentUser.getId());
        lostFound.setPublisherName(currentUser.getNickname() != null && !currentUser.getNickname().isEmpty() 
            ? currentUser.getNickname() 
            : currentUser.getUsername());
        lostFound.setPublisherPhone(currentUser.getPhone());
        
        lostFound.setPublishTime(LocalDateTime.now());
        lostFound.setStatus(0); // 待认领
        return repository.save(lostFound);
    }

    @Override
    public Page<LostFound> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Page<LostFound> listByCategory(String category, Pageable pageable) {
        return repository.findByCategory(category, pageable);
    }

    @Override
    public Page<LostFound> listByType(Integer type, Pageable pageable) {
        return repository.findByType(type, pageable);
    }

    @Override
    public List<LostFound> listByCategory(String category) {
        return repository.findByCategory(category);
    }

    @Override
    public List<LostFound> listByType(Integer type) {
        return repository.findByType(type);
    }

    @Override
    public List<LostFound> listByStatus(Integer status) {
        return repository.findByStatus(status);
    }

    @Override
    public LostFound getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public LostFound claim(Long id) {
        LostFound lostFound = repository.findById(id).orElse(null);
        if (lostFound != null && lostFound.getStatus() == 0) {
            lostFound.setStatus(1); // 已认领
            lostFound.setClaimTime(LocalDateTime.now());
            repository.save(lostFound);
        }
        return lostFound;
    }

    @Override
    public LostFound markAsReturned(Long id) {
        LostFound lostFound = repository.findById(id).orElse(null);
        if (lostFound != null && lostFound.getStatus() == 1) {
            lostFound.setStatus(2); // 已归还
            repository.save(lostFound);
        }
        return lostFound;
    }

    @Override
    public LostFound close(Long id) {
        LostFound lostFound = repository.findById(id).orElse(null);
        if (lostFound != null) {
            lostFound.setStatus(3); // 已关闭
            repository.save(lostFound);
        }
        return lostFound;
    }

    @Override
    public LostFound update(LostFound lostFound) {
        return repository.save(lostFound);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<LostFound> getLatest(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return repository.findLatestLostFound(pageable);
    }

    @Override
    public List<LostFound> getUrgent(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return repository.findUrgentLostFound(pageable);
    }
}
