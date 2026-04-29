# MinIO 配置说明

## 简介

MinIO 是一个高性能的对象存储服务，兼容 Amazon S3 API。本项目使用 MinIO 存储博客的图片、音乐等静态资源。

---

## 本地开发环境配置

### 1. 启动 MinIO

#### Windows 环境
运行项目根目录下的启动脚本：
```bash
scripts/start-minio.bat
```

或手动启动：
```bash
cd D:\MiniO\bin
set MINIO_ROOT_USER=minioadmin
set MINIO_ROOT_PASSWORD=minioadmin
minio.exe server D:\develpo\minio\data --console-address "127.0.0.1:9000" --address "127.0.0.1:9005"
```

#### Linux/Mac 环境（Docker）
```bash
docker run -d \
  -p 9000:9000 \
  -p 9005:9005 \
  --name minio \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  -v /data/minio:/data \
  minio/minio server /data --console-address ":9000" --address ":9005"
```

### 2. 访问 MinIO 控制台

- **Web 控制台**：http://127.0.0.1:9000
- **API 端点**：http://127.0.0.1:9005
- **用户名**：minioadmin
- **密码**：minioadmin

### 3. 创建存储桶（Bucket）

首次使用需要创建存储桶：

1. 登录 MinIO 控制台（http://127.0.0.1:9000）
2. 点击左侧菜单 "Buckets"
3. 点击 "Create Bucket"
4. 输入桶名称：`blog`
5. 点击 "Create Bucket"

### 4. 设置桶访问策略（公开读）

为了让上传的图片可以公开访问：

1. 进入 `blog` 桶
2. 点击 "Access" 标签
3. 点击 "Add Access Rule"
4. 设置：
   - Prefix: `*`（所有文件）
   - Access: `readonly`（只读）
5. 点击 "Save"

或使用命令行（需要安装 mc 客户端）：
```bash
mc alias set local http://127.0.0.1:9005 minioadmin minioadmin
mc anonymous set download local/blog
```

---

## Spring Boot 配置

### application.yml 配置

```yaml
# MinIO 配置
minio:
  endpoint: http://127.0.0.1:9005
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: blog
```

### application-dev.yml（开发环境）

```yaml
minio:
  endpoint: http://127.0.0.1:9005
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: blog
```

### application-prod.yml（生产环境）

```yaml
minio:
  endpoint: http://your-server-ip:9005
  access-key: ${MINIO_ACCESS_KEY}  # 从环境变量读取
  secret-key: ${MINIO_SECRET_KEY}  # 从环境变量读取
  bucket-name: blog
```

---

## 文件上传接口

### 接口地址
```
POST /api/upload/image
```

### 请求参数
- `file`: 文件（multipart/form-data）

### 响应示例
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "http://127.0.0.1:9005/blog/2026/04/29/uuid.jpg",
    "filename": "uuid.jpg",
    "size": 102400
  }
}
```

---

## 文件存储结构

```
blog/                           # 存储桶
├── covers/                     # 文章封面
│   └── 2026/
│       └── 04/
│           └── 29/
│               └── uuid.jpg
├── avatars/                    # 用户头像
│   └── user_id.jpg
├── music/                      # 背景音乐
│   └── song_name.mp3
└── images/                     # 其他图片
    └── 2026/
        └── 04/
            └── 29/
                └── uuid.png
```

---

## 生产环境部署

### Docker Compose 部署

创建 `docker-compose.yml`：

```yaml
version: '3.8'

services:
  minio:
    image: minio/minio:latest
    container_name: blog-minio
    ports:
      - "9000:9000"
      - "9005:9005"
    environment:
      MINIO_ROOT_USER: ${MINIO_ROOT_USER}
      MINIO_ROOT_PASSWORD: ${MINIO_ROOT_PASSWORD}
    volumes:
      - ./data/minio:/data
    command: server /data --console-address ":9000" --address ":9005"
    restart: unless-stopped
```

启动：
```bash
export MINIO_ROOT_USER=your_username
export MINIO_ROOT_PASSWORD=your_password
docker-compose up -d
```

### Nginx 反向代理配置

```nginx
# MinIO API
location /minio/ {
    proxy_pass http://127.0.0.1:9005/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    
    # 支持大文件上传
    client_max_body_size 100M;
}

# MinIO 控制台
location /minio-console/ {
    proxy_pass http://127.0.0.1:9000/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
}
```

---

## 常见问题

### 1. 无法访问上传的图片

**原因**：存储桶未设置公开读权限

**解决**：
1. 登录 MinIO 控制台
2. 进入 `blog` 桶
3. 设置访问策略为 `readonly`

### 2. 上传文件失败

**原因**：
- MinIO 服务未启动
- 配置的 endpoint 不正确
- access-key 或 secret-key 错误

**解决**：
1. 检查 MinIO 服务是否运行
2. 检查 application.yml 配置
3. 查看后端日志

### 3. 文件上传速度慢

**原因**：
- 文件过大
- 网络带宽限制

**解决**：
1. 限制上传文件大小（如 5MB）
2. 前端压缩图片后上传
3. 使用 CDN 加速

### 4. 存储空间不足

**解决**：
1. 清理旧文件
2. 增加磁盘空间
3. 配置生命周期策略自动删除过期文件

---

## 安全建议

### 1. 修改默认密码

生产环境务必修改默认的 `minioadmin/minioadmin`：

```bash
# 设置环境变量
export MINIO_ROOT_USER=your_secure_username
export MINIO_ROOT_PASSWORD=your_secure_password_min_8_chars
```

### 2. 限制访问权限

- 只开放必要的端口
- 使用防火墙限制访问来源
- 定期更新 MinIO 版本

### 3. 启用 HTTPS

生产环境建议启用 HTTPS：

```bash
minio server /data \
  --console-address ":9000" \
  --address ":9005" \
  --certs-dir /path/to/certs
```

### 4. 备份策略

定期备份 MinIO 数据：

```bash
# 使用 mc 客户端备份
mc mirror local/blog /backup/minio/blog
```

---

## 迁移到云存储

如果未来需要迁移到阿里云 OSS 或七牛云：

### 1. 修改配置

只需修改 `application.yml` 中的配置：

```yaml
# 阿里云 OSS
minio:
  endpoint: https://oss-cn-hangzhou.aliyuncs.com
  access-key: your_aliyun_access_key
  secret-key: your_aliyun_secret_key
  bucket-name: your-bucket-name
```

### 2. 数据迁移

使用工具批量上传现有文件到云存储。

### 3. 代码无需修改

由于使用了 S3 兼容的 API，代码无需修改。

---

## 参考资料

- MinIO 官方文档：https://min.io/docs/minio/linux/index.html
- MinIO Java SDK：https://min.io/docs/minio/linux/developers/java/minio-java.html
- S3 API 文档：https://docs.aws.amazon.com/AmazonS3/latest/API/Welcome.html

---

## 更新日志

| 日期 | 版本 | 更新内容 |
|------|------|---------|
| 2026-04-29 | v1.0 | 初始版本，完成 MinIO 配置说明 |
