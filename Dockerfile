# 前端构建和Nginx部署
FROM node:20 AS build

WORKDIR /app

# 复制前端代码
COPY frontend/package*.json ./
RUN npm install

COPY frontend/ ./
RUN npm run build

# Nginx部署阶段
FROM nginx:alpine

# 安装curl用于健康检查
RUN apk --no-cache add curl

# 复制构建的前端文件
COPY --from=build /app/dist /usr/share/nginx/html

# 复制Nginx配置
COPY docker/nginx/nginx.conf /etc/nginx/nginx.conf

# 创建SSL目录
RUN mkdir -p /etc/nginx/ssl

# 暴露端口
EXPOSE 80 443

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD curl -f http://localhost/health || exit 1

# 启动Nginx
CMD ["nginx", "-g", "daemon off;"]
