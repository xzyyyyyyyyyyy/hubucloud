package com.hubu.cloud.controller.common;

import com.hubu.cloud.common.Result;
import com.hubu.cloud.entity.User;
import com.hubu.cloud.entity.Post;
import com.hubu.cloud.repository.UserRepository;
import com.hubu.cloud.repository.PostRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库测试控制器
 *
 * @author hubu-cloud
 * @since 2024-01-01
 */
@Tag(name = "数据库测试", description = "数据库功能测试")
@RestController
@RequestMapping("/database")
public class DatabaseTestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Operation(summary = "创建测试用户")
    @PostMapping("/users/create")
    public Result<User> createTestUser(@RequestParam String username, 
                                      @RequestParam String password) {
        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setNickname("测试用户-" + username);
            
            User savedUser = userRepository.save(user);
            return Result.success("用户创建成功", savedUser);
        } catch (Exception e) {
            return Result.error("用户创建失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询所有用户")
    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            return Result.success("查询成功", users);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "创建测试帖子")
    @PostMapping("/posts/create")
    public Result<Post> createTestPost(@RequestParam String title,
                                      @RequestParam String content,
                                      @RequestParam Long userId) {
        try {
            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setUserId(userId);
            
            Post savedPost = postRepository.save(post);
            return Result.success("帖子创建成功", savedPost);
        } catch (Exception e) {
            return Result.error("帖子创建失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询所有帖子")
    @GetMapping("/posts")
    public Result<List<Post>> getAllPosts() {
        try {
            List<Post> posts = postRepository.findAll();
            return Result.success("查询成功", posts);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "数据库统计")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("userCount", userRepository.count());
            stats.put("postCount", postRepository.count());
            return Result.success("统计成功", stats);
        } catch (Exception e) {
            return Result.error("统计失败: " + e.getMessage());
        }
    }
}