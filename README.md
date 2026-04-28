# 个人博客系统

一个基于 Spring Boot + Vue 3 + MySQL 的现代化个人博客系统。

## 技术栈

### 后端
- Spring Boot 3.x
- MyBatis-Plus
- MySQL 8.0
- Maven

### 前端
- Vue 3
- Vite
- Pinia
- Element Plus / Ant Design Vue

### 阶段 2 扩展
- Redis（缓存、Session）

## 项目结构

```
blog-project/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
├── database/         # 数据库脚本
├── docs/            # 项目文档
└── README.md
```

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 后端启动
```bash
cd backend
mvn spring-boot:run
```

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

### 数据库初始化
```bash
mysql -u root -p < database/init.sql
```

## 开发计划

详见 [开发计划文档](docs/开发计划.md)

## 功能特性

详见 [需求文档](docs/需求文档.md)

## 数据库设计

详见 [数据库设计文档](docs/数据库设计.md)

## API 文档

详见 [API 接口文档](docs/API接口文档.md)

## 贡献指南

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License
