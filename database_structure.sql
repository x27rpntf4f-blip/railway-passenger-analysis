-- 成渝地区铁路客运智能分析与可视化系统数据库结构

-- 创建数据库
CREATE DATABASE IF NOT EXISTS railway_analysis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE railway_analysis;

-- 站点表
CREATE TABLE stations (
    站点id BIGINT PRIMARY KEY,
    站点名称 VARCHAR(255) NOT NULL,
    站点code DOUBLE,
    站点电报码 VARCHAR(50),
    简称 VARCHAR(50)
);

-- 列车表
CREATE TABLE trains (
    列车编码 BIGINT PRIMARY KEY,
    列车代码 VARCHAR(100) NOT NULL,
    列车运量 DOUBLE
);

-- 运营线路表
CREATE TABLE railway_lines (
    运营线路编码 BIGINT PRIMARY KEY,
    运营线路名称 VARCHAR(255) NOT NULL,
    运营线路里程 DOUBLE
);

-- 运营线路站点表
CREATE TABLE line_stations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    运营线路编码 BIGINT NOT NULL,
    站点id BIGINT NOT NULL,
    线路站点id BIGINT NOT NULL,
    运营线路站间距离 DOUBLE,
    是否要停靠 DOUBLE,
    INDEX idx_line_id (运营线路编码),
    INDEX idx_station_id (站点id)
);

-- 票务销售表（高铁客运量）
CREATE TABLE ticket_sales (
    序号 BIGINT PRIMARY KEY,
    运营线路编码 BIGINT NOT NULL,
    列车编码 BIGINT NOT NULL,
    站点id BIGINT NOT NULL,
    运行日期 VARCHAR(20) NOT NULL,
    到达时间 VARCHAR(20),
    出发时间 VARCHAR(20),
    上客量 DOUBLE,
    下客量 DOUBLE,
    车票类型 VARCHAR(100),
    车票价格 DOUBLE,
    座位类型编码 VARCHAR(100),
    起点站电报码 VARCHAR(50),
    终到站电报码 VARCHAR(50),
    列车等级码 VARCHAR(50),
    列车类型码 VARCHAR(50),
    售票站 VARCHAR(100),
    最远到达站 VARCHAR(100),
    售票时间 VARCHAR(20),
    到达站 VARCHAR(100),
    收入 DOUBLE,
    INDEX idx_station_id (站点id),
    INDEX idx_train_id (列车编码),
    INDEX idx_line_id (运营线路编码),
    INDEX idx_operation_date (运行日期)
);

-- 索引优化建议
-- 为提高查询性能，建议创建以下复合索引
CREATE INDEX idx_ticket_sales_date_station ON ticket_sales (运行日期, 站点id);
CREATE INDEX idx_ticket_sales_date_train ON ticket_sales (运行日期, 列车编码);
CREATE INDEX idx_ticket_sales_date_line ON ticket_sales (运行日期, 运营线路编码);


-- 表结构说明
/*
stations表（站点表）：
- 站点id: 站点唯一标识
- 站点名称: 站点全名
- 站点code: 站点代码
- 站点电报码: 站点电报代码
- 简称: 站点简称

trains表（列车表）：
- 列车编码: 列车唯一标识
- 列车代码: 列车编号
- 列车运量: 列车最大载客量

line_stations表（线路站点表）：
- id: 主键
- 运营线路编码: 线路标识
- 站点id: 站点标识
- 线路站点id: 线路中的站点序号
- 运营线路站间距离: 站间距离
- 是否要停靠: 是否停靠标志

ticket_sales表（票务销售表/高铁客运量）：
- 序号: 主键
- 运营线路编码: 运营线路标识
- 列车编码: 列车标识
- 站点id: 站点标识
- 运行日期: 运行日期
- 到达时间: 到达时间
- 出发时间: 出发时间
- 上客量: 上客人数
- 下客量: 下客人数
- 车票类型: 车票类型
- 车票价格: 车票价格
- 座位类型编码: 座位类型
- 起点站电报码: 起点站电报码
- 终到站电报码: 终点站电报码
- 列车等级码: 列车等级
- 列车类型码: 列车类型
- 售票站: 售票站
- 最远到达站: 最远到达站
- 售票时间: 售票时间
- 到达站: 到达站
- 收入: 收入金额
*/