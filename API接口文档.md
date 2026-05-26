# 校园二手交易平台 API 接口文档

## 基础信息
- 基础路径: `/api`
- 返回格式: JSON
- 统一返回格式: `{code: 200, message: "success", data: {...}}`

## 用户相关接口

### 获取当前用户信息
```
GET /api/user/info
Headers: Authorization: Bearer {token}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "nickname": "测试用户",
    "avatar": "",
    "studentId": "2024001",
    "role": 0
  }
}
```

## 商品相关接口

### 获取商品详情
```
GET /api/products/{id}
Headers: Authorization: Bearer {token} (可选)
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "iPhone 15 Pro",
    "description": "99新，无磕碰",
    "price": 6999.00,
    "originalPrice": 8999.00,
    "images": ["https://example.com/image1.jpg"],
    "condition": 2,
    "tradeType": 3,
    "viewCount": 156,
    "location": "3号楼",
    "categoryName": "数码产品",
    "favorited": false,
    "sellerId": 123,
    "sellerNickname": "卖家昵称"
  }
}
```

### 发布商品
```
POST /api/products
Headers: Authorization: Bearer {token}
Body: ProductDTO
```

**请求体示例:**
```json
{
  "name": "iPhone 15 Pro",
  "description": "99新，无磕碰",
  "price": 6999.00,
  "originalPrice": 8999.00,
  "categoryId": 1,
  "condition": 2,
  "tradeType": 3,
  "images": ["https://example.com/image1.jpg"]
}
```

### 商品搜索
```
GET /api/products/search?keyword=手机&categoryId=1&page=0&size=20&sort=created_at
```

**查询参数:**
- `keyword`: 搜索关键词 (可选)
- `categoryId`: 分类ID (可选)
- `minPrice`: 最低价格 (可选)
- `maxPrice`: 最高价格 (可选)
- `condition`: 成色 (1-4) (可选)
- `sort`: 排序方式 (created_at, price_asc, price_desc, view_count)
- `page`: 页码 (默认0)
- `size`: 每页数量 (默认20)

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [...],
    "totalElements": 100,
    "totalPages": 5,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

### 获取热门商品
```
GET /api/products/hot?categoryId=1&limit=8
```

### 获取最新商品
```
GET /api/products/latest?categoryId=1&limit=8
```

### 获取用户发布的商品
```
GET /api/products/my?page=0&size=20
Headers: Authorization: Bearer {token}
```

### 更新商品
```
PUT /api/products/{id}
Headers: Authorization: Bearer {token}
Body: ProductDTO
```

### 下架商品
```
POST /api/products/{id}/take-off
Headers: Authorization: Bearer {token}
```

### 删除商品
```
DELETE /api/products/{id}
Headers: Authorization: Bearer {token}
```

## 收藏相关接口

### 收藏商品
```
POST /api/products/{id}/favorite
Headers: Authorization: Bearer {token}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "action": "favorite",
    "message": "收藏成功",
    "favoriteCount": 5
  }
}
```

### 取消收藏
```
DELETE /api/products/{id}/favorite
Headers: Authorization: Bearer {token}
```

### 获取用户收藏列表
```
GET /api/products/favorites?page=0&size=20
Headers: Authorization: Bearer {token}
```

## 测试接口

### 健康检查
```
GET /api/test/health
```

### 测试用户信息
```
GET /api/test/user/info
```

### 测试商品详情
```
GET /api/test/product/{id}
```

## 错误码说明

- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权
- `403`: 权限不足
- `404`: 资源不存在
- `500`: 系统内部错误

## 状态码说明

### 商品状态
- `0`: 待审核
- `1`: 已上架
- `2`: 已售出
- `3`: 已下架
- `4`: 审核拒绝

### 用户状态
- `0`: 已封禁
- `1`: 正常

### 认证状态
- `0`: 未认证
- `1`: 待审核
- `2`: 已通过
- `3`: 已拒绝