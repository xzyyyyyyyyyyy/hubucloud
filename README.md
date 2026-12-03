# hubucloud · 湖大萧云

面向湖北大学学生的校园生活服务平台：公告活动、论坛、兼职、快递代拿、失物招领、跳蚤市场和餐饮生活导航。

> 状态：2025 年上线运营约半年，注册用户 1000 余人；现已停止运营，仅作代码归档与学习参考，不再维护。公开前已移除密钥、联系方式、商家素材等内容，配置中的 `change-me` 需自行替换后才能运行；部分页面的图片、视频因此缺失。

## 功能

公告与活动、全局搜索、学生认证、论坛、校园兼职、快递代拿、失物招领、跳蚤市场、餐饮与生活导航、管理后台等。

## 技术栈

- 前端：Vue 3 + TypeScript + Vite + Element Plus
- 后端：Java + Spring Boot（Spring Security、JPA）
- 数据：MySQL、Redis、Elasticsearch
- 部署：Docker Compose + Nginx

## 项目结构

- `frontend/` 前端
- `backend/` 后端
- `docker/` 部署配置
- `docs/` 文档

## 快速开始

```bash
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```

数据库等配置见 `backend/src/main/resources/`。

## 许可证

暂未指定许可证。
