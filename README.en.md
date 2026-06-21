# Mall Master E-commerce System

A fully-featured distributed e-commerce system designed with a microservices architecture, supporting core e-commerce functionalities such as product management, order processing, membership system, payment integration, and product search.

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Mall Master                          │
├─────────────────────────────────────────────────────────────┤
│  mall-admin    │  mall-portal   │  mall-search            │
│  (Backend Admin)│ (Frontend Shopping) │ (Elasticsearch Search) │
├─────────────────────────────────────────────────────────────┤
│  mall-common  │  mall-security │  mall-pojo              │
│  (Common Module)│ (Security Auth) │ (Data Objects)         │
└─────────────────────────────────────────────────────────────┘
```

## Technology Stack

- **Backend Framework**: Spring Boot 2.7.x
- **Persistence Layer**: MyBatis Plus
- **Caching**: Redis + BloomFilter
- **Search Engine**: Elasticsearch
- **Message Queue**: RabbitMQ
- **Security Authentication**: JWT
- **File Storage**: Alibaba Cloud OSS
- **Payment**: Alipay

## Module Overview

### mall-admin Backend Management System
The backend management module providing comprehensive e-commerce management features:

- **User Management**: Admin registration, login, and permission management
- **Product Management**: CRUD operations, listing/unlisting, SKU inventory management
- **Brand Management**: Brand CRUD, cache optimization
- **Category Management**: Product categorization with tree structure
- **Order Management**: Order querying, shipping, closing, deletion
- **Membership Levels**: Configuration of membership tiers
- **File Upload**: Alibaba Cloud OSS file upload

### mall-portal Frontend Shopping System
The consumer-facing shopping module:

- **Membership Authentication**: Registration, login, SMS verification code
- **Shopping Cart**: Add items, modify quantities, delete, clear cart
- **Order System**: Generate orders, payment, cancellation, confirm receipt
- **Shipping Address**: Address management, set default address
- **Brand Display**: Recommended brands, brand product listings
- **Product Search**: Multi-condition product search
- **Flash Sale System**: Distributed locks, BloomFilter to prevent overselling

### mall-search Search Service
Product search service based on Elasticsearch:

- Full-text product search
- Multi-condition filtering (category, brand, price range)
- Sorting (sales volume, price)
- Pagination
- Product synchronization via RabbitMQ message queue

### mall-common Common Module
- Unified response result encapsulation
- Global exception handling
- JWT configuration properties
- OSS configuration properties
- Alipay payment integration
- Utility classes (JWT, password encoding, BloomFilter)

### mall-security Security Module
- JWT token generation and validation
- Token interceptor
- User authentication and authorization
- Security utility classes

### mall-pojo Data Objects
- DTO (Data Transfer Objects)
- VO (View Objects)
- Entity classes

## Core Features

### High-Concurrency Handling
- Redis cache + BloomFilter two-level filtering
- Distributed locks to ensure inventory consistency
- Asynchronous processing via message queues
- Order duplicate submission prevention (idempotency guarantee)

### Performance Optimization
- Multi-level caching strategy (local + Redis)
- Hot data preheating
- Distributed locks to prevent cache penetration
- Combined lazy loading and preloading

### Security Mechanisms
- Stateless JWT authentication
- Token invalidation and refresh
- Password encryption with BCrypt
- Interface permission control

## Quick Start

### Environment Requirements
- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Redis 5.0+
- Elasticsearch 7.x
- RabbitMQ 3.8+

### Configuration Details

Configuration files for each module are located at `src/main/resources/application.yml`:

```yaml
# Common Configuration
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

# JWT Configuration
jwt:
  admin:
    secret-key: your_secret_key
    ttl: 3600000
    token-name: token
  member:
    secret-key: your_secret_key
    ttl: 604800000

# Alibaba Cloud OSS
aliyun:
  oss:
    endpoint: oss-cn-beijing.aliyuncs.com
    access-key-id: your_access_key
    access-key-secret: your_secret
    bucket-name: your_bucket

# Alipay
alipay:
  app-id: your_app_id
  pid: your_pid
  private-key: your_private_key
  alipay-public-key: alipay_public_key
  gateway-url: https://openapi.alipay.com/gateway.do
```

### Startup Order

1. **mall-search** - Search service (depends on Elasticsearch)
2. **mall-admin** - Backend management service
3. **mall-portal** - Frontend shopping service

### Port Configuration

| Module | Port |
|--------|------|
| mall-admin | 8081 |
| mall-portal | 8082 |
| mall-search | 8087 |

## API Overview

### Backend Management API (/admin)

```
User Management:
POST   /admin/register     Register user
POST   /admin/login        Login user
GET    /admin/info         Get user info
POST   /admin/logout       Logout user
GET    /admin/list         List users
GET    /admin/{id}         Get single user
POST   /admin/update/{id}  Update user
DELETE /admin/delete/{id} Delete user

