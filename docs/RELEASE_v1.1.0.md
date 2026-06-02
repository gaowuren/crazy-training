# Release v1.1.0 — 疯狂训练

## 概述

v1.1.0 在 v1.0 基础上新增动作库管理、训练统计、首页增强、三分化模板与 Docker 部署，更适合日常三分化撸铁记录与开源分享。

## 新功能

### 1. 动作库自由增减

- 新增「动作库」页面，支持自定义动作的新增、编辑、删除
- 内置基本动作不可删除；已被训练记录引用的自定义动作不可删除
- 新增训练页动作下拉自动同步最新动作库

### 2. 训练统计

- 新增「数据统计」页面
- 支持近 7 天 / 近 30 天切换
- 展示：训练次数、总组数、总容量（reps × weight）
- ECharts 部位组数饼图 + 训练趋势折线图

### 3. 首页增强

- 今日 KPI：训练次数、组数、容量
- 最近 5 条训练快捷查看
- 三分化模板快捷入口（推日 / 拉日 / 腿日）
- 动作库、数据统计快捷跳转

### 4. 三分化训练模板

- 预置推日、拉日、腿日三套模板
- 新增训练页一键套用，或通过首页快捷入口带参跳转
- 每套模板含部位、动作与默认组明细

### 5. Docker 一键部署

```bash
docker compose up --build
```

- MySQL: `localhost:3306`
- 后端: `http://localhost:8080`
- 前端: `http://localhost`

## 升级步骤（已有 v1.0 数据库）

```bash
mysql -u root -p fitness < backend/sql/v1.1_migration.sql
```

全新安装直接执行 `backend/sql/fitness.sql`。

## 本地开发

```bash
# 后端
cd backend && mvn spring-boot:run

# 前端
cd frontend && npm install && npm run dev
```

## 技术变更

- 前端新增 `echarts` 图表依赖
- 后端版本升级至 1.1.0
- 新增 `workout_template` / `workout_template_item` 表

## 后续计划

- 训练模板自定义
- 用户登录与多设备同步
- 移动端 App

---

**Full Changelog**: https://github.com/gaowuren/crazy-training/compare/v1.0.0...v1.1.0
