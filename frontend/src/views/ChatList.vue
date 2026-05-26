<template>
  <div class="chat-list">
    <div class="header">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>消息中心</h2>
      <div></div>
    </div>

    <div class="chat-container" v-loading="loading">
      <div v-if="conversations.length === 0" class="empty-state">
        <el-empty description="暂无聊天记录">
          <el-button type="primary" @click="goToProducts">去逛逛</el-button>
        </el-empty>
      </div>

      <div v-else class="conversation-list">
        <div
            v-for="item in conversations"
            :key="item.id"
            class="conversation-item"
            @click="goToChat(item)"
        >
          <el-avatar :size="48" :src="item.avatar">
            {{ item.name.charAt(0) }}
          </el-avatar>
          <div class="conversation-info">
            <div class="conversation-name">{{ item.name }}</div>
            <div class="conversation-last-msg">{{ item.lastMessage }}</div>
          </div>
          <div class="conversation-time">{{ item.time }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const conversations = ref([])

// 模拟数据
const fetchConversations = async () => {
  loading.value = true
  // 模拟延迟
  setTimeout(() => {
    conversations.value = [
      { id: 1, name: '卖家张三', avatar: '', lastMessage: '你好，商品还在吗？', time: '刚刚' },
      { id: 2, name: '李四同学', avatar: '', lastMessage: '能便宜点吗？', time: '昨天' },
      { id: 3, name: '王五卖家', avatar: '', lastMessage: '好的，已发货', time: '2天前' }
    ]
    loading.value = false
  }, 500)
}

const goBack = () => {
  router.back()
}

const goToProducts = () => {
  router.push('/')
}

const goToChat = (item) => {
  router.push(`/chat/detail?id=${item.id}&name=${item.name}`)
}

onMounted(() => {
  fetchConversations()
})
</script>

<style scoped>
.chat-list {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  background: white;
  padding: 15px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid #eee;
}

.header h2 {
  font-size: 18px;
  margin: 0;
  color: #333;
}

.chat-container {
  padding: 12px;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: white;
  padding: 15px;
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: background 0.3s;
}

.conversation-item:active {
  background: #f5f5f5;
}

.conversation-info {
  flex: 1;
}

.conversation-name {
  font-weight: 500;
  margin-bottom: 4px;
  color: #333;
}

.conversation-last-msg {
  font-size: 13px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conversation-time {
  font-size: 12px;
  color: #999;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}
</style>