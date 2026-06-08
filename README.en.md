# Mall-Master E-commerce System

Mall-Master is a distributed microservice e-commerce system built on Spring Boot, employing a frontend-backend separation architecture and supporting a complete e-commerce business workflow.

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Mall-Master                             │
├─────────────┬─────────────┬─────────────┬─────────────┬─────────────┤
│ mall-admin │ mall-portal│ mall-search │mall-security│ mall-common │
│  (Admin)   │  (Frontend) │  (Search)   │  (Security) │  (Common)   │
└─────────────┴─────────────┴─────────────┴─────────────┴─────────────┘
```

## Module Introduction

| Module | Port | Description |
|--------|------|-------------|
| mall-admin | 8080 | Backend management system for managing products, orders, users, etc. |
| mall-portal | 8081 | Frontend portal system面向终端用户 |
| mall-search | 8087 | Search service based on Elasticsearch |

## Technology Stack

- **Backend Framework**: Spring Boot 2.7.x
- **Persistence Layer**: MyBatis Plus
- **Database**: MySQL
- **Cache**: Redis
- **Search Engine**: Elasticsearch
- **Message Queue**: RabbitMQ
- **Security**: Spring Security + JWT
- **Payment**: Alipay
- **File Storage**: Alibaba Cloud OSS

## Core Features

### Backend Management (mall-admin)

- ✅ User Management - Registration, login, and permission management for admin accounts
- ✅ Product Management - CRUD operations, listing/unlisting, SKU inventory management
- ✅ Brand Management - Brand management with Redis caching
- ✅ Category Management - Product category management with tree structure
- ✅ Order Management - Order querying, shipping, cancellation, deletion
- ✅ Member Level Configuration - Member tier settings

### Frontend Portal (mall-portal)

- ✅ User Module - Registration, login, SMS verification code
- ✅ Shopping Cart - Add, delete, update, and query cart items
- ✅ Order Module - Order generation, payment, cancellation, order confirmation
- ✅ Delivery Address Management - Manage shipping addresses
- ✅ Product Browsing - Product search and detail viewing
- ✅ Brand Recommendations - Recommended brand lists
- ✅ Flash Sale System - Time-limited flash sales with high-concurrency support

### Search Service (mall-search)

- ✅ Product Search - Full-text search powered by Elasticsearch
- ✅ Product Synchronization - Incremental synchronization of product data to Elasticsearch
- ✅ Keyword Search - Support for multiple filtering conditions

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
# Key Configuration Items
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

### Build and Run

```bash
# Clone the project
git clone https://gitee.com/suhano/mall-master.git
cd mall-master

# Build the project
mvn clean install -DskipTests

# Start each module (in order)
java -jar mall-admin/target/mall-admin.jar
java -jar mall-portal/target/mall-portal.jar
java -jar mall-search/target/mall-search.jar
```

### Docker Deployment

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

## API Documentation

After starting the services, access the Swagger documentation:

- Backend Management: `http://localhost:8080/swagger-ui/index.html`
- Frontend Portal: `http://localhost:8081/swagger-ui/index.html`

## Core Workflows

### User Purchase Flow

```
Browse Products → Add to Cart → Generate Order → Initiate Payment → Payment Successful → Ship Order → Confirm Receipt
```

### Flash Sale Flow

```
Inventory Preheating → Cache Preheating → Rate Limiting & Anti-Flooding → Asynchronous Order Placement → Payment Callback → Inventory Deduction
```

## Database Tables

Core Business Tables:

- `ums_admin` - Admin Table
- `ums_member` - Member Table
- `pms_brand` - Brand Table
- `pms_product` - Product Table
- `pms_product_category` - Product Category Table
- `pms_sku_stock` - SKU Inventory Table
- `oms_order` - Order Table
- `oms_order_item` - Order Item Table
- `oms_cart_item` - Cart Item Table
- `ums_member_receive_address` - Delivery Address Table

## Performance Optimization

- ✅ Redis Caching - Caching for products, brands, and categories
- ✅ Bloom Filter - Prevent cache penetration
- ✅ Distributed Locks - Inventory deduction and flash sale overselling prevention
- ✅ Asynchronous Processing - Order timeout cancellation and inventory synchronization
- ✅ Idempotent Design - Prevent duplicate submissions

## Directory Structure

```
mall-master/
├── mall-admin/          # Backend Management Service
│   ├── src/main/java/
│   │   └── com/wsh/hpu/admin/
│   │       ├── config/     # Configuration Classes
│   │       ├── controller/ # Controllers
│   │       ├── service/    # Business Logic
│   │       ├── mapper/     # Data Access
│   │       └── client/     # Remote Calls
├── mall-portal/         # Frontend Portal Service
├── mall-search/         # Search Service
├── mall-common/         # Common Module
├── mall-security/       # Security Module
├── mall-pojo/           # Entity Classes
└── pom.xml              # Parent POM
```

## License

This project is for learning and reference purposes only; commercial use is prohibited.

## Acknowledgments

Special thanks to the following open-source projects:

- Spring Boot
- MyBatis Plus
- Elasticsearch
- Redis