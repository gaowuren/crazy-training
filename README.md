# 疯狂训练 Crazy Training

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring%20Cloud-2023.0-green?style=flat-square" alt="Spring Cloud"/>
  <img src="https://img.shields.io/badge/Vue-3-4FC08D?style=flat-square" alt="Vue 3"/>
  <img src="https://img.shields.io/badge/version-2.0.0-blue?style=flat-square" alt="v2.0.0"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License"/>
</p>

<p align="center">
  <strong>开源健身训练记录系统（Spring Cloud 微服务版）</strong><br/>
  逐组记录 · 部位动作预设 · 历史回看 · 热量与营养素计算 · 用户登录
</p>

---

## 项目简介

**疯狂训练** 是一款面向健身爱好者的轻量级训练记录工具。v2.0 起后端改造为 **Spring Cloud 微服务**，继续使用 Vue 3 Web 端。

适合个人日常使用，也适合作为 Spring Cloud + Vue 全栈练手项目。

### 微服务架构

| 服务 | 端口 | 职责 |
|------|------|------|
| `gateway` | 8080 | 统一入口、CORS、JWT 鉴权 |
| `auth-service` | 8081 | 注册 / 登录、JWT、Redis 登录态 |
| `exercise-service` | 8082 | 部位、动作库、三分化模板 |
| `workout-service` | 8083 | 训练 CRUD、历史、统计（按 userId 隔离） |
| `nutrition-service` | 8084 | 热量计算（无状态） |

基础设施：**Nacos**（注册发现）、**Redis**（登录 Token）、**MySQL**（`fitness_auth` / `fitness_exercise` / `fitness_workout`）。

`workout-service` 通过 **OpenFeign** 调用 `exercise-service` 校验动作与部位名称。

---

## 功能特性

### 账号

- 注册 / 登录（JWT）
- 演示账号：`demo` / `demo123`（auth 服务启动时自动种子）
- 训练数据按用户隔离

### 训练记录

- 今日训练概览、新增训练（逐组明细）
- 部位枚举与动作预设、动作库管理
- 三分化模板（推 / 拉 / 腿）一键套用
- 历史记录、周 / 月统计图表

### 营养计算

- **Mifflin-St Jeor** BMR + 活动系数 TDEE，再按增肌/减脂目标偏移
- 支持身高、年龄、性别、活动水平（默认：男 / 30 岁 / 中等活动）
- 高碳 / 普通 / 低碳日系数（**仅减脂**时调整碳水；增肌不做碳循环）

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3.3、Spring Cloud 2023.0、Spring Cloud Alibaba（Nacos）、Gateway、OpenFeign、Security + JWT、MyBatis-Plus、MySQL、Redis |
| 前端 | Vue 3、Vite、Element Plus、Axios、Vue Router |
| 部署 | Docker Compose |

---

## 快速开始

### 环境要求

- JDK 17+、Maven 3.8+
- Node.js 18+
- Docker（推荐，用于 MySQL / Redis / Nacos）

### 方式 A：基础设施 Docker + 本地跑服务（推荐开发）

```bash
# 1. 启动 MySQL / Redis / Nacos
docker compose -f docker-compose.infra.yml up -d

# 2. 编译并启动各服务（新开多个终端）
cd backend
mvn -DskipTests package

mvn -pl crazy-gateway spring-boot:run
mvn -pl crazy-auth spring-boot:run
mvn -pl crazy-exercise spring-boot:run
mvn -pl crazy-workout spring-boot:run
mvn -pl crazy-nutrition spring-boot:run

# 3. 前端
cd frontend
npm install
npm run dev
```

- 前端：http://localhost:5173  
- 网关：http://localhost:8080  
- Nacos 控制台：http://localhost:8848/nacos（nacos/nacos；镜像 `nacos/nacos-server:v2.4.3`，兼容 Apple Silicon）

> 若本机曾用旧版 `fitness` 单库，建议删掉 MySQL volume 后重建，或手动执行 `backend/sql/init-microservices.sql`。

### 方式 B：全量 Docker Compose

```bash
docker compose up --build
```

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost |
| 网关 API | http://localhost:8080 |
| MySQL | localhost:3306（root/root） |
| Redis | localhost:6379 |
| Nacos | http://localhost:8848/nacos |

---

## 项目结构

```text
training-everyday/
├── backend/
│   ├── pom.xml                 # 父工程（Spring Cloud BOM）
│   ├── crazy-common/           # ApiResponse、JWT、UserContext
│   ├── crazy-gateway/          # Spring Cloud Gateway
│   ├── crazy-auth/             # 用户认证
│   ├── crazy-exercise/         # 动作库 / 部位 / 模板
│   ├── crazy-workout/          # 训练记录 / 统计
│   ├── crazy-nutrition/        # 热量计算
│   └── sql/init-microservices.sql
├── frontend/                   # Vue 3
├── docker-compose.yml          # 一键全量
└── docker-compose.infra.yml    # 仅基础设施
```

---

## API 一览（经网关，前缀 `/api`）

| 方法 | 路径 | 鉴权 | 说明 |
|------|------|------|------|
| POST | `/api/auth/register` | 否 | 注册 |
| POST | `/api/auth/login` | 否 | 登录 |
| GET | `/api/auth/me` | 是 | 当前用户 |
| GET | `/api/body-parts` | 否 | 部位列表 |
| GET/POST/PUT/DELETE | `/api/exercise-presets` | 写需登录 | 动作库 |
| GET | `/api/workout-templates` | 否 | 模板 |
| POST/GET/DELETE | `/api/workout/**` | 是 | 训练记录 |
| GET | `/api/stats/**` | 是 | 统计 |
| GET | `/api/nutrition/calc` | 否 | 热量计算（见下） |

**热量计算** `GET /api/nutrition/calc` 参数：

| 参数 | 必填 | 说明 |
|------|------|------|
| weight | 是 | 体重 (kg) |
| height | 是 | 身高 (cm)，100–250 |
| age | 是 | 年龄，10–100 |
| gender | 是 | `male` / `female` |
| activityLevel | 否 | `sedentary` / `light` / `moderate`（默认）/ `active` / `very_active` |
| goal | 是 | `gain` / `cut` |
| dayType | 否 | 仅 **cut** 时有效：`high` / `normal` / `low`；增肌可省略 |

示例：`/api/nutrition/calc?weight=70&height=175&age=30&gender=male&activityLevel=moderate&goal=gain&dayType=normal`

返回含 `bmr`、`tdee`（维持热量）、`targetCalories`、三大营养素等。

统一响应：

```json
{ "code": 0, "message": "success", "data": {} }
```

请求头（登录后）：`Authorization: Bearer <token>`

---

## 后续规划

### 已完成（v2.0）

- [x] Spring Cloud 微服务拆分
- [x] Nacos / Gateway / OpenFeign / Redis / JWT
- [x] 用户登录与按用户隔离训练数据

### 二期（可选）

- [ ] Sentinel 限流、链路追踪
- [ ] Seata 分布式事务（有真实跨库写场景时）
- [ ] 移动端 App

---

## 开源说明

- 展示名称：**疯狂训练** / Crazy Training
- 开源协议：[MIT License](LICENSE)
- 欢迎 Star、Fork、提 Issue 与 PR
