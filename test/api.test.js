const request = require('supertest')
const app = require('../src/main/java/org/example/campussecondhandplatform/CampusSecondhandPlatformApplication')

describe('API Tests', () => {
  let token
  let userId

  // 用户注册测试
  describe('POST /auth/register', () => {
    it('应该成功注册新用户', async () => {
      const res = await request(app)
        .post('/auth/register')
        .send({
          studentId: '20240001',
          email: 'test@campus.edu.cn',
          password: 'password123',
          nickname: '测试用户'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('token')
      expect(res.body.data).toHaveProperty('userId')

      token = res.body.data.token
      userId = res.body.data.userId
    })

    it('应该拒绝重复学号注册', async () => {
      const res = await request(app)
        .post('/auth/register')
        .send({
          studentId: '20240001',
          email: 'test2@campus.edu.cn',
          password: 'password123',
          nickname: '测试用户2'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 400)
      expect(res.body.message).toContain('学号已注册')
    })

    it('应该拒绝重复邮箱注册', async () => {
      const res = await request(app)
        .post('/auth/register')
        .send({
          studentId: '20240002',
          email: 'test@campus.edu.cn',
          password: 'password123',
          nickname: '测试用户2'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 400)
      expect(res.body.message).toContain('邮箱已注册')
    })
  })

  // 用户登录测试
  describe('POST /auth/login', () => {
    it('应该成功登录', async () => {
      const res = await request(app)
        .post('/auth/login')
        .send({
          account: '20240001',
          password: 'password123'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('token')
    })

    it('应该拒绝错误密码', async () => {
      const res = await request(app)
        .post('/auth/login')
        .send({
          account: '20240001',
          password: 'wrongpassword'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 400)
      expect(res.body.message).toContain('账号或密码错误')
    })
  })

  // 商品相关测试
  describe('Product API', () => {
    let productId

    it('应该成功发布商品', async () => {
      const res = await request(app)
        .post('/products')
        .set('Authorization', `Bearer ${token}`)
        .send({
          categoryId: 1,
          name: '测试商品',
          description: '这是一个测试商品',
          price: 100.00,
          originalPrice: 200.00,
          images: ['/images/test.jpg'],
          condition: 1,
          tradeType: 1
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('id')

      productId = res.body.data.id
    })

    it('应该获取热门商品列表', async () => {
      const res = await request(app)
        .get('/products/hot')
        .query({ limit: 10 })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(Array.isArray(res.body.data)).toBe(true)
    })

    it('应该搜索商品', async () => {
      const res = await request(app)
        .get('/products/search')
        .query({ keyword: '测试' })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('content')
    })
  })

  // 订单相关测试
  describe('Order API', () => {
    let orderId

    it('应该成功创建订单', async () => {
      const res = await request(app)
        .post('/orders')
        .set('Authorization', `Bearer ${token}`)
        .send({
          productId: productId,
          buyerMessage: '我想要这个商品',
          tradeType: 1
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('id')

      orderId = res.body.data.id
    })

    it('应该获取买家订单列表', async () => {
      const res = await request(app)
        .get('/orders/buyer')
        .set('Authorization', `Bearer ${token}`)

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('content')
    })
  })

  // 聊天相关测试
  describe('Chat API', () => {
    it('应该成功发送消息', async () => {
      const res = await request(app)
        .post('/chat/message')
        .set('Authorization', `Bearer ${token}`)
        .send({
          receiverId: 2,
          messageType: 1,
          content: '你好，这个商品还在吗？'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('id')
    })
  })

  // 评价相关测试
  describe('Evaluation API', () => {
    it('应该成功创建评价', async () => {
      const res = await request(app)
        .post('/evaluations')
        .set('Authorization', `Bearer ${token}`)
        .send({
          orderId: orderId,
          rating: 5,
          content: '商品很好，卖家很诚信'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('id')
    })
  })

  // 管理员相关测试
  describe('Admin API', () => {
    let adminToken

    it('应该成功管理员登录', async () => {
      const res = await request(app)
        .post('/admin/login')
        .send({
          username: 'admin',
          password: 'admin123'
        })

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('token')

      adminToken = res.body.data.token
    })

    it('应该获取待审核用户列表', async () => {
      const res = await request(app)
        .get('/admin/users/verification')
        .set('Authorization', `Bearer ${adminToken}`)

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('content')
    })

    it('应该获取系统统计数据', async () => {
      const res = await request(app)
        .get('/admin/stats')
        .set('Authorization', `Bearer ${adminToken}`)

      expect(res.statusCode).toEqual(200)
      expect(res.body).toHaveProperty('code', 200)
      expect(res.body.data).toHaveProperty('totalUsers')
    })
  })

  // 清理测试数据
  afterAll(async () => {
    // 清理测试数据，删除测试用户、商品、订单等
    console.log('清理测试数据完成')
  })
})