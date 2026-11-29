<p align="center"><img src="console-vue/public/favicon.svg" width="100" alt="whitemark" /></p>

# 白码短链 whitemark

![Java 17](https://img.shields.io/badge/Java-17-orange) ![Spring Boot 3.0.7](https://img.shields.io/badge/Spring_Boot-3.0.7-6DB33F) ![Spring Cloud 2022](https://img.shields.io/badge/Spring_Cloud-2022-6DB33F) ![Vue 3](https://img.shields.io/badge/Vue-3-brightgreen) ![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-4479A1) ![License](https://img.shields.io/badge/License-Apache_2.0-blue)

## 简介

短链接（Short Link）将冗长的原始 URL 转换为更短、易记、易传播的链接，访问短链接时由服务端重定向跳转至原始地址。

**白码短链（whitemark）** 是一个 SaaS 短链接管理平台：以短链接生成与 302 跳转为核心，提供分组管理、回收站、访问数据统计监控与完整的用户体系，采用前后端分离 + Spring Cloud 微服务架构。

**工作原理**

1. **生成唯一短码**：用户提交长链接，服务端随机生成短码，布隆过滤器预判 + 数据库唯一约束双重校验，避免短码冲突
2. **建立映射存储**：短码与原始链接的关联按分片键路由写入分片表，同时自动抓取目标网站的标题与图标
3. **创建短链接**：拼接短链域名生成最终短链返回用户
4. **302 重定向**：访问者请求 `/{short-uri}`，命中缓存或查询映射后 302 跳转至原始链接
5. **访问统计**：跳转事件经 Redis Stream 异步入库，幂等消费产出 PV / UV / UIP 与多维度监控

**为什么需要短链接**

- **提升用户体验**：链接短小易读、便于分享传播
- **节省空间成本**：短信营销、二维码等字符受限场景友好
- **美化链接**：屏蔽冗长且带敏感参数的业务 URL
- **统计分析**：访问量、地域、设备等数据反哺运营决策

> **线上 HTTPS 演示入口**：[https://link.smilev.cloud](https://link.smilev.cloud)（私有化部署时在 `.env` 与 Nginx 中替换为自有域名即可）。

## 技术架构

采用 JDK 17 + Spring Boot 3 / Spring Cloud 微服务架构：网关统一承担登录态校验、访问白名单与接口限流，短链接中台与用户管理服务独立拆分、又可聚合部署，在数据分片与 Redis 缓存加持下提供高并发、大数据量场景仍高效可靠的短链接服务。

两种运行形态：

- **微服务模式（开发态）**：`project :8001`、`admin :8002`、`gateway :8000` 三个进程独立启动，经 Nacos 注册发现互联。
- **聚合模式（真实上线）**：`aggregation :8003` 将 admin + project 打包为单进程，网关直连转发；admin → project 的 OpenFeign 调用回环本机并注入同源令牌。

## 项目亮点

SaaS 短链接平台的五个核心挑战，与本项目的应对：

1. **海量并发**：热点短链走 Redis 缓存（TTL 与链接有效期联动），布隆过滤器防缓存穿透；网关层接口限流；访问统计经 Redis Stream 异步消费削峰，幂等机制防重复计数。
2. **海量存储**：四组业务表（`t_link` / `t_link_goto` / `t_group` / `t_user`）按 HASH_MOD 水平拆分为 16 张分片表，ShardingSphere-JDBC 对业务代码透明。
3. **多租户场景**：分组（gid）作为短链接的隔离维度贯穿缓存与存储；`t_group_unique` 单表承担 gid 全局唯一约束。
4. **数据安全性**：密码 BCrypt 哈希存储；手机号 / 邮箱为 ShardingSphere ENCRYPT 加密列（支持密文等值查询与唯一索引）；Sa-Token 统一登录态 + 网关精确匹配白名单 + 接口限流；同源令牌（SA-SAME-TOKEN）防绕过网关直连后端；邮箱验证码连续校验失败达上限即作废，防爆破。
5. **扩展性与可伸缩性**：微服务形态下三服务独立伸缩；聚合形态单进程小成本上线；Redis Stream 消费者可横向扩展。

## 核心功能

### 短链接

- 创建 / 修改 / 删除 / 分页查询，支持分组管理与有效时长；创建时自动抓取目标网站标题与图标
- 302 跳转重定向；短码唯一性由布隆过滤器预判 + 数据库唯一性校验兜底
- 回收站：删除的链接可恢复或彻底删除

### 访问监控

- PV / UV / UIP 三量统计，今日 / 7 日 / 30 日趋势图表
- 地域（高德 IP 定位）、浏览器、操作系统、设备、网络多维度访问分布
- 访问明细日志留存，统计经 Redis Stream 异步生成

### 用户与安全

- 注册 / 登录 / 找回密码：用户名或邮箱 + 密码、邮箱验证码双登录模式
- 登录态为 Sa-Token（Redis 会话，请求头 `satoken` 传递）
- 权限规划：用户表含角色字段（普通用户 / 管理员），为后台管理预留

### 控制台（Vue 3）

- 侧边栏工作台：分组面板（可调宽）+ 链接表格 + 快捷创建
- 回收站独立页面、访问统计图表、个人中心
- 登录页双模式（密码 / 邮箱验证码），注册与找回密码

## 技术选型

| 层次 | 选型 |
|---|---|
| 语言 / 框架 | Java 17、Spring Boot 3.0.7、Spring Cloud 2022、Spring Cloud Alibaba |
| 微服务组件 | Spring Cloud Gateway、OpenFeign、Nacos 注册中心 |
| 认证 | Sa-Token（Redis 会话，请求头 `satoken` 传递） |
| 数据层 | MyBatis-Plus、ShardingSphere-JDBC（分片 + ENCRYPT 列加密） |
| 缓存 / 协作 | Redis、Redisson（分布式锁、布隆过滤器）、Lua 脚本、Redis Stream（统计消息队列） |
| 前端 | Vue 3、Vite、Element Plus 2.3.14、Vuex、ECharts、Lucide 图标（unplugin-icons 按需编译） |
| 构建 | Maven 3.9、corepack pnpm 9、Spotless、Lombok |

## 快速开始

### 方式一：Docker Compose 一键编排（推荐本地复现）

```bash
cp .env.example .env                      # 按需修改端口/域名/Redis密码，同步更新 deploy/config/shardingsphere-config-docker.yaml
docker compose up -d --build              # 拉起 MySQL + Redis + aggregation + gateway + nginx(8080)
# 控制台访问：http://localhost:8080
```

### 方式二：本机源码开发运行

环境要求：JDK 17+、Maven 3.9+、MySQL 8.x、Redis、Nacos（网关默认经 `lb://` 服务发现转发，改为直连路由后可省略）、Node.js + corepack（pnpm 9）。

### 环境配置

本仓库不含环境相关配置文件与数据库脚本，克隆后需自行创建：

| 需补齐内容 | 说明 |
|---|---|
| 各后端模块 `application-{dev,prod}.yaml` | Nacos 地址、Redis、邮件 SMTP（授权码经环境变量 `SMTP_USERNAME` / `SMTP_PASSWORD` 注入）、网关路由等 |
| `shardingsphere-config-{dev,prod}.yaml`（admin / project / aggregation） | ShardingSphere 数据源、16 分片规则、ENCRYPT 加密规则 |
| `resources/database/` 建表脚本 | 73 张分片 / 统计 / 单表 DDL（含 `t_user` 角色列与 `t_user_mail` 的增量脚本） |

## 生产部署

单机双 jar + nginx：

1. `mvn clean package` 后取 `shortlink-aggregation.jar` 与 `shortlink-gateway.jar`，显式 `--spring.profiles.active=prod` 启动；
2. `corepack pnpm@9 build` 产出 `console-vue/dist`，nginx 托管静态资源并将 `/api` 反代网关，短链跳转直连聚合服务端口；
3. MySQL / Redis 仅本机监听，防火墙 / 安全组仅放行业务端口。

## 仓库说明

- `.gitignore`：环境配置（`*dev.yaml`、`*-prod.yaml`）、数据库脚本（`*.sql`）、文档（`*.md`，本 README 除外）、测试（`**/test`）、构建产物与压缩包。
- 开源许可证见 [LICENSE](./LICENSE)。
