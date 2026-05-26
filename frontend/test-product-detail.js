// 商品详情测试脚本
import { getProductDetail } from './src/api/product.js'

// 测试获取商品详情
async function testProductDetail() {
  try {
    console.log('测试商品详情API...')
    const res = await getProductDetail(1)
    console.log('API响应:', res)

    if (res.code === 200) {
      console.log('✅ 商品详情API正常')
      console.log('商品数据:', res.data)
    } else {
      console.log('❌ API返回错误:', res.message)
    }
  } catch (error) {
    console.error('❌ API调用失败:', error.message)
  }
}

// 运行测试
testProductDetail()