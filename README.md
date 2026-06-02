# 疯狂训练 Crazy Training

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.x-green?style=flat-square" alt="Spring Boot 3"/>
  <img src="https://img.shields.io/badge/Vue-3-4FC08D?style=flat-square" alt="Vue 3"/>
  <img src="https://img.shields.io/badge/version-1.1.0-blue?style=flat-square" alt="v1.1.0"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License"/>
</p>

<p align="center">
  <strong>开源健身训练记录系统</strong><br/>
  逐组记录 · 部位动作预设 · 历史回看 · 热量与营养素计算
</p>

<p align="center">
  Java 17 · Spring Boot 3 · Vue 3 · MySQL
</p>

---

## 项目缘起

本人是一名**运动健身爱好者**，平时喜欢**撸铁**、**滑雪**，也会参与徒步等各类户外运动。

在长期训练过程中，我发现自己需要解决两件事：

1. **把每次力量训练记清楚**——不是简单写「练了胸」，而是每个动作、每一组的次数、重量、组间休息都要能回看；
2. **根据阶段目标调整饮食**——增肌或减脂时，能快速估算每日热量和三大营养素，并结合高碳/低碳日做简单规划。

市面上不少 App 功能很重、广告多，或者记录粒度不符合我的习惯。于是基于自己的使用场景，做了 **疯狂训练** 这个 Web 版工具：先满足「记训练 + 算热量」的核心需求，代码结构也尽量清晰，方便后续扩展。

目前个人训练采用 **三分化**（按训练日拆分部位，例如推/拉/腿或胸肩/背/腿等安排）。系统里预置的动作库以 **基本动作** 为主——卧推、划船、深蹲、硬拉、肩推、弯举等常见复合/孤立动作；**v1.1 已支持动作库自由增减**，并内置推日 / 拉日 / 腿日三分化模板一键套用。

> 当前版本为 **Web 端（Vue + Spring Boot）**，后续计划在此基础上**搓一个 App 端**（移动端），实现随时记录、离线查看与更贴近健身场景的操作体验。

如果你也是爱撸铁、爱户外的朋友，欢迎 Star、Fork，一起把项目打磨得更好。

### 关于开发方式：Vibe Coding

本项目 **100% 基于 Vibe Coding** 完成——从需求梳理、架构设计、前后端实现到 README 与界面打磨，均在 AI 辅助下迭代落地。

不抗拒工具，而是 **顺应时代、拥抱 AI**：把精力放在「练什么、记什么、算什么」这些真正重要的事情上，把工程细节交给人机协作。如果你也在用 Cursor、Copilot 或类似方式做 side project，希望这个项目能给你一点参考和灵感。

---

## 项目简介

**疯狂训练** 是一款面向健身爱好者的轻量级训练记录工具。支持按「部位 → 动作 → 每组明细」记录训练，每组可单独填写次数、重量、休息时间；同时提供增肌/减脂热量计算与碳循环日建议。

适合个人日常使用，也可作为 Spring Boot + Vue 全栈练手项目开源分享。

---

## 功能特性

### 训练记录

- **今日训练概览**：首页展示当天训练记录，一键跳转新增
- **新增训练**：选择日期、训练名称，动态添加多个训练项目
- **逐组明细**：每个动作支持多组，每组独立填写
  - 次数
  - 重量（kg）
  - 组间休息（秒）
- **部位枚举**：胸 / 肩 / 背 / 腿 / 腹 / 肱二头 / 肱三头（适配三分化按部位训练）
- **动作预设**：按部位下拉选择，涵盖卧推、深蹲、划船、肩推等基本动作
- **历史记录**：按日期倒序列表，支持查看详情、删除
- **动作库管理（v1.1）**：自定义动作新增 / 编辑 / 删除，内置动作受保护
- **三分化模板（v1.1）**：推日 / 拉日 / 腿日一键套用至新增训练
- **数据统计（v1.1）**：近 7 天 / 30 天训练次数、组数、容量与部位分布图表
- **首页增强（v1.1）**：今日 KPI、最近训练、快捷入口

### 营养计算

- **热量计算**：输入体重、目标（增肌/减脂）、碳循环日类型
- **减脂菜单**：独立页面，默认按减脂目标计算
- 输出：BMR、建议热量、蛋白质 / 碳水 / 脂肪（g）

### 界面与体验

- 深色霓虹风格 UI（玻璃拟态卡片、渐变高亮）
- 前后端分离，REST API 统一 JSON 响应
- 本地一键启动，适合 Postman 调试

---

## 界面预览

### 首页

今日训练记录与快速新增入口。

![首页](docs/screenshots/home.png)

### 新增训练

支持部位选择、动作下拉、每组次数/重量/休息独立填写。

![新增训练](docs/screenshots/add-workout.png)

### 历史记录

训练列表倒序展示，可查看详情与删除。

![历史记录](docs/screenshots/history.png)

### 热量计算

增肌/减脂目标 + 高碳/普通/低碳日计算。

![热量计算](docs/screenshots/nutrition.png)

### 减脂菜单

专注减脂场景的热量与营养素方案。

![减脂菜单](docs/screenshots/fat-loss.png)

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 17、Spring Boot 3、MyBatis-Plus、MySQL、Maven |
| 前端 | Vue 3、Vite、Element Plus、Axios、Vue Router |
| 数据库 | MySQL 8（`fitness` 库） |

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8（`localhost:3306`）

### 1. 初始化数据库

