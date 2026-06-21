# Mall Master 电商系统

一个功能完整的分布式电商系统，采用微服务架构设计，支持商品管理、订单处理、会员系统、支付集成、商品搜索等核心电商功能。

## 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      Mall Master                          │
├─────────────────────────────────────────────────────────────┤
│  mall-admin    │  mall-portal   │  mall-search            │
│  (后台管理)    │  (前台购物)    │  (Elasticsearch搜索)    │
├─────────────────────────────────────────────────────────────┤
│  mall-common  │  mall-security │  mall-pojo              │
│  (公共模块)    │  (安全认证)    │  (数据对象)            │
└─────────────────────────────────────────────────────────────┘
```

## 技术栈

- **后端框架**: Spring Boot 2.7.x
- **持久层**: MyBatis Plus
- **缓存**: Redis + BloomFilter
- **搜索引擎**: Elasticsearch
- **消息队列**: RabbitMQ
- **安全认证**: JWT
- **文件存储**: 阿里云 OSS
- **支付**: 支付宝

## 模块介绍

### mall-admin 后台管理系统
后台管理模块，提供完整的电商管理功能：

- **用户管理**: 管理员注册、登录、权限管理
- **商品管理**: 商品 CRUD、上下架、SKU 库存管理
- **品牌管理**: 品牌 CRUD、缓存优化
- **分类管理**: 商品分类、树形结构
- **订单管理**: 订单查询、发货、关闭、删除
- **会员等级**: 会员等级配置
- **文件上传**: 阿里云 OSS 文件上传

### mall-portal 前台购物系统
面向消费者的购物模块：

- **会员认证**: 注册、登录、短信验证码
- **购物车**: 添加、修改数量、删除、清空
- **订单系统**: 生成订单、支付、取消、确认收货
- **收货地址**: 地址管理、默认地址设置
- **品牌展示**: 推荐品牌、品牌商品列表
- **商品搜索**: 多条件商品搜索
- **秒杀系统**: 分布式锁、BloomFilter 防超卖

### mall-search 搜索服务
基于 Elasticsearch 的商品搜索服务：

- 商品全文搜索
- 多条件筛选（分类、品牌、价格区间）
- 排序（销量、价格）
- 分页查询
- 商品同步（RabbitMQ 消息队列）

### mall-common 公共模块
- 统一响应结果封装
- 全局异常处理
- JWT 配置属性
- OSS 配置属性
- 支付宝支付集成
- 工具类（JWT、密码编码、BloomFilter）

### mall-security 安全模块
- JWT Token 生成与验证
- Token 拦截器
- 用户认证与授权
- 安全工具类

### mall-pojo 数据对象
- DTO 数据传输对象
- VO 视图对象
- Entity 实体类

## 核心特性

### 高并发处理
- Redis 缓存 + BloomFilter 二级过滤
- 分布式锁保障库存一致性
- 消息队列异步处理
- 订单防重复提交（幂等性保障）

### 性能优化
- 多级缓存策略（本地 + Redis）
- 热点数据预热
- 分布式锁解决缓存击穿
- 懒加载与预加载结合

### 安全机制
- JWT 无状态认证
- Token 失效与刷新
- 密码 BCrypt 加密
- 接口权限控制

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
# 公共配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mall
    username: root
    password: your_password
  redis:
    host: localhost
    port: 6379
  rabbitmq:
    host: localhost
    port: 5672

# JWT 配置
jwt:
  admin:
    secret-key: your_secret_key
    ttl: 3600000
    token-name: token
  member:
    secret-key: your_secret_key
    ttl: 604800000

# 阿里云 OSS
aliyun:
  oss:
    endpoint: oss-cn-beijing.aliyuncs.com
    access-key-id: your_access_key
    access-key-secret: your_secret
    bucket-name: your_bucket

# 支付宝
alipay:
  app-id: your_app_id
  pid: your_pid
  private-key: your_private_key
  alipay-public-key: alipay_public_key
  gateway-url: https://openapi.alipay.com/gateway.do
```

### 启动顺序

1. **mall-search** - 搜索服务（依赖 Elasticsearch）
2. **mall-admin** - 后台管理服务
3. **mall-portal** - 前台购物服务

### 端口配置

| 模块 | 端口 |
|------|------|
| mall-admin | 8081 |
| mall-portal | 8082 |
| mall-search | 8087 |

## API 概览

### 后台管理 API (/admin)

