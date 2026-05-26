<template>
  <div class="publish-page">
    <div class="container">
      <div class="page-header">
        <h1>{{ isEdit ? '编辑商品' : '发布商品' }}</h1>
      </div>
      <div class="publish-form">
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="商品名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="100" show-word-limit />
          </el-form-item>
          <el-form-item label="商品描述" prop="description">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" maxlength="2000" show-word-limit />
          </el-form-item>
          <el-form-item label="商品分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width:100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="价格" prop="price">
                <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="原价">
                <el-input-number v-model="form.originalPrice" :min="0" :precision="2" :step="10" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="成色" prop="condition">
            <el-radio-group v-model="form.condition">
              <el-radio :value="1">全新</el-radio>
              <el-radio :value="2">几乎全新</el-radio>
              <el-radio :value="3">轻微使用痕迹</el-radio>
              <el-radio :value="4">明显使用痕迹</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="交易方式" prop="tradeType">
            <el-radio-group v-model="form.tradeType">
              <el-radio :value="1">仅限自提</el-radio>
              <el-radio :value="2">仅限邮寄</el-radio>
              <el-radio :value="3">自提或邮寄</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="商品图片">
            <el-upload v-model:file-list="form.images" list-type="picture-card" :auto-upload="false" multiple accept="image/*">
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleSubmit">{{ isEdit ? '保存修改' : '发布' }}</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { publishProduct, updateProduct, getProductDetail } from '@/api/product'
import { getCategories } from '@/api/category'

const route = useRoute()
const router = useRouter()
const isEdit = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const categories = ref([])

const form = ref({
  name: '',
  description: '',
  categoryId: undefined,
  price: undefined,
  originalPrice: undefined,
  condition: undefined,
  tradeType: undefined,
  images: []
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  tradeType: [{ required: true, message: '请选择交易方式', trigger: 'change' }]
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const res = await getCategories()
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = { ...form.value }
      if (data.images && data.images.length > 0) {
        data.images = data.images.map((f, i) => f.url || f.name)
      }
      const res = isEdit.value ? await updateProduct(route.params.id, data) : await publishProduct(data)
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
        router.push('/my-products')
      }
    } finally {
      submitting.value = false
    }
  })
}

onMounted(async () => {
  // 获取分类数据
  await fetchCategories()

  // 编辑模式
  if (route.params.id) {
    isEdit.value = true
    const res = await getProductDetail(route.params.id)
    if (res.code === 200) {
      const p = res.data
      form.value = {
        name: p.name,
        description: p.description,
        categoryId: p.categoryId,
        price: p.price,
        originalPrice: p.originalPrice,
        condition: p.condition,
        tradeType: p.tradeType,
        images: (p.images || []).map((url, i) => ({ name: i, url }))
      }
    }
  }
})
</script>

<style scoped>
.publish-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 30px 0;
}
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin: 0 0 20px;
}
.publish-form {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  max-width: 800px;
}
</style>