在 MySQL 中执行（请指定 `utf8mb4`，避免中文乱码）：

```bash
mysql -h127.0.0.1 -uroot -p --default-character-set=utf8mb4 < backend/sql/fitness.sql
```

脚本会创建 `fitness` 库，并初始化部位表、动作预设表、训练记录表。

### 2. 配置后端

编辑 `backend/src/main/resources/application.yml`（默认 `root/root`）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fitness?...
    username: root
    password: root
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：`http://localhost:8080`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://localhost:5173`

### Docker 一键部署（v1.1）

```bash
docker compose up --build
```

| 服务 | 地址 |
|------|------|
| 前端 | http://localhost |
| 后端 | http://localhost:8080 |
| MySQL | localhost:3306（root/root） |

已有 v1.0 数据库升级：

```bash
mysql -h127.0.0.1 -uroot -p --default-character-set=utf8mb4 fitness < backend/sql/v1.1_migration.sql
```

---

## 项目结构

```text
crazy-training/
├── backend/                 # Spring Boot 后端
│   ├── sql/fitness.sql      # 建表与预置数据
│   └── src/main/java/...
├── frontend/                # Vue 3 前端
│   └── src/
│       ├── views/           # 页面
│       ├── components/      # 组件
│       └── api/             # 接口封装
├── docker-compose.yml       # Docker 一键部署
├── CHANGELOG.md
```

---

## API 一览

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/workout` | 新增训练（含逐组明细） |
| GET | `/workout/{id}` | 训练详情 |
| DELETE | `/workout/{id}` | 删除训练 |
| GET | `/workout/history` | 历史记录（倒序） |
| GET | `/body-parts` | 训练部位列表 |
| GET | `/exercise-presets` | 动作列表（可选 `bodyPartCode`） |
| POST | `/exercise-presets` | 新增自定义动作 |
| PUT | `/exercise-presets/{id}` | 编辑动作 |
| DELETE | `/exercise-presets/{id}` | 删除自定义动作 |
| GET | `/stats/overview` | 统计概览（`range=week\|month`） |
| GET | `/stats/today` | 今日统计 |
| GET | `/workout-templates` | 三分化模板列表 |
| GET | `/workout-templates/{code}` | 模板详情 |
| GET | `/nutrition/calc` | 热量计算 |

### 新增训练示例

```json
POST /workout
{
  "date": "2026-05-22",
  "name": "胸肩训练",
  "items": [
    {
      "bodyPartCode": "chest",
      "actionName": "杠铃卧推",
      "setDetails": [
        { "reps": 12, "weight": 60, "restSeconds": 90 },
        { "reps": 10, "weight": 70, "restSeconds": 120 },
        { "reps": 8, "weight": 75, "restSeconds": 120 }
      ]
    }
  ]
}
```

### 热量计算示例

```http
GET /nutrition/calc?weight=70&goal=gain&dayType=normal
```

### 统一响应格式

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

---

## 预置数据说明

### 训练安排：三分化

项目按作者当前训练习惯设计，默认面向 **三分化** 训练模式：

- 将一周训练拆分为约 **3 个训练日**，按部位/功能划分（如推日、拉日、腿日）
- 部位与动作预置覆盖三分化中常用的 **基本动作**，便于快速记录，无需每次手打动作名

### 训练部位（7 类）

胸部、肩部、背部、腿部、腹部、肱二头、肱三头

### 基本动作预设

每个部位预置 4～5 个 **基本动作**（复合动作为主、常用孤立动作为辅），例如：

| 部位 | 示例动作 |
|------|----------|
| 胸 | 杠铃卧推、哑铃卧推、绳索夹胸 |
| 背 | 引体向上、杠铃划船、高位下拉 |
| 腿 | 深蹲、腿举、腿弯举 |
| 肩 | 杠铃肩推、哑铃侧平举 |
| 臂 | 弯举、绳索下压、窄距卧推 |
| 腹 | 卷腹、悬垂举腿、平板支撑 |

数据存放在 `exercise_preset` 表；**v1.1 起支持在「动作库」页面自由增减自定义动作**，内置动作不可删除。

### 三分化模板

| 模板 | 说明 |
|------|------|
| push | 推日：胸、肩、肱三头 |
| pull | 拉日：背、肱二头 |
| legs | 腿日：腿、腹 |

---

## 开源说明

- 仓库：[gaowuren/crazy-training](https://github.com/gaowuren/crazy-training)
- 展示名称：**疯狂训练** / Crazy Training
- 开源协议：[MIT License](LICENSE)
- 欢迎 Star、Fork、提 Issue 与 PR

---

## 后续规划

### 近期

- [x] **动作库自由增减**
- [x] 训练统计图表（周/月训练量、部位分布）
- [x] Docker 一键部署
- [x] **三分化训练模板**

### 中期

- [ ] 用户登录与多设备数据同步
- [ ] 训练模板自定义编辑

### 长期 · App 端

- [ ] **移动端 App**（计划基于现有 REST API 扩展）
  - 健身房内快速记一组（次数 / 重量 / 休息）
  - 训练历史与热量结果随时查看
  - 更适配单手操作与户外场景（滑雪季体能维持、出差酒店健身房等）

Web 端继续作为开发与演示主阵地，App 端将复用同一套后端接口，降低维护成本。

---

## 致谢

感谢使用 **疯狂训练**。

如果你也在坚持撸铁、享受户外运动，欢迎一起贡献代码或反馈需求——让记录训练这件事，变得更简单、更顺手。
