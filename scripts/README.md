# MinIO 启动指南

## 启动 MinIO 服务

### 方法 1：使用启动脚本（推荐）

双击运行 `start-minio.bat` 文件，或在命令行中执行：

```bash
cd scripts
start-minio.bat
```

### 方法 2：手动启动

```bash
cd D:\MiniO\bin
set MINIO_ROOT_USER=minioadmin
set MINIO_ROOT_PASSWORD=minioadmin
minio.exe server D:\develpo\minio\data --console-address "127.0.0.1:9000" --address "127.0.0.1:9005"
```

## 验证 MinIO 是否启动成功

启动后，你应该看到类似以下输出：

```
MinIO Object Storage Server
Copyright: 2015-2024 MinIO, Inc.
License: GNU AGPLv3 - https://www.gnu.org/licenses/agpl-3.0.html
Version: RELEASE.2024-XX-XX

API: http://127.0.0.1:9005
Console: http://127.0.0.1:9000

Documentation: https://min.io/docs/minio/linux/index.html
```

## 访问 MinIO 控制台

1. 打开浏览器
2. 访问：http://127.0.0.1:9000
3. 输入用户名：`minioadmin`
4. 输入密码：`minioadmin`
5. 点击登录

## 创建存储桶

首次使用需要创建一个名为 `blog` 的存储桶：

1. 登录后，点击左侧菜单的 "Buckets"
2. 点击右上角的 "Create Bucket" 按钮
3. 输入桶名称：`blog`
4. 点击 "Create Bucket"

## 设置公开访问权限

为了让上传的图片可以公开访问：

1. 点击刚创建的 `blog` 桶
2. 点击顶部的 "Access" 标签
3. 在 "Access Policy" 部分，选择 "Public"
4. 或者点击 "Add Access Rule"，设置：
   - Prefix: `*`
   - Access: `readonly`

## 测试连接

启动 MinIO 后，可以使用以下命令测试连接：

```bash
# 测试 Web 控制台端口
curl http://127.0.0.1:9000

# 测试 API 端口
curl http://127.0.0.1:9005
```

## 常见问题

### 1. 端口被占用

如果 9000 或 9005 端口被占用，可以修改启动脚本中的端口号：

```bash
minio.exe server D:\develpo\minio\data --console-address "127.0.0.1:9001" --address "127.0.0.1:9006"
```

同时需要修改 `backend/src/main/resources/application.yml` 中的配置。

### 2. 数据目录不存在

确保数据目录 `D:\develpo\minio\data` 存在，如果不存在请创建：

```bash
mkdir D:\develpo\minio\data
```

### 3. 权限问题

确保 MinIO 有权限读写数据目录。

## 下一步

MinIO 启动成功后，就可以继续开发文件上传功能了。

请运行启动脚本，然后告诉我是否成功启动。
