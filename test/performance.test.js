const autocannon = require('autocannon')

// 性能测试配置
const testConfigs = {
  // 基础配置
  connections: 100,
  duration: 30,
  pipelining: 1,
  timeout: 20
}

// 测试场景
const testScenarios = [
  {
    name: '获取热门商品',
    method: 'GET',
    path: '/products/hot?limit=10',
    expectedStatus: 200
  },
  {
    name: '用户登录',
    method: 'POST',
    path: '/auth/login',
    body: JSON.stringify({
      account: '20240001',
      password: 'password123'
    }),
    headers: {
      'Content-Type': 'application/json'
    },
    expectedStatus: 200
  },
  {
    name: '商品搜索',
    method: 'GET',
    path: '/products/search?keyword=手机&page=0&size=20',
    expectedStatus: 200
  },
  {
    name: '获取商品详情',
    method: 'GET',
    path: '/products/1',
    expectedStatus: 200
  }
]

// 运行性能测试
async function runPerformanceTest(scenario) {
  console.log(`\n开始测试: ${scenario.name}`)
  console.log('=' .repeat(50))

  const result = await autocannon({
    ...testConfigs,
    url: 'http://localhost:8080',
    method: scenario.method,
    path: scenario.path,
    body: scenario.body,
    headers: scenario.headers
  })

  console.log(`请求总数: ${result.requests.total}`)
  console.log(`每秒请求数: ${result.requests.average}`)
  console.log(`平均延迟: ${result.latency.average}ms`)
  console.log(`最大延迟: ${result.latency.max}ms`)
  console.log(`最小延迟: ${result.latency.min}ms`)
  console.log(`成功率: ${((result.requests.total - result.errors - result.timeouts) / result.requests.total * 100).toFixed(2)}%`)

  // 性能断言
  expect(result.requests.average).toBeGreaterThan(100) // 每秒至少100个请求
  expect(result.latency.average).toBeLessThan(1000) // 平均延迟小于1秒
  expect(result.errors).toBe(0) // 无错误
  expect(result.timeouts).toBe(0) // 无超时

  return result
}

describe('性能测试', () => {
  // 测试前确保服务已启动
  beforeAll(async () => {
    console.log('等待服务启动...')
    await new Promise(resolve => setTimeout(resolve, 5000))
  }, 10000)

  // 运行所有测试场景
  testScenarios.forEach(scenario => {
    it(`应该能够处理高并发的${scenario.name}请求`, async () => {
      await runPerformanceTest(scenario)
    }, 60000) // 60秒超时
  })

  // 压力测试
  it('应该能够承受500并发用户的压力测试', async () => {
    console.log('\n开始压力测试: 500并发用户')
    console.log('=' .repeat(50))

    const result = await autocannon({
      connections: 500,
      duration: 60,
      url: 'http://localhost:8080/products/hot?limit=10',
      method: 'GET'
    })

    console.log(`总请求数: ${result.requests.total}`)
    console.log(`每秒请求数: ${result.requests.average}`)
    console.log(`平均延迟: ${result.latency.average}ms`)

    // 压力测试断言
    expect(result.requests.average).toBeGreaterThan(50) // 在500并发下每秒至少50个请求
    expect(result.latency.average).toBeLessThan(2000) // 平均延迟小于2秒
    expect(result.errors).toBeLessThan(result.requests.total * 0.05) // 错误率小于5%
  }, 90000) // 90秒超时

  // 缓存性能测试
  it('应该验证Redis缓存性能', async () => {
    console.log('\n开始缓存性能测试')
    console.log('=' .repeat(50))

    // 第一次请求（缓存未命中）
    const firstResult = await autocannon({
      connections: 10,
      duration: 10,
      url: 'http://localhost:8080/products/hot?categoryId=1&limit=20',
      method: 'GET'
    })

    // 第二次请求（缓存命中）
    const secondResult = await autocannon({
      connections: 10,
      duration: 10,
      url: 'http://localhost:8080/products/hot?categoryId=1&limit=20',
      method: 'GET'
    })

    console.log(`缓存未命中平均延迟: ${firstResult.latency.average}ms`)
    console.log(`缓存命中平均延迟: ${secondResult.latency.average}ms`)
    console.log(`性能提升: ${((firstResult.latency.average - secondResult.latency.average) / firstResult.latency.average * 100).toFixed(2)}%`)

    // 缓存测试断言
    expect(secondResult.latency.average).toBeLessThan(firstResult.latency.average) // 缓存命中应该更快
    expect(secondResult.latency.average).toBeLessThan(100) // 缓存命中延迟应该小于100ms
  }, 60000)
})

// 内存泄漏测试
it('应该没有内存泄漏', async () => {
  console.log('\n开始内存泄漏测试')
  console.log('=' .repeat(50))

  const startMemory = process.memoryUsage().heapUsed

  // 进行大量请求
  await autocannon({
    connections: 50,
    duration: 30,
    url: 'http://localhost:8080/products/search?keyword=test',
    method: 'GET'
  })

  // 等待一段时间让垃圾回收运行
  await new Promise(resolve => setTimeout(resolve, 5000))

  const endMemory = process.memoryUsage().heapUsed
  const memoryIncrease = (endMemory - startMemory) / 1024 / 1024 // MB

  console.log(`初始内存: ${(startMemory / 1024 / 1024).toFixed(2)} MB`)
  console.log(`最终内存: ${(endMemory / 1024 / 1024).toFixed(2)} MB`)
  console.log(`内存增长: ${memoryIncrease.toFixed(2)} MB`)

  // 内存泄漏测试断言
  expect(memoryIncrease).toBeLessThan(100) // 内存增长应该小于100MB
}, 60000)