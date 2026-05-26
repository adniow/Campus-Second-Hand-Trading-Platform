<template>
  <div class="profile-page">
    <div class="header">
      <div class="container">
        <div class="header-content">
          <div class="logo" @click="$router.push('/')">
            <h1>校园二手交易平台</h1>
          </div>
          <div class="user-actions">
            <el-dropdown>
              <div class="user-info">
                <el-avatar :src="userStore.avatar" :size="32">{{ (userStore.nickname || '用').charAt(0) }}</el-avatar>
                <span class="username">{{ userStore.nickname || '用户' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/publish')">发布商品</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/favorites')">我的收藏</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/chat')">消息中心</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </div>
    <div class="container">
      <div class="profile-layout">
        <div class="profile-sidebar">
          <div class="avatar-section">
            <el-avatar :src="userStore.avatar" :size="100">{{ (userStore.nickname || '用').charAt(0) }}</el-avatar>
            <h2>{{ userStore.nickname || '用户' }}</h2>
            <p>{{ userEmail }}</p>
          </div>
          <el-menu :default-active="activeTab" @select="activeTab = $event" class="profile-menu">
            <el-menu-item index="info">个人信息</el-menu-item>
            <el-menu-item index="security">安全设置</el-menu-item>
          </el-menu>
        </div>
        <div class="profile-content">
          <div v-if="activeTab === 'info'" class="info-section">
            <h3>个人信息</h3>
            <el-form :model="profileForm" label-width="100px" class="profile-form">
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email" disabled />
              </el-form-item>
              <el-form-item label="学号">
                <el-input v-model="profileForm.studentId" disabled />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div v-else-if="activeTab === 'security'" class="security-section">
            <h3>安全设置</h3>
            <el-form label-width="100px" class="profile-form">
              <el-form-item label="旧密码">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码">
                <el-input v-model="passwordForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary">修改密码</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const activeTab = ref('info')
const saving = ref(false)
const loading = ref(false)

const profileForm = ref({
  nickname: '',
  phone: '',
  email: '',
  studentId: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 用户邮箱
const userEmail = computed(() => {
  return userStore.userId ? `${userStore.userId}@campus.edu` : ''
})

// 加载用户信息
const loadUserInfo = async () => {
  loading.value = true
  try {
    // 确保有 token
    if (!userStore.token) {
      return
    }

    // 获取最新用户信息
    await userStore.getUserInfo()

    profileForm.value = {
      nickname: userStore.nickname || '',
      phone: userStore.phone || '',
      email: userEmail.value,
      studentId: userStore.userId || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  } finally {
    loading.value = false
  }
}

// 保存修改
const handleSave = async () => {
  saving.value = true
  try {
    const success = await userStore.updateUserInfo({
      nickname: profileForm.value.nickname,
      phone: profileForm.value.phone
    })

    if (success) {
      ElMessage.success('保存成功')
      // 重新加载用户信息
      await loadUserInfo()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.message || '保存失败')
  } finally {
    saving.value = false
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  window.location.href = '/login'
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page { min-height: 100vh; background: #f5f5f5; }
.container { max-width: 1200px; margin: 0 auto; padding: 0 20px; }
.header { background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); position: sticky; top: 0; z-index: 100; }
.header-content { display: flex; align-items: center; height: 60px; justify-content: space-between; }
.logo h1 { color: #409eff; font-size: 20px; margin: 0; cursor: pointer; }
.user-actions { display: flex; align-items: center; gap: 12px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 8px; }
.username { font-size: 14px; color: #606266; }
.profile-layout { display: flex; gap: 30px; padding: 30px 0; }
.profile-sidebar { width: 240px; flex-shrink: 0; }
.avatar-section { text-align: center; padding: 30px 20px; background: #fff; border-radius: 12px; margin-bottom: 20px; }
.avatar-section h2 { margin: 16px 0 4px; font-size: 20px; }
.avatar-section p { color: #909399; font-size: 14px; margin: 0; }
.profile-menu { border: none; border-radius: 12px; overflow: hidden; }
.profile-content { flex: 1; background: #fff; border-radius: 12px; padding: 30px; min-height: 400px; }
.profile-content h3 { font-size: 22px; color: #303133; margin: 0 0 24px; }
.profile-form { max-width: 500px; }
</style>