```
用户管理:
POST   /admin/register     用户注册
POST   /admin/login        用户登录
GET    /admin/info         获取用户信息
POST   /admin/logout       用户登出
GET    /admin/list         用户列表
GET    /admin/{id}         获取单个用户
POST   /admin/update/{id} 更新用户
DELETE /admin/delete/{id} 删除用户

商品管理:
POST   /admin/product/create     创建商品
GET    /admin/product/list        商品列表
GET    /admin/product/updateInfo/{id} 查询商品
PUT    /admin/product/update/{id}   更新商品
PUT    /admin/product/update/publishStatus 批量上下架
POST   /admin/product/rebuildEs    重建ES索引

品牌管理:
GET    /admin/brand/listAll       获取所有品牌
GET    /admin/brand/list           品牌分页列表
POST   /admin/brand/create         添加品牌
PUT    /admin/brand/update/{id}    修改品牌
DELETE /admin/brand/delete/{id}     删除品牌

分类管理:
GET    /admin/productCategory/list/{parentId}     分页查询
GET    /admin/productCategory/list/withChildren   获取分类树
POST   /admin/productCategory/create             添加分类
PUT    /admin/productCategory/update/{id}        修改分类
DELETE /admin/productCategory/delete/{id}        删除分类

订单管理:
GET    /admin/order/list              订单列表
GET    /admin/order/{id}              订单详情
POST   /admin/order/update/delivery   批量发货
POST   /admin/order/update/close        批量关闭订单
DELETE /admin/order/delete            批量删除
```

### 前台购物 API (/sso, /cart, /order)

```
会员认证:
POST   /sso/register        会员注册
GET    /sso/getAuthCode     发送验证码
POST   /sso/login           会员登录
GET    /sso/info            会员信息
PUT    /sso/updatePassword   修改密码

购物车:
POST   /cart/add            添加购物车
GET    /cart/list           购物车列表
PUT   /cart/update/quantity 更新数量
DELETE /cart/delete        批量删除
DELETE /cart/clear         清空购物车

订单:
GET    /order/idempotentToken      获取幂等键
POST   /order/generateConfirmOrder 生成确认订单
POST   /order/generateOrder       生成订单
POST   /order/pay/{orderId}      发起支付
GET    /order/list              订单列表
GET    /order/detail/{orderId}  订单详情
PUT    /order/cancelUserOrder/{orderId} 取消订单
PUT    /order/confirmReceiveOrder/{orderId} 确认收货
DELETE /order/deleteOrder/{orderId} 删除订单
```

### 搜索 API (/search)

```
GET  /search/product    商品搜索
POST /search/es/syncProduct   同步到ES
DELETE /search/es/product/{id} 从ES删除
POST /search/es/batchSync     批量同步
```

## 数据库表

### 核心业务表

- `ums_admin` - 管理员表
- `ums_member` - 会员表
- `ums_member_level` - 会员等级表
- `ums_member_receive_address` - 收货地址表
- `pms_brand` - 品牌表
- `pms_product` - 商品表
- `pms_product_category` - 商品分类表
- `pms_sku_stock` - SKU 库存表
- `oms_order` - 订单表
- `oms_order_item` - 订单明细表
- `oms_order_setting` - 订单设置表
- `oms_cart_item` - 购物车表
- `oms_company_address` - 公司地址表

## 目录结构

```
mall-master/
├── mall-admin/                    # 后台管理模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/admin/
│   │       ├── config/           # 配置类
│   │       ├── controller/       # 控制器
│   │       ├── service/           # 业务逻辑
│   │       ├── mapper/           # 数据访问
│   │       └── client/           # Feign 客户端
│   └── src/main/resources/
│       └── mapper/               # MyBatis 映射文件
├── mall-portal/                   # 前台购物模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/portal/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── mapper/
│   │       ├── runner/          # 启动器
│   │       └── task/             # 定时任务
├── mall-search/                   # 搜索服务模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/search/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── document/
│   │       ├── dto/
│   │       ├── vo/
│   │       └── RabbitListen/
├── mall-common/                   # 公共模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/common/
│   │       ├── Api/             # 统一响应
│   │       ├── config/          # 配置
│   │       ├── constant/        # 常量
│   │       ├── context/         # 上下文
│   │       ├── exception/       # 异常处理
│   │       ├── payment/         # 支付
│   │       ├── properties/      # 配置属性
│   │       └── utils/            # 工具类
├── mall-security/                # 安全模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/security/
│   │       ├── filter/         # 过滤器
│   │       ├── handle/          # 处理器
│   │       ├── token/          # Token 提供者
│   │       ├── user/           # 用户详情
│   │       └── util/            # 工具类
├── mall-pojo/                     # 数据对象模块
│   ├── src/main/java/
│   │   └── com/wsh/hpu/pojo/
│   │       ├── dto/            # 数据传输对象
│   │       ├── entity/        # 实体类
│   │       └── vo/            # 视图对象
└── pom.xml                        # 父 POM
```

## 常见问题

### 1. 启动失败
检查 MySQL、Redis、Elasticsearch、RabbitMQ 服务是否已启动。

### 2. 支付功能无法使用
需要在支付宝开放平台申请应用并配置相关密钥。

### 3. 文件上传失败
检查阿里云 OSS 配置是否正确，Bucket 权限是否设置。

## 许可证

本项目仅供学习交流使用。