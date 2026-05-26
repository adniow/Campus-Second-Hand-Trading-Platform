<template>
  <div class="chat-detail">
    <div class="header">
      <el-button link @click="goBack">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
      <h2>{{ sellerName }}</h2>
      <div></div>
    </div>

    <div class="chat-messages" ref="messagesRef">
      <div v-for="msg in messages" :key="msg.id" class="message-item" :class="{ 'message-self': msg.isSelf }">
        <div class="message-bubble">
          <div class="message-content">{{ msg.content }}</div>
          <div class="message-time">{{ msg.time }}</div>
        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="请输入消息..."
          @keyup.enter="sendMessage"
      />
      <el-button type="primary" @click="sendMessage">发送</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const messagesRef = ref(null)
const inputMessage = ref('')
const sellerName = ref(route.query.name || '卖家')
const messages = ref([])

// 模拟消息数据
const fetchMessages = async () => {
  // 模拟数据
  messages.value = [
    { id: 1, content: '你好，请问商品还在吗？', time: '10:00', isSelf: true },
    { id: 2, content: '在的，请问你需要吗？', time: '10:05', isSelf: false },
    { id: 3, content: '能便宜点吗？', time: '10:06', isSelf: true },
    { id: 4, content: '可以议价，你出多少？', time: '10:08', isSelf: false }
  ]
  scrollToBottom()
}

const sendMessage = () => {
  if (!inputMessage.value.trim()) return

  const newMsg = {
    id: messages.value.length + 1,
    content: inputMessage.value,
    time: new Date().toLocaleTimeString().slice(0, 5),
    isSelf: true
  }
  messages.value.push(newMsg)
  inputMessage.value = ''
  scrollToBottom()

  // 模拟卖家回复
  setTimeout(() => {
    const replyMsg = {
      id: messages.value.length + 1,
      content: '收到，稍等~',
      time: new Date().toLocaleTimeString().slice(0, 5),
      isSelf: false
    }
    messages.value.push(replyMsg)
    scrollToBottom()
  }, 1000)
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchMessages()
})
</script>

<style scoped>
.chat-detail {
  height: 100vh;
  display: flex;
  flex-direction: column;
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
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.message-item {
  margin-bottom: 16px;
  display: flex;
}

.message-self {
  justify-content: flex-end;
}

.message-self .message-bubble {
  background: #95ec69;
  color: #000;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 18px;
  background: white;
  box-shadow: 0 1px 1px rgba(0,0,0,0.1);
}

.message-content {
  font-size: 14px;
  word-wrap: break-word;
}

.message-time {
  font-size: 10px;
  color: #999;
  margin-top: 4px;
  text-align: right;
}

.chat-input-area {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: white;
  border-top: 1px solid #eee;
  align-items: flex-end;
}

.chat-input-area .el-textarea {
  flex: 1;
}

.chat-input-area .el-button {
  height: 40px;
}
</style>