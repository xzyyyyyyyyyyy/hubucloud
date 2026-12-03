package com.hubu.cloud.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;
import java.io.Serializable;

/**
 * 通用数据访问层抽象
 * 继承该接口可获得基础CRUD能力
 */
@NoRepositoryBean
public interface BaseRepository<T, ID extends Serializable> extends JpaRepository<T, ID> {
    // 可扩展通用方法，如批量操作、软删除等
}
