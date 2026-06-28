# 成渝地区铁路客运智能分析与可视化系统

## 项目概述
本项目是一个基于Spring Boot + Vue.js的前后端分离系统，用于分析成渝地区铁路客运数据，提供数据管理、客流分析、线路优化和站点评估等功能。

## 技术栈
- 后端：Spring Boot, Spring Data JPA, MySQL
- 前端：Vue.js 3, Element Plus, ECharts
- 构建工具：Maven, Vite

## 功能模块
1. 数据管理模块：支持站点、列车、线路站点、票务数据的增删改查和Excel导入
2. 客流分析模块：提供客流量统计、趋势分析、OD客流分析等功能
3. 线路优化模块：分析线路和列车负载，提供优化建议
4. 站点评估模块：评估站点繁忙度、功能角色和服务能力

## 环境准备
1. 安装JDK 17+
2. 安装MySQL 8.0+
3. 安装Node.js 16+

## 后端启动
1. 创建MySQL数据库：
   ```sql
   CREATE DATABASE railway_analysis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. 修改后端配置文件 `backend/src/main/resources/application.properties` 中的数据库连接信息

3. 启动后端服务：
   ```bash
   cd backend
   mvn spring-boot:run
   ```

## 前端启动
1. 安装依赖：
   ```bash
   cd frontend
   npm install
   ```

2. 启动前端开发服务器：
   ```bash
   npm run dev
   ```

## 项目结构
```
RailwayAnalysisSystem/
├── backend/                 # 后端Spring Boot项目
│   ├── src/main/java/com/railway/analysis/
│   │   ├── entity/         # 实体类
│   │   ├── repository/     # 数据访问层
│   │   ├── service/        # 业务逻辑层
│   │   └── controller/     # 控制器层
│   └── pom.xml
└── frontend/               # 前端Vue.js项目
    ├── src/
    │   ├── components/     # Vue组件
    │   ├── api/           # API接口
    │   └── views/         # 页面视图
    ├── package.json
    └── vite.config.js
```

## API接口
- 数据管理：`/api/stations`, `/api/trains`, `/api/line-stations`, `/api/ticket-sales`
- 客流分析：`/api/analysis/passenger-flow/*`
- 线路优化：`/api/analysis/line-optimization/*`
- 站点评估：`/api/analysis/station-evaluation/*`

## 使用说明
1. 启动后端服务（默认端口8080）
2. 启动前端开发服务器（默认端口3000）
3. 访问 `http://localhost:3000` 进入系统
4. 通过数据管理模块导入Excel数据
5. 使用分析模块查看客流、线路、站点分析结果