<template>
  <div class="register-container">
    <div class="register-card">
      <h2 class="title">校园二手交易平台</h2>
      <h3 class="subtitle">用户注册</h3>

      <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          @submit.prevent="handleRegister"
      >
        <el-form-item label="学号" prop="studentId">
          <el-input
              v-model="form.studentId"
              placeholder="请输入学号"
              clearable
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              show-password
          />
        </el-form-item>

        <el-form-item label="昵称" prop="nickname">
          <el-input
              v-model="form.nickname"
              placeholder="请输入昵称（可选）"
              clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister">
            注册
          </el-button>
          <el-button @click="goToLogin">已有账号？立即登录</el-button>
        </el-form-item>
      </el-form>

      <div class="footer">
        <el-link type="info" @click="goToHome">返回首页</el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  studentId: '',
  password: '',
  confirmPassword: '',
  nickname: ''
})

// 验证确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 验证学号格式
const validateStudentId = (rule, value, callback) => {
  const reg = /^\d{8,20}$/
  if (!reg.test(value)) {
    callback(new Error('学号必须为8-20位数字'))
  } else {
    callback()
  }
}

// 验证密码强度
const validatePassword = (rule, value, callback) => {
  const reg = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{6,20}$/
  if (!reg.test(value)) {
    callback(new Error('密码必须包含大小写字母和数字，长度6-20位'))
  } else {
    callback()
  }
}

const rules = {
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { validator: validateStudentId, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await register({
          studentId: form.studentId,
          password: form.password,
          confirmPassword: form.confirmPassword,
          nickname: form.nickname
        })

        if (res.code === 200) {
          ElMessage.success('注册成功！')
          // 保存token
          localStorage.setItem('token', res.data.token)
          localStorage.setItem('userId', res.data.userId)
          localStorage.setItem('nickname', res.data.nickname)
          // 跳转到首页
          router.push('/')
        } else {
          ElMessage.error(res.message || '注册失败')
        }
      } catch (error) {
        ElMessage.error(error.message || '注册失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}

const goToHome = () => {
  router.push('/')
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-card {
  width: 450px;
  padding: 40px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 10px;
  color: #333;
}

.subtitle {
  text-align: center;
  margin-bottom: 30px;
  color: #666;
  font-weight: normal;
}

.footer {
  text-align: center;
  margin-top: 20px;
}
</style>