# 商城系统（Mall-Master）帮助文档

---

## 一、项目概述

**Mall-Master** 是一个基于 Spring Boot 3 的 B2C 电商平台系统，包含三个独立服务：

- **mall-admin（8080）**：后台管理系统，面向运营人员，负责商品、品牌、分类、订单、会员管理等
- **mall-portal（8085）**：门户系统（C端），面向消费者，提供商品浏览、购物车、下单、支付、个人中心等
- **mall-search（8087）**：搜索服务，基于 Elasticsearch 提供商品全文检索能力

前端采用 Vue 技术栈（端口 5173），后端三个服务共享同一 MySQL 数据库。

---

## 二、技术栈

| 技术/框架 | 版本 | 用途 |
|-----------|------|------|
| JDK | 17 | 开发语言 |
| Spring Boot | 3.2.0 | 核心框架 |
| Spring Security | 6.2.0 | 权限认证框架 |
| MyBatis Plus | 3.5.5 | ORM 持久层框架（简化 CRUD） |
| MyBatis PageHelper | 1.3.0 | 分页插件 |
| Druid | 1.2.20 | 数据库连接池 |
| Redis | 3.2.0 | 缓存、限流、秒杀库存 |
| JWT (jjwt) | 0.12.3 | 无状态身份认证令牌 |
| Elasticsearch | — | 商品全文检索 |
| RabbitMQ | — | 商品数据异步同步到 ES |
| Alibaba Cloud OSS | 3.17.1 | 对象存储（图片上传） |
| Alipay SDK | 4.39.218 | 支付宝沙箱支付 |
| Knife4j | 4.5.0 | API 在线文档（OpenAPI 3 / Jakarta） |
| Hutool | 5.8.24 | Java 工具库 |
| Lombok | 1.18.30 | 简化代码 |
| Spring Security Crypto | — | BCrypt 密码加密 |
| Apache POI | — | Excel 导出 |

### 数据库

| 组件 | 说明 |
|------|------|
| MySQL | 主数据库（`mall_master`），三个服务共享 |
| Redis | 三个服务各用独立 database（2/3/4） |
| Elasticsearch | 全文搜索引擎，索引 `mall_product` |
| RabbitMQ | 消息队列，异步同步商品数据 |

---

## 三、项目结构

```
mall-master/
├── pom.xml                          # 父 POM（7 模块）
├── mall-common/                      # 公共模块
│   └── src/main/java/com/wsh/hpu/common/
│       ├── Api/                     # 统一响应封装（Result、PageResult）
│       ├── constant/                # 常量（消息提示等）
│       ├── exception/               # 自定义异常
│       ├── properties/              # 配置属性类（JWT、OSS）
│       └── utils/                   # 工具类（OSS、密码加密）
├── mall-mbg/                        # MyBatis Generator 模块
├── mall-security/                   # 安全认证模块（Spring Security + JWT）
│   └── src/main/java/com/wsh/hpu/security/
│       ├── filter/                  # JWT 认证过滤器
│       ├── handle/                  # 认证失败/无权限处理
│       ├── token/                   # JWT Token 工具类
│       └── user/                    # 用户详情加载器
├── mall-pojo/                       # 数据传输对象模块
│   └── src/main/java/com/wsh/hpu/pojo/
│       ├── dto/admin/              # 管理端请求 DTO
│       ├── dto/user/               # 用户端请求 DTO
│       ├── entity/admin/           # 管理端实体（品牌、商品、分类、订单等）
│       ├── entity/user/            # 用户端实体（会员、地址、购物车等）
│       └── vo/admin/ / vo/user/    # 响应视图对象
├── mall-admin/                      # 后台管理服务（端口 8080）
│   └── src/main/java/com/wsh/hpu/admin/
│       ├── config/                  # 配置类（OSS、Redis、MyBatis Plus）
│       ├── controller/              # 10 个控制器
│       ├── mapper/                  # MyBatis Mapper
│       ├── service/                 # 业务逻辑接口
│       └── service/Impl/            # 业务逻辑实现
├── mall-portal/                     # 门户服务（端口 8085）
│   └── src/main/java/com/wsh/hpu/portal/
│       ├── config/                  # 配置类
│       ├── controller/              # 9 个控制器
│       ├── mapper/                  # MyBatis Mapper
│       ├── service/                 # 业务逻辑
│       └── service/Impl/
└── mall-search/                     # 搜索服务（端口 8087）
    └── src/main/java/com/wsh/hpu/search/
        ├── config/                  # Elasticsearch、RabbitMQ 配置
        ├── controller/              # 搜索接口
        ├── document/                # ES 文档模型（EsProduct）
        ├── dto/                     # 搜索参数 DTO
        ├── RabbitListen/            # RabbitMQ 消息监听器
        ├── repository/              # ES 数据仓库
        ├── service/                 # 搜索业务
        └── vo/                      # 响应对象
```

---

## 四、数据库设计

### 核心数据表（以 MySQL `mall_master` 库为例）

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| ums_admin | 后台管理员 | id, username, password, status, create_time |
| ums_member | 会员（用户） | id, username, password, phone, nickname, status, gender |
| ums_member_level | 会员等级 | id, name, growth_point, comment |
| pms_brand | 商品品牌 | id, name, logo, description, show_status, sort |
| pms_product_category | 商品分类（支持多级） | id, parent_id, name, level, icon, show_status, sort |
| pms_product | 商品SPU | id, brand_id, product_category_id, name, price, stock, publish_status |
| pms_sku_stock | 商品SKU库存 | id, product_id, sku_code, price, stock, sp_data(JSON) |
| oms_cart_item | 购物车 | id, member_id, product_id, product_sku_id, quantity |
| oms_order | 订单 | id, member_id, order_sn, total_amount, pay_type, status, note |
| oms_order_item | 订单明细 | id, order_id, product_id, product_sku_id, quantity, real_amount |
| ums_member_receive_address | 会员收货地址 | id, member_id, name, phone, province, city, detail_address |
| oms_company_address | 公司发货地址 | id, address_name, name, phone, send_status, receive_status |
| oms_order_setting | 订单设置（超时时间） | id, normal_order_overtime, confirm_overtime |

### 状态枚举

**商品上下架** (`pms_product.publish_status`): 0=下架, 1=上架
**订单状态** (`oms_order.status`): 0=待付款, 1=待发货, 2=已发货, 3=已完成, 4=已关闭, 5=无效订单
**支付方式** (`oms_order.pay_type`): 0=未支付(或在线支付), 1=支付宝

---

## 五、三个服务详解

### 5.1 mall-admin（后台管理服务）— 端口 8080

#### 模块职责
- 品牌管理、商品分类管理、商品管理
- 订单管理、会员管理
- 订单设置（超时时间配置）
- 公司地址管理
- 文件上传（OSS）

#### 核心接口

| 模块 | 路径前缀 | 权限标识 | 核心功能 |
|------|----------|----------|----------|
| 管理员 | `/admin/admin` | — | 登录、个人信息、权限列表 |
| 品牌 | `/admin/brand` | `pms:brand:manage` | 列表、增删改、显示状态管理 |
| 商品分类 | `/admin/productCategory` | `pms:category:manage` | 分类树、增删改、显示/导航状态 |
| 商品 | `/admin/product` | `pms:product:create/list/update/publish/delete` | CRUD、上下架、删除状态、重建ES索引 |
| SKU库存 | `/admin/skuStock` | — | 商品规格管理 |
| 订单 | `/admin/order` | `oms:order:view` | 分页查询、发货、关闭、删除、修改地址/备注 |
| 会员 | `/admin/member` | — | 会员管理 |
| 订单设置 | `/admin/orderSetting` | — | 超时时间配置 |
| 公司地址 | `/admin/companyAddress` | — | 发货地址管理 |
| 文件上传 | `/admin/upload` | — | 图片上传至 OSS |

#### 认证方式
使用 **Spring Security** + **JWT**，通过 `@PreAuthorize("hasAuthority('xxx')")` 做细粒度权限控制。

### 5.2 mall-portal（门户服务）— 端口 8085

#### 模块职责
- 会员注册/登录（手机号+验证码、账号密码）
- 商品浏览（品牌、分类、SKU）
- 购物车管理
- 订单管理（下单、支付、取消、确认收货、删除）
- 地址管理
- **秒杀系统**
- **支付宝沙箱支付**

#### 核心接口

| 模块 | 路径前缀 | 核心功能 |
|------|----------|----------|
| 会员认证 | `/sso` | 注册、登录（账号密码/手机验证码）、获取验证码、修改密码、刷新token |
| 会员 | `/member` | 个人信息、收货地址 CRUD、设置默认地址 |
| 品牌 | `/brand` | 品牌列表（支持分页/推荐） |
| 商品分类 | `/productCategory` | 分类列表（带商品数量统计） |
| 商品 | `/product` | 商品详情、新品/推荐/热销列表 |
| 购物车 | `/cartItem` | 添加/修改/删除/清空购物车 |
| 订单 | `/order` | 生成确认单、生成订单、支付、列表、详情、取消、确认收货、删除 |
| 文件上传 | `/upload` | 头像/图片上传 |
| 支付回调 | `/payNotify/alipay` | 支付宝异步通知 |

#### 秒杀系统 (`/seckill`)
- 秒杀下单：`POST /seckill/place`，传入 `skuId`、`quantity`、`idempotentKey`（幂等键）
- 库存预热：`POST /seckill/admin/preheat/{skuId}`，将库存预加载到 Redis
- 基于 Redis + 幂等键实现防超卖

#### 短信验证码限流（三层保护）
1. **IP 限流**：同一 IP 每分钟最多 3 次
2. **手机号限流**：同一手机号 60 秒内只能发一次
3. **每日限流**：同一手机号每天最多 10 条
- 全部通过 Redis 实现，自动过期

#### 认证方式
基于 Spring Security + JWT，使用 `Authorization` 请求头传递令牌。

### 5.3 mall-search（搜索服务）— 端口 8087

#### 模块职责
- 基于 Elasticsearch 的商品全文检索
- 支持关键词搜索、品牌/分类过滤、价格排序
- 通过 RabbitMQ 异步同步 MySQL 商品数据到 ES

#### 核心接口

| 路径 | 方法 | 功能 |
|------|------|------|
| `/search/product` | GET | 商品搜索（关键词、品牌、分类、排序、分页） |
| `/search/es/syncProduct` | POST | 同步单个商品到 ES（内部调用） |
| `/search/es/product/{id}` | DELETE | 从 ES 删除商品（内部调用） |
| `/search/es/batchSync` | POST | 批量同步商品到 ES（重建索引） |

#### ES 同步流程（异步架构）

```
mall-admin 修改商品
       │
       ▼
  发送 RabbitMQ 消息
  ├─ 路由键 product.sync → 同步/新增商品
  └─ 路由键 product.delete → 删除/下架商品
       │
       ▼
mall-search 监听队列（ProductSyncListener）
       │
       ▼
  操作 Elasticsearch（索引 mall_product）
```

**ES 索引设计**（`EsProduct` 文档）：
- 商品名称/副标题/关键字：使用 `ik_max_word` 分词器（细粒度索引）+ `ik_smart` 分词器（搜索）
- 品牌名称/分类名称：`Keyword` 类型（精确匹配、聚合过滤）
- 价格：`Double` 类型（范围查询、排序）
- 销量：`Integer` 类型（排序）
- 创建时间：`Date` 类型（按新品排序）

---

## 六、核心架构与设计亮点

### 6.1 Spring Security + JWT 认证流程

```
客户端请求 → JwtTokenInterceptor（过滤器）
    │
    ├─ 从请求头获取 Token
    ├─ 校验签名/过期时间
    ├─ 解析出用户 ID
    └─ 存入 SecurityContextHolder
          │
          ▼
    @PreAuthorize 注解进行权限校验
```

- 使用 `JwtTokenProvider` 统一管理 Token 的生成、解析、校验
- 管理端通过权限标识（如 `pms:brand:manage`）做细粒度控制
- 令牌刷新机制：`/sso/refreshToken`

### 6.2 MyBatis Plus 自动填充

使用 `@TableField(fill = FieldFill.INSERT)` 注解标记需要自动填充的字段，配合 `MyMetaObjectHandler` 统一处理 `create_time` 等公共字段的自动赋值。

### 6.3 三层限流防刷

短信验证码接口实现三级限流保护（IP / 手机号 / 每日），有效防止短信轰炸攻击。

### 6.4 秒杀系统设计

- 库存预热到 Redis，减轻数据库压力
- 幂等键（idempotentKey）防止重复下单
- Redis + Lua 脚本保证原子性操作

---

## 七、环境要求

| 组件 | 要求 | 用途 |
|------|------|------|
| JDK | 17 | 编译运行 |
| Maven | 3.8+ | 依赖管理 |
| MySQL | 8.0+ | 主数据库（`mall_master`） |
| Redis | 5.0+ | 缓存/限流/秒杀（三个服务分别用 db 2/3/4） |
| Elasticsearch | 7.x | 商品搜索（`http://localhost:9200`） |
| RabbitMQ | 3.x | 消息队列（商品同步） |
| IDE | IntelliJ IDEA | 推荐 |

---

## 八、快速启动步骤

### 步骤 1：导入项目

使用 IntelliJ IDEA 打开 `C:\Java_code\mall-master`，Maven 自动识别多模块项目。

### 步骤 2：创建数据库

```sql
CREATE DATABASE mall_master DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入 SQL 脚本（需自行准备，包含 ums_admin、ums_member、pms_brand、pms_product、pms_product_category、pms_sku_stock、oms_cart_item、oms_order 等表）。

### 步骤 3：准备中间件

| 服务 | 默认配置 | 说明 |
|------|----------|------|
| MySQL | localhost:3306, 用户 root, 密码 1234 | 创建 `mall_master` 数据库 |
| Redis | localhost:6379, 密码 1234 | 三个 service 分别使用 db 2/3/4 |
| Elasticsearch | localhost:9200 | 搜索服务依赖 |
| RabbitMQ | localhost:5672, 用户 guest, 密码 guest | 商品异步同步依赖 |

> 修改密码请编辑各模块的 `application-dev.yml`。

### 步骤 4：Maven 安装依赖

```bash
mvn clean install -DskipTests
```

### 步骤 5：依次启动三个服务

```bash
# 服务1：后台管理 — 端口 8080
cd mall-admin
mvn spring-boot:run

# 服务2：门户系统 — 端口 8085
cd mall-portal
mvn spring-boot:run

# 服务3：搜索服务 — 端口 8087
cd mall-search
mvn spring-boot:run
```

> **注意**：三个服务需要**分别独立启动**，必须按顺序确保 mall-admin 和 mall-portal 先启动，因为它们会向 RabbitMQ 发送商品同步消息。

### 步骤 6：访问 API 文档

| 服务 | 文档地址 |
|------|----------|
| 后台管理 | http://localhost:8080/doc.html |
| 门户系统 | http://localhost:8085/doc.html |
| 搜索服务 | http://localhost:8087/doc.html |

### 步骤 7：初始化数据

1. 访问管理端接口，创建管理员账号
2. 创建品牌、分类
3. 创建商品（自动同步到 ES）
4. 门户端注册会员，开始购物流程

---

## 九、主要接口速查

### 9.1 后台管理（/admin/*）

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 管理员 | `/admin/admin` | 登录、个人信息、权限列表 |
| 品牌 | `/admin/brand` | 品牌 CRUD、批量上下架 |
| 商品分类 | `/admin/productCategory` | 分类树、增删改、显示/导航状态 |
| 商品 | `/admin/product` | 商品 CRUD、上下架、删除、重建 ES 索引 |
| SKU 库存 | `/admin/skuStock` | 商品规格管理 |
| 订单 | `/admin/order` | 订单查询、批量发货/关闭/删除、修改备注 |
| 会员 | `/admin/member` | 会员管理 |
| 订单设置 | `/admin/orderSetting` | 超时时间配置 |
| 公司地址 | `/admin/companyAddress` | 发货地址管理 |
| 文件上传 | `/admin/upload` | 图片上传 |

### 9.2 门户系统（/user/* — 实际路径不同）

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 会员认证 | `/sso` | 注册、登录、验证码、修改密码、刷新令牌 |
| 会员 | `/member` | 个人信息、收货地址 CRUD |
| 品牌 | `/brand` | 品牌列表、推荐品牌 |
| 商品分类 | `/productCategory` | 分类列表（含商品数量） |
| 商品 | `/product` | 商品详情、新品/推荐/热销列表 |
| 购物车 | `/cartItem` | 购物车 CRUD |
| 订单 | `/order` | 生成订单、支付、列表、详情、取消、确认收货、删除 |
| 秒杀 | `/seckill` | 秒杀下单、库存预热 |
| 文件上传 | `/upload` | 头像/图片上传 |
| 支付回调 | `/payNotify/alipay` | 支付宝异步通知 |

### 9.3 搜索服务（/search/*）

| 路径 | 方法 | 功能 |
|------|------|------|
| `/search/product` | GET | 商品全文搜索 |
| `/search/es/syncProduct` | POST | 同步单个商品到 ES |
| `/search/es/product/{id}` | DELETE | 删除 ES 商品 |
| `/search/es/batchSync` | POST | 批量同步/重建索引 |

---

## 十、配置文件说明

### mall-admin（8080）— `application-dev.yml`

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `mall.datasource.*` | MySQL 连接 | host: localhost, db: mall_master |
| `mall.redis.database` | Redis 数据库编号 | 2 |
| `mall.alioss.*` | 阿里云 OSS | bucket: wsh-mall-master |
| `mall.rabbitmq.*` | RabbitMQ | host: localhost, 端口 5672 |
| `jwt.admin.admin-secret-key` | JWT 签名密钥 | — |
| `jwt.admin.admin-ttl` | Token 过期时间（毫秒） | 86400000（24h） |
| `jwt.admin.admin-token-name` | Token 请求头名称 | token |

### mall-portal（8085）— `application-dev.yml`

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `mall.datasource.*` | MySQL 连接 | 与 admin 共享 |
| `mall.redis.database` | Redis 数据库编号 | 3 |
| `mall.alioss.*` | 阿里云 OSS | bucket: wsh-mall-portal |
| `mall.alipay.*` | 支付宝沙箱 | AppID/私钥/公钥等（沙箱环境） |
| `jwt.admin.admin-secret-key` | JWT 签名密钥 | 与 admin 相同 |
| `jwt.admin.admin-token-name` | Token 请求头名称 | Authorization |

### mall-search（8087）— `application-dev.yml`

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `mall.redis.database` | Redis 数据库编号 | 4 |
| `mall.elasticsearch.uris` | ES 连接地址 | http://localhost:9200 |
| `mall.rabbitmq.*` | RabbitMQ 连接 | host: localhost, 端口 5672 |

### mall-security（无独立端口）

安全模块作为 jar 依赖被 admin 和 portal 引用，提供统一的 JWT 认证过滤器和 Spring Security 配置。

---

## 十一、开发规范

1. **统一响应**：所有接口返回 `Result<T>` 对象，包含 `code`、`msg`、`data` 字段
2. **分页**：使用 `PageResult` 统一封装分页数据（`total` + `list`）
3. **权限控制**：管理端使用 `@PreAuthorize("hasAuthority('xxx')")` 注解，细粒度控制接口访问
4. **密码加密**：使用 BCrypt 加密（`PasswordEncoderUtil`），不存储明文密码
5. **MyBatis Plus 注解**：实体类使用 `@TableName`、`@TableId`、`@TableField` 注解
6. **公共字段填充**：使用 `@TableField(fill = FieldFill.INSERT)` 自动填充创建时间
7. **统一异常处理**：`BaseException` 全局捕获
8. **参数校验**：使用 Jakarta Validation（`@Valid`、`@NotBlank`、`@NotNull` 等）

---

## 十二、常见问题

**Q1: 三个服务都要启动吗？**
> 开发阶段建议三个都启动。如果只做后台管理，启动 mall-admin 即可。如果需要搜索功能，还需启动 mall-search。门户功能需要 mall-portal。

**Q2: 如何初始化管理员账号？**
> 启动 mall-admin 后，可通过接口 `/admin/admin/register` 创建第一个管理员账号（如果提供了注册接口），或直接通过 SQL 插入 `ums_admin` 表。

**Q3: ES 索引如何创建？**
> 方式一：启动 mall-search 后调用 `/admin/product/rebuildEs` 全量重建索引。
> 方式二：创建/修改/删除商品时，mall-admin 会自动通过 RabbitMQ 发送消息，mall-search 监听并同步到 ES。

**Q4: 支付宝支付如何测试？**
> 项目使用支付宝**沙箱环境**，需在支付宝开放平台申请沙箱账号。配置在 `application-dev.yml` 中，回调地址为 ngrok 提供的公网地址。

**Q5: 短信验证码是真实发送吗？**
> 当前为开发模式，验证码仅打印在日志中，未实际调用短信网关。集成阿里云短信服务后可替换真实发送逻辑。

**Q6: 密码在哪里修改？**
> 各模块的 `application-dev.yml` 中包含数据库密码和 Redis 密码。JWT 密钥配置在 `jwt.admin.admin-secret-key`。

**Q7: 秒杀功能如何使用？**
> 先通过 `/seckill/admin/preheat/{skuId}` 预热库存到 Redis，再通过 `/seckill/place` 下单。每次下单需传入唯一的 `idempotentKey` 防止重复提交。

**Q8: 前端端口是多少？**
> 前端地址为 `http://localhost:5173`（Vue 开发服务器），支付成功回调页面在此端口下。

---

## 十三、部署说明

### 打包

```bash
mvn clean package -DskipTests
```

### 分别部署三个服务

```bash
# mall-admin
java -jar mall-admin/target/mall-admin-1.0-SNAPSHOT.jar --spring.profiles.active=prod

# mall-portal
java -jar mall-portal/target/mall-portal-1.0-SNAPSHOT.jar --spring.profiles.active=prod

# mall-search
java -jar mall-search/target/mall-search-1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

生产环境需额外添加 `application-prod.yml` 配置生产数据库、Redis、ES 地址等。

---
日期：2026年7月1日
