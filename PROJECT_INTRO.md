# 漠海渺沙（SeaSad）项目介绍

## 1. 项目定位

**漠海渺沙** 是一个面向高校场景的“社团协作 + 社会对接”平台。  
平台将用户分为两大核心使用分区：

- **学生日常分区**：社团、活动、知识库、消息、排行榜等校园协作功能。
- **社会招募分区**：企业/政府/组织发布招募，学生投递与沟通，形成校内外资源连接。

目标是打通“校园组织协作”与“社会机会对接”的闭环。

## 2. 当前能力概览

### 学生日常分区

- 社团浏览、详情、加入/退出
- 活动发布后浏览、报名、取消报名
- 知识文章发布、查看、编辑/删除（作者）
- 消息会话与历史消息查看
- 社团排行榜查看

### 社会招募分区

- 招募列表、详情查看
- 学生投递招募
- 发起会话沟通
- 社会方发布招募、管理招募状态、查看并处理投递

### 管理后台

- 社团认证审核
- 招募审核
- 用户封禁/解禁

## 3. 技术架构

### 前端（`frontend/`）

- Vue 3 + Vite + TypeScript
- Vue Router + Pinia
- Element Plus + Axios

### 后端（`backend/`）

- Spring Boot 3（Java 17）
- Spring Security + JWT
- MyBatis-Plus + MySQL
- Redis（缓存/扩展支持）

### 关键目录

- `frontend/src/views`：页面视图
- `frontend/src/router`：路由与权限守卫
- `backend/src/main/java/com/solo/controller`：业务接口
- `backend/src/main/java/com/solo/service`：业务逻辑
- `backend/src/main/resources/schema.sql`：数据库表结构
- `backend/src/main/java/com/solo/config/DataInitializer.java`：基础测试数据
- `backend/src/main/java/com/solo/config/ScenarioDataInitializer.java`：场景化测试数据

## 4. 本地启动方式

## 依赖环境

- JDK 17+
- MySQL 8+
- Node.js 18+
- Maven（或使用项目内 `mvnw.cmd`）

## 启动后端

```bash
cd backend
mvnw.cmd spring-boot:run
```

默认地址：`http://localhost:8080/api`

## 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：`http://localhost:5173`

## 5. 测试账号（已内置种子数据）

详见：`backend/docs/TEST_DATA.md`

示例账号：

- 管理员：`admin.qa@solo.local` / `admin123456`
- 学生：`student.owner@solo.local` / `12345678`
- 社会方：`org.enterprise@solo.local` / `12345678`

## 6. 项目价值

漠海渺沙不仅是“社团管理系统”，更强调：

- 校园组织之间的长期协作
- 学生能力与社会需求的真实连接
- 从活动、知识到招募的连续成长路径

这让平台可以同时服务校园生态建设与社会资源导入。
