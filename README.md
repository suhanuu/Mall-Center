# Mall-Master 商城系统

Mall-Master 是一个基于 Spring Boot 构建的分布式微服务商城系统，采用前后端分离架构，支持完整的电商业务流程。

## 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                         Mall-Master                             │
├─────────────┬─────────────┬─────────────┬─────────────┬─────────────┤
│ mall-admin │ mall-portal│ mall-search │mall-security│ mall-common │
│  (后台管理) │  (前台用户) │  (搜索服务)  │  (安全模块)  │  (公共模块)  │
└─────────────┴─────────────┴─────────────┴─────────────┴─────────────┘
```

## 模块介绍

| 模块 | 端口 | 描述 |
|------|------|------|
| mall-admin | 8080 | 后台管理系统，管理商品、订单、用户等 |
| mall-portal | 8081 | 前台门户系统，面向终端用户 |
| mall-search | 8087 | 搜索服务，基于 Elasticsearch |

## 技术栈

- **后端框架**: Spring Boot 2.7.x
- **持久层**: MyBatis Plus
- **数据库**: MySQL
- **缓存**: Redis
- **搜索引擎**: Elasticsearch
- **消息队列**: RabbitMQ
- **安全**: Spring Security + JWT
- **支付**: 支付宝
- **文件存储**: 阿里云 OSS

## 核心功能

### 后台管理 (mall-admin)

- ✅ 用户管理 - 管理员账号的注册、登录、权限管理
- ✅ 商品管理 - 商品的 CRUD、上下架、SKU 库存管理
- ✅ 品牌管理 - 商品品牌管理，带 Redis 缓存
- ✅ 分类管理 - 商品分类管理，树形结构
- ✅ 订单管理 - 订单查询、发货、关闭、删除
- ✅ 会员等级 - 会员等级配置

### 前台门户 (mall-portal)

- ✅ 用户模块 - 注册、登录、短信验证码
- ✅ 购物车 - 购物车增删改查
- ✅ 订单模块 - 生成订单、支付、取消、确认收货
- ✅ 收货地址 - 收货地址管理
- ✅ 商品浏览 - 商品搜索、详情查看
- ✅ 品牌推荐 - 推荐品牌列表
- ✅ 秒杀系统 - 限时秒杀，高并发支持

### 搜索服务 (mall-search)

- ✅ 商品搜索 - 基于 Elasticsearch 的全文搜索
- ✅ 商品同步 - 增量同步商品数据到 ES
- ✅ 关键词搜索 - 支持多种过滤条件

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Redis 5.0+
- Elasticsearch 7.x
- RabbitMQ 3.8+

### 配置说明

各模块配置文件位于 `src/main/resources/application.yml`：

```yaml
# 主要配置项
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mall
    username: root
    password: root
  redis:
    host: localhost
    port: 6379
  rabbitmq:
    host: localhost
    port: 5672
  elasticsearch:
    uris: http://localhost:9200

jwt:
  admin:
    secretKey: your-secret-key
    ttl: 3600000
    tokenName: token
    
aliyun:
  oss:
    endpoint: oss-cn-beijing.aliyuncs.com
    accessKeyId: your-key
    accessKeySecret: your-secret
    bucketName: your-bucket

alipay:
  appId: your-app-id
  pid: your-pid
  privateKey: your-private-key
```

### 编译运行

```bash
# 克隆项目
git clone https://gitee.com/suhano/mall-master.git
cd mall-master

# 编译项目
mvn clean install -DskipTests

# 启动各模块（按顺序）
java -jar mall-admin/target/mall-admin.jar
java -jar mall-portal/target/mall-portal.jar
java -jar mall-search/target/mall-search.jar
```

### Docker 部署

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:5.7
    ports:
      - "3306:3306"
  
  redis:
    image: redis:5.0
    ports:
      - "6379:6379"
  
  elasticsearch:
    image: elasticsearch:7.17.0
    ports:
      - "9200:9200"
  
  rabbitmq:
    image: rabbitmq:3.8-management
    ports:
      - "5672:5672"
      - "15672:15672"
```

## API 文档

启动服务后，访问 Swagger 文档：

- 后台管理: `http://localhost:8080/swagger-ui/index.html`
- 前台门户: `http://localhost:8081/swagger-ui/index.html`

## 核心流程

### 用户购物流程

```
浏览商品 → 加入购物车 → 生成订单 → 发起支付 → 支付成功 → 发货 → 确认收货
```

### 秒杀流程

```
预热库存 → 缓存预热 → 限流防刷 → 异步下单 → 支付回调 → 库存扣减
```

## 数据库表

核心业务表：

- `ums_admin` - 管理员表
- `ums_member` - 会员表
- `pms_brand` - 品牌表
- `pms_product` - 商品表
- `pms_product_category` - 商品分类表
- `pms_sku_stock` - SKU 库存表
- `oms_order` - 订单表
- `oms_order_item` - 订单明细表
- `oms_cart_item` - 购物车表
- `ums_member_receive_address` - 收货地址表

## 性能优化

- ✅ Redis 缓存 - 商品、品牌、分类数据缓存
- ✅ Bloom Filter - 防止缓存穿透
- ✅ 分布式锁 - 库存扣减、秒杀防超卖
- ✅ 异步处理 - 订单超时取消、库存同步
- ✅ 幂等设计 - 防止重复提交

## 目录结构

```
mall-master/
├── mall-admin/          # 后台管理服务
│   ├── src/main/java/
│   │   └── com/wsh/hpu/admin/
│   │       ├── config/     # 配置类
│   │       ├── controller/  # 控制器
│   │       ├── service/    # 业务逻辑
│   │       ├── mapper/     # 数据访问
│   │       └── client/    # 远程调用
├── mall-portal/         # 前台门户服务
├── mall-search/        # 搜索服务
├── mall-common/        # 公共模块
├── mall-security/     # 安全模块
├── mall-pojo/         # 实体类
└── pom.xml            # 父 POM
```

## 许可证

本项目仅供学习参考，禁止商业使用。

## 鸣谢

感谢以下开源项目：

- Spring Boot
- MyBatis Plus
- Elasticsearch
- Redis