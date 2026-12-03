
package com.hubu.cloud.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 数据同步服务：管理缓存数据一致性
 */
@Service
public class DataSyncService {
    @Autowired
    private CacheService cacheService;

    /**
     * 新增或更新帖子时，同步到缓存
     */
    public void syncPost(Long postId, Map<String, Object> postData) {
        // 更新缓存
        cacheService.put("post:info:" + postId, postData); // 缓存10分钟
    }

    /**
     * 更新帖子部分字段时，增量同步到缓存
     */
    public void updatePostPartial(Long postId, Map<String, Object> updateFields) {
        // 更新缓存
        Object cached = cacheService.get("post:info:" + postId);
        if (cached instanceof Map<?,?>) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) cached;
            map.putAll(updateFields);
            cacheService.put("post:info:" + postId, map);
        }
    }

    /**
     * 删除帖子时，清理缓存
     */
    public void deletePost(Long postId) {
        cacheService.remove("post:info:" + postId);
    }
}
