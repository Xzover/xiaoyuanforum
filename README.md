# ForumHub——校园互动社区平台

> 从课设 CRUD 到高并发微服务架构的升级之路

---

## 项目简介

面向高校师生的社区论坛系统，支持帖子发布、分类浏览、评论互动、点赞等功能。

**技术栈：** Spring Boot 3.5.9 | MySQL | Redis | RabbitMQ | JUC | MyBatis | JWT | Vue 3

---

## 改造历程

本项目最初为课设基础的 CRUD 系统，后续围绕高并发场景进行了四个阶段的优化改造：

### 阶段一：Redis 缓存加速

**背景：** 首页热门帖子、分类列表每次请求直查 MySQL，并发高时数据库压力大。

**改造内容：**
- 热门帖子、帖子详情、分类列表加入 Redis 缓存，设置 TTL 过期
- 缓存空值防止缓存穿透（恶意请求不存在的 ID）
- 基于 Redis setIfAbsent 实现分布式锁，热点数据过期时仅单线程重建缓存

### 阶段二：RabbitMQ 异步解耦

**背景：** 点赞、评论等操作需同步等待数据库写入，高峰期接口响应慢。

**改造内容：**
- 引入 RabbitMQ，点赞/评论接口改为异步处理，生产者发消息即返回
- 消费者手动 ACK + 重试机制保证数据最终一致性
- 独立部署 RabbitMQ（Docker）

### 阶段三：JUC 并发安全改造

**背景：** 浏览量高频更新直接操作数据库，高并发下统计不准确。

**改造内容：**
- JUC 线程池异步处理浏览量写请求，避免阻塞主线程
- Redis 分布式锁防止重复点赞
- JUC 原子类优化统计计数

### 阶段四：微服务架构改造（进行中）

**目标：** 将单体拆分为用户、帖子、评论三个独立微服务。

**计划：**
- Nacos 服务注册与发现
- Spring Cloud Gateway 统一路由 + JWT 鉴权
- OpenFeign 服务间远程调用

---

## 项目结构

```
forum-server/
├── src/main/java/com/example/
│   ├── common/config/       # RedisConfig、RabbitMQConfig
│   ├── controller/           # 接口层
│   ├── service/              # 业务层
│   ├── mapper/               # 数据访问层
│   ├── entity/               # 实体类
│   ├── mq/                   # MQ 消费者
│   ├── utils/                # 工具类
│   └── exception/            # 异常处理
├── src/main/resources/
│   ├── mapper/               # MyBatis XML
│   └── application.yml       # 配置
└── pom.xml
```

---

## 启动方式

```bash
# 启动 Redis（Docker）
docker run -d --name redis -p 6379:6379 redis:7

# 启动 RabbitMQ
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:management

# 启动项目
mvn spring-boot:run
```

---

## Skill Stack

| Category | Technologies |
|----------|-------------|
| 框架 | Spring Boot, Spring Cloud, MyBatis |
| 中间件 | Redis, RabbitMQ |
| 并发 | JUC, ThreadPool, CompletableFuture |
| 数据库 | MySQL |
| 前端 | Vue 3, Element Plus |
| 工具 | Docker, Git, Maven |

---

## License

MIT