Product Management:
POST   /admin/product/create     Create product
GET    /admin/product/list        Product list
GET    /admin/product/updateInfo/{id} Get product info
PUT    /admin/product/update/{id}   Update product
PUT    /admin/product/update/publishStatus Batch update publish status
POST   /admin/product/rebuildEs    Rebuild ES index

Brand Management:
GET    /admin/brand/listAll       Get all brands
GET    /admin/brand/list           Paginated brand list
POST   /admin/brand/create         Add brand
PUT    /admin/brand/update/{id}    Update brand
DELETE /admin/brand/delete/{id}   Delete brand

Category Management:
GET    /admin/productCategory/list/{parentId}     Paginated query
GET    /admin/productCategory/list/withChildren   Get category tree
POST   /admin/productCategory/create             Add category
PUT    /admin/productCategory/update/{id}        Update category
DELETE /admin/productCategory/delete/{id}        Delete category

Order Management:
GET    /admin/order/list              Order list
GET    /admin/order/{id}              Order details
POST   /admin/order/update/delivery   Batch ship orders
POST   /admin/order/update/close      Batch close orders
DELETE /admin/order/delete            Batch delete orders
```

### Frontend Shopping API (/sso, /cart, /order)

```
Membership Authentication:
POST   /sso/register        Register member
GET    /sso/getAuthCode     Send verification code
POST   /sso/login           Login member
GET    /sso/info            Get member info
PUT    /sso/updatePassword   Change password

Shopping Cart:
POST   /cart/add            Add to cart
GET    /cart/list           Get cart list
PUT    /cart/update/quantity Update quantity
DELETE /cart/delete        Batch delete
DELETE /cart/clear         Clear cart

Orders:
GET    /order/idempotentToken      Get idempotent key
POST   /order/generateConfirmOrder Generate confirmed order
POST   /order/generateOrder       Generate order
POST   /order/pay/{orderId}      Initiate payment
GET    /order/list              Order list
GET    /order/detail/{orderId}  Order details
PUT    /order/cancelUserOrder/{orderId} Cancel order
PUT    /order/confirmReceiveOrder/{orderId} Confirm receipt
DELETE /order/deleteOrder/{orderId} Delete order
```

### Search API (/search)

```
GET  /search/product    Product search
POST /search/es/syncProduct   Sync to ES
DELETE /search/es/product/{id} Delete from ES
POST /search/es/batchSync     Batch sync
```

## Database Tables

### Core Business Tables

- `ums_admin` - Admin table
- `ums_member` - Member table
- `ums_member_level` - Member level table
- `ums_member_receive_address` - Shipping address table
- `pms_brand` - Brand table
- `pms_product` - Product table
- `pms_product_category` - Product category table
- `pms_sku_stock` - SKU stock table
- `oms_order` - Order table
- `oms_order_item` - Order item table
- `oms_order_setting` - Order settings table
- `oms_cart_item` - Shopping cart table
- `oms_company_address` - Company address table

## Directory Structure

```
mall-master/
├── mall-admin/                    # Backend Admin Module
│   ├── src/main/java/
│   │   └── com/wsh/hpu/admin/
│   │       ├── config/           # Configuration classes
│   │       ├── controller/       # Controllers
│   │       ├── service/          # Business logic
│   │       ├── mapper/           # Data access
│   │       └── client/           # Feign clients
│   └── src/main/resources/
│       └── mapper/               # MyBatis mapping files
├── mall-portal/                   # Frontend Shopping Module
│   ├── src/main/java/
│   │   └── com/wsh/hpu/portal/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── mapper/
│   │       ├── runner/          # Startup runners
│   │       └── task/             # Scheduled tasks
├── mall-search/                   # Search Service Module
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
├── mall-common/                   # Common Module
│   ├── src/main/java/
│   │   └── com/wsh/hpu/common/
│   │       ├── Api/             # Unified response
│   │       ├── config/          # Configuration
│   │       ├── constant/        # Constants
│   │       ├── context/         # Context
│   │       ├── exception/       # Exception handling
│   │       ├── payment/         # Payment
│   │       ├── properties/      # Configuration properties
│   │       └── utils/           # Utility classes
├── mall-security/                # Security Module
│   ├── src/main/java/
│   │   └── com/wsh/hpu/security/
│   │       ├── filter/         # Filters
│   │       ├── handle/          # Handlers
│   │       ├── token/          # Token providers
│   │       ├── user/           # User details
│   │       └── util/            # Utility classes
├── mall-pojo/                     # Data Objects Module
│   ├── src/main/java/
│   │   └── com/wsh/hpu/pojo/
│   │       ├── dto/            # Data transfer objects
│   │       ├── entity/        # Entity classes
│   │       └── vo/            # View objects
└── pom.xml                        # Parent POM
```

## Frequently Asked Questions

### 1. Startup Failure
Check whether MySQL, Redis, Elasticsearch, and RabbitMQ services are running.

### 2. Payment Function Not Working
You must apply for an application on the Alipay Open Platform and configure the corresponding keys.

### 3. File Upload Failure
Verify that Alibaba Cloud OSS configuration is correct and that the Bucket permissions are properly set.

## License

This project is intended solely for learning and communication purposes.