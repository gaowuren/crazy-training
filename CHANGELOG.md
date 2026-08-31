# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2026-08-30

### Added

- Spring Cloud 微服务拆分：gateway / auth / exercise / workout / nutrition
- Nacos 服务注册发现、Spring Cloud Gateway、OpenFeign
- JWT 登录注册（Redis 缓存登录态），训练数据按 `userId` 隔离
- 前端登录 / 注册页与路由守卫
- `docker-compose.infra.yml`（仅 MySQL + Redis + Nacos）
- 多库初始化脚本 `backend/sql/init-microservices.sql`

### Changed

- 后端由单体改为 Maven 多模块父工程（v2.0.0）
- 前端 API 基址改为网关 `/api` 前缀
- Docker Compose 编排全部微服务
- **热量计算**：由 `体重×24` 改为 **Mifflin-St Jeor BMR + TDEE**；API 新增必填参数 `height`、`age`、`gender`；可选 `activityLevel`（默认 moderate）；响应新增 `tdee`

## [1.1.0] - 2026-05-22

### Added

- 动作库管理：自定义动作新增 / 编辑 / 删除（内置动作不可删）
- 训练统计：近 7 天 / 近 30 天训练次数、组数、容量与部位分布图表
- 首页增强：今日 KPI、最近训练、三分化快捷入口
- 三分化训练模板：推日 / 拉日 / 腿日一键套用
- Docker 一键部署：`docker compose up` 启动 MySQL + 后端 + 前端
- 数据库迁移脚本 `backend/sql/v1.1_migration.sql`

### Changed

- 修复 `fitness.sql` 中肱三头动作 INSERT 语法错误
- `exercise_preset` 增加 `is_builtin` 字段区分内置与自定义动作
- 后端配置支持环境变量覆盖数据库连接
- 前端 API 地址支持 `VITE_API_BASE` 环境变量

### API

- `POST /exercise-presets` — 新增动作
- `PUT /exercise-presets/{id}` — 编辑动作
- `DELETE /exercise-presets/{id}` — 删除动作
- `GET /stats/overview?range=week|month` — 统计概览
- `GET /stats/today` — 今日统计
- `GET /workout-templates` — 三分化模板列表
- `GET /workout-templates/{code}` — 模板详情

## [1.0.0] - 2026-05-22

### Added

- 初始开源版本：逐组训练记录、部位 / 动作预设、历史回看
- 热量计算与减脂菜单
- Vue3 + Spring Boot 3 全栈实现
- MIT 协议与 README 文档

[1.1.0]: https://github.com/gaowuren/crazy-training/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/gaowuren/crazy-training/releases/tag/v1.0.0
