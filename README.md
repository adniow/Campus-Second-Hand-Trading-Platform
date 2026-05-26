# 校园二手交易平台

一个安全可靠的校园二手交易平台，专为在校学生设计，提供商品发布、交易、聊天等完整功能。

## 🚀 技术栈

### 后端
- **框架**: Spring Boot 3.x
- **数据库**: MySQL 8.0+
- **缓存**: Redis 7.0+
- **安全**: Spring Security + JWT
- **ORM**: Spring Data JPA
- **构建工具**: Maven

### 前端
- **框架**: Vue 3
- **状态管理**: Pinia
- **路由**: Vue Router
- **UI组件库**: Element Plus
- **HTTP客户端**: Axios
- **构建工具**: Vite

## 📋 功能特性

### 用户模块
- ✅ 校园学号+邮箱注册
- ✅ 学号/邮箱+密码登录
- ✅ Token会话管理（Redis存储）
- ✅ 个人信息管理
- ✅ 学生实名认证（学生证上传+管理员审核）

### 商品模块
- ✅ 商品发布（支持9张图片）
- ✅ 6大一级分类+二级分类
- ✅ 商品展示（热门/最新商品Redis缓存）
- ✅ 智能搜索（按名称/分类/价格筛选）
- ✅ 商品管理（修改/上下架/删除）
- ✅ 商品收藏（MySQL+Redis缓存）
- ✅ 商品审核机制

### 交易模块
- ✅ 立即购买（生成订单）
- ✅ 订单管理（买卖双方分角色查看）
- ✅ 实时在线聊天（文字+图片）
- ✅ 交易评价（星级+文字）

### 后台管理
- ✅ 用户管理（封禁/解封、实名认证审核）
- ✅ 商品管理（审核、下架违规商品）
- ✅ 订单管理（查看全平台订单）
- ✅ 系统管理（分类配置、数据统计、缓存清理）

### 辅助功能
- ✅ 商品举报
- ✅ 消息通知
- ✅ 数据统计

## 🛠️ 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 7.0+
- Node.js 16+
- Maven 3.6+

## 🚀 快速开始

### 1. 环境准备

```bash
# 克隆项目
git clone https://github.com/your-repo/campus-secondhand-platform.git
cd campus-secondhand-platform

# 检查环境
./deploy.sh --check-env
```

### 2. 数据库初始化

```bash
# 创建数据库并导入表结构
./deploy.sh --init-db
```

### 3. 后端构建

```bash
# 构建后端应用
./deploy.sh --build-backend
```

### 4. 前端构建

```bash
# 构建前端应用
./deploy.sh --build-frontend
```

### 5. 启动服务

```bash
# 启动所有服务
./deploy.sh --start
```

### 6. 完整部署

```bash
# 一键部署
./deploy.sh --all
```

## 🌐 访问地址

- **前端页面**: http://localhost:3000
- **后端API**: http://localhost:8080
- **管理员后台**: http://localhost:3000/admin

## 🔧 配置说明

### 数据库配置
修改 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_secondhand_platform
    username: root
    password: your_password

  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

### 前端配置
修改 `frontend/vite.config.js`：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080', // 后端地址
      changeOrigin: true
    }
  }
}
```

## 📊 性能特性

- **响应时间**: ≤1秒
- **并发支持**: 500人同时在线
- **可用率**: ≥95%
- **缓存命中率**: ≥90%

## 🔒 安全特性

- 密码BCrypt加密存储
- JWT Token认证
- 防止SQL注入
- XSS防护
- CSRF防护
- 接口限流
- 权限隔离

## 🧪 测试

### 运行测试

```bash
# 运行所有测试
./deploy.sh --test

# 运行性能测试
./deploy.sh --perf-test
```

### 测试覆盖

- ✅ API接口测试
- ✅ 前端组件测试
- ✅ 性能压力测试
- ✅ 缓存性能测试
- ✅ 内存泄漏测试

## 📁 项目结构

```
campus-secondhand-platform/
├── src/
│   └── main/java/org/example/campussecondhandplatform/
│       ├── config/          # 配置类
│       ├── controller/      # 控制器
│       ├── dto/             # 数据传输对象
│       ├── entity/          # 实体类
│       ├── repository/      # 数据访问层
│       ├── service/         # 业务逻辑层
│       ├── util/            # 工具类
│       └── exception/       # 异常处理
├── frontend/                # 前端代码
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── components/       # 组件
│   │   ├── router/           # 路由
│   │   ├── store/            # 状态管理
│   │   ├── utils/            # 工具函数
│   │   └── views/            # 页面
├── test/                    # 测试代码
├── schema.sql              # 数据库建表脚本
├── redis.conf              # Redis配置文件
└── deploy.sh               # 部署脚本
```

## 🔄 API文档

### 用户相关
- `POST /auth/register` - 用户注册
- `POST /auth/login` - 用户登录
- `GET /auth/info` - 获取用户信息
- `POST /auth/logout` - 用户登出

### 商品相关
- `POST /products` - 发布商品
- `GET /products/hot` - 获取热门商品
- `GET /products/search` - 搜索商品
- `GET /products/{id}` - 获取商品详情
- `POST /products/{id}/favorite` - 收藏商品

### 订单相关
- `POST /orders` - 创建订单
- `GET /orders/buyer` - 获取买家订单
- `GET /orders/seller` - 获取卖家订单

### 聊天相关
- `POST /chat/message` - 发送消息
- `GET /chat/messages/{sessionId}` - 获取聊天记录

### 评价相关
- `POST /evaluations` - 创建评价
- `GET /evaluations/product/{id}` - 获取商品评价

### 管理员相关
- `POST /admin/login` - 管理员登录
- `GET /admin/users` - 获取用户列表
- `GET /admin/products/pending` - 获取待审核商品
- `POST /admin/products/{id}/audit` - 审核商品

## 📈 性能优化

### Redis缓存策略
- **Token缓存**: 用户登录态管理
- **热点商品**: 热门商品列表缓存
- **搜索结果**: 高频搜索条件缓存
- **用户收藏**: 收藏状态缓存
- **聊天会话**: 活跃会话信息缓存

### 数据库优化
- 合理的索引设计
- 查询语句优化
- 分页查询支持
- 批量操作优化

## 🚨 注意事项

1. **仅限在校学生注册**，需要校园邮箱验证
2. **所有商品必须管理员审核**通过后才能上架
3. **禁止发布违禁品**，违规将面临处罚
4. **用户违规累计3次**将被永久封禁
5. **交易以线下自提为主**，平台仅提供信息服务

## 📞 联系支持

如有问题或建议，请联系：
- 邮箱: contact@campus.edu.cn
- 项目地址: https://github.com/your-repo/campus-secondhand-platform

## 📄 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。