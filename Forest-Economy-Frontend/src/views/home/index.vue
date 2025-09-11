<template>
  <div class="search-content" :class="{ 'chat-history-active': chatHistory.length > 0 }">
    <div class="search-title">
      <h1 v-if="!conversationTitle">您想了解哪些林下经济知识？</h1>
      <h1 v-else>{{ conversationTitle }}</h1>
    </div>

    <div class="chat-container" v-if="chatHistory.length > 0">
      <div class="chat-messages" ref="chatMessagesContainer">
        <div
          v-for="(message, index) in chatHistory"
          :key="index"
          :class="['chat-message', message.type === 'user' ? 'user-message' : 'ai-message']"
          :data-type="message.type"
          :data-is-error="message.isError"
        >
          <div class="message-content">
            <div class="message-avatar">
              <span v-if="message.type === 'user'">👤</span>
              <span v-else>🌳</span>
            </div>
            <div class="message-text" v-html="message.content"></div>
          </div>
          <div class="message-time">{{ formatTime(message.timestamp) }}</div>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading-indicator">
      <span class="loading-dot"></span>
      <span class="loading-dot"></span>
      <span class="loading-dot"></span>
      <span class="loading-text">正在思考中...</span>
    </div>

    <div class="search-container" :class="{ 'search-minimized': chatHistory.length > 0 }">
      <el-input
        v-model="userInput"
        class="search-input-el"
        :placeholder="chatHistory.length > 0 ? '继续提问...' : '随意提问...'"
        @keyup.enter="sendMessage"
      >
        <template #append>
          <el-button
            type="primary"
            :icon="chatHistory.length > 0 ? ArrowUp : Search"
            @click="sendMessage"
            :disabled="loading || userInput.trim() === ''"
          ></el-button>
        </template>
        <template #suffix>
          <el-icon v-if="userInput.trim().length > 0" class="input-icon"><Right /></el-icon>
        </template>
      </el-input>
    </div>

    <div class="suggested-searches" v-if="chatHistory.length === 0">
      <h3>热门问题</h3>
      <div class="suggested-items">
        <el-card
          v-for="(question, index) in suggestedQuestions"
          :key="index"
          class="suggested-item-card"
          shadow="hover"
          @click="usePresetQuestion(question)"
        >
          {{ question }}
        </el-card>
      </div>
    </div>

    <el-alert
      v-if="errorInfo.show"
      :title="errorInfo.title"
      :description="errorInfo.message"
      type="error"
      show-icon
      class="error-alert"
      @close="errorInfo.show = false"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowUp, Search, Right } from '@element-plus/icons-vue'
// 导入API方法
import {
  getConversationHistoryApi,
  createMessageApi,
  createConversationApi,
} from '@/api/chat'
import { useAiApi } from '@/composables/useAiApi'

import { useUserStore } from '@/stores/userStore'
import { useChatStore } from '@/stores/chatStore'

// --- 响应式状态定义 ---

const userInput = ref('')
const loading = ref(false)
const route = useRoute()
const userStore = useUserStore()
const chatStore = useChatStore()
const { callAiApi, generateTitle } = useAiApi()

const chatHistory = ref([]) // 聊天记录
const conversationId = ref(null) // 当前对话的ID，核心状态
const conversationTitle = ref('') // 当前对话的标题
const chatMessagesContainer = ref(null) // 用于滚动条控制

const conversationInfo = ref({
  title: '',
  userId: userStore.userInfo.id,
})

const messageInfo = ref({
  content: '',
  role: '',
  conversationId: null,
})

// 错误信息对象
const errorInfo = reactive({
  show: false,
  title: '发生错误',
  message: '出现了一些问题，请稍后再试。',
})

// 热门问题建议
const suggestedQuestions = [
  '林下经济有哪些主要类型？',
  '如何评估林下种植的经济效益？',
  '林下养蜂的最佳实践是什么？',
  '林下食用菌培育的环境要求有哪些？',
]

// --- 核心业务方法 ---

/**
 * 发送或创建消息
 */
const sendMessage = async () => {
  const userContent = userInput.value.trim()
  if (!userContent || loading.value) return

  // 1. 立即将用户消息添加到UI，优化体验
  const userMessageForUI = {
    type: 'user',
    content: userContent,
    timestamp: Date.now(),
  }
  chatHistory.value.push(userMessageForUI)
  userInput.value = ''
  await nextTick(scrollToBottom)

  loading.value = true

  try {
    if (conversationId.value) {
      // --- 情况A: 在现有对话中继续提问 ---

      // 1. 发送用户消息到后端
      messageInfo.value = {
        content: userContent,
        role: 'user',
        conversationId: conversationId.value,
      }

      const userMessageRes = await createMessageApi(messageInfo.value)
      if (!userMessageRes || userMessageRes.code !== 1) {
        throw new Error(userMessageRes?.message || '发送用户消息失败')
      }

      // 2. 调用AI获取回复
      const aiResponse = await callAiApi(userContent)

      // 3. 将AI回复发送到后端
      const aiMessageData = {
        content: aiResponse,
        role: 'ai',
        conversationId: conversationId.value,
      }

      const aiMessageRes = await createMessageApi(aiMessageData)
      if (aiMessageRes && aiMessageRes.code === 1) {
        const aiMessageForUI = {
          type: 'ai',
          content: formatResponse(aiResponse),
          timestamp: Date.now(),
        }
        chatHistory.value.push(aiMessageForUI)
      } else {
        throw new Error(aiMessageRes?.message || '保存AI回复失败')
      }
    } else {
      // --- 情况B: 发送第一条消息，创建新对话 ---

      // 1. 生成对话标题
      let title
      try {
        title = await generateTitle(userContent)
      } catch (error) {
        console.warn('生成标题失败，使用默认标题:', error)
        title = '新对话'
      }

      // 2. 创建新对话
      conversationInfo.value = {
        title: title,
        userId: userStore.userInfo.id || 0,
      }

      const conversationRes = await createConversationApi(conversationInfo.value)
      if (!conversationRes || conversationRes.code !== 1) {
        throw new Error(conversationRes?.message || '创建对话失败')
      }

      const newConversationId = conversationRes.data.id
      conversationId.value = newConversationId
      conversationTitle.value = title

      // 3. 发送用户消息到后端
      messageInfo.value = {
        content: userContent,
        role: 'user',
        conversationId: newConversationId,
      }

      const userMessageRes = await createMessageApi(messageInfo.value)
      if (!userMessageRes || userMessageRes.code !== 1) {
        throw new Error(userMessageRes?.message || '发送用户消息失败')
      }

      // 4. 调用AI获取回复
      const aiResponse = await callAiApi(userContent)

      // 5. 将AI回复发送到后端
      const aiMessageData = {
        content: aiResponse,
        role: 'ai',
        conversationId: newConversationId,
      }

      const aiMessageRes = await createMessageApi(aiMessageData)
      if (aiMessageRes && aiMessageRes.code === 1) {
        const aiMessageForUI = {
          type: 'ai',
          content: formatResponse(aiResponse),
          timestamp: Date.now(),
        }
        chatHistory.value.push(aiMessageForUI)
        chatStore.fetchUserConversations()
      } else {
        throw new Error(aiMessageRes?.message || '保存AI回复失败')
      }
    }
  } catch (error) {
    console.error('API Error:', error)
    handleApiError(error)
    // 如果发送失败，将之前乐观添加的用户消息标记为失败
    const lastMessage = chatHistory.value[chatHistory.value.length - 1]
    if (lastMessage.type === 'user') {
      lastMessage.isError = true
    }
  } finally {
    loading.value = false
    await nextTick(scrollToBottom)
  }
}

/**
 * 加载指定的对话历史
 * @param {number} convId
 */
const loadInitialData = async (convId) => {
  loading.value = true
  chatHistory.value = []
  conversationId.value = null
  conversationTitle.value = ''

  try {
    const res = await getConversationHistoryApi(convId)

    if (res && res.code === 1 && Array.isArray(res.data)) {
      if (res.data.length > 0) {
        // 从数据数组的第一个元素获取对话ID和标题
        conversationId.value = res.data[0].conversationId
        conversationTitle.value = res.data[0].title

        chatHistory.value = res.data.map((msg) => ({
          type: msg.role === 'user' ? 'user' : 'ai',
          content: msg.role === 'ai' ? formatResponse(msg.content) : msg.content,
          // 注意：你的示例数据中没有 created_at，请确保实际 API 返回了此字段
          timestamp: msg.created_at ? new Date(msg.created_at).getTime() : Date.now(),
        }))
      } else {
        // 处理空对话的情况，虽然有对话ID，但里面没有消息
        conversationId.value = convId
        conversationTitle.value = '新对话'
      }
    } else {
      throw new Error(res?.message || '加载历史记录失败或数据格式不正确')
    }
  } catch (error) {
    console.error('Failed to load history:', error)
    handleApiError(error, true)
  } finally {
    loading.value = false
    await nextTick(scrollToBottom)
  }
}

/**
 * 统一的错误处理
 * @param {Error} error
 * @param {boolean} isInitError - 是否是初始化加载时发生的错误
 */
const handleApiError = (error, isInitError = false) => {
  errorInfo.title = '请求失败'
  errorInfo.message = error.message || '与服务器通信时发生未知错误。'
  errorInfo.show = true

  if (!isInitError) {
    // 如果不是初始化错误，则在聊天流中也显示一条错误消息
    chatHistory.value.push({
      type: 'ai',
      content: '抱歉，我暂时无法回答您的问题。请稍后再试。',
      timestamp: Date.now(),
      isError: true,
    })
  }
}

// --- 辅助与工具方法 ---

/**
 * 使用预设问题快速提问
 * @param {string} question
 */
const usePresetQuestion = (question) => {
  userInput.value = question
  sendMessage()
}

/**
 * 格式化AI响应中的Markdown为HTML
 * @param {string} response
 */
const formatResponse = (response) => {
  if (typeof response !== 'string') return ''
  return response
    .replace(/```([\s\S]*?)```/g, '<pre><code>$1</code></pre>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/^### (.*$)/gm, '<h3>$1</h3>')
    .replace(/^## (.*$)/gm, '<h2>$1</h2>')
    .replace(/^# (.*$)/gm, '<h1>$1</h1>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\*([^*]+)\*/g, '<em>$1</em>')
    .replace(/\n/g, '<br>')
}

/**
 * 格式化时间戳为 HH:mm
 * @param {number} timestamp
 */
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  return new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

/**
 * 将聊天容器滚动到底部
 */
const scrollToBottom = () => {
  const container = chatMessagesContainer.value
  if (container) {
    container.scrollTop = container.scrollHeight
  }
}

// --- 生命周期钩子 ---

onMounted(() => {
  // 通过路由参数获取 conversationId
  const initialConvId = route.params.id
  if (initialConvId) {
    loadInitialData(Number(initialConvId))
  }
  // 如果没有conversationId，则开始新对话（conversationId保持为null）
})

watch(
  () => route.params.id,
  (newId, oldId) => {
    // 确保 newId 存在且与 oldId 不同时才执行
    if (newId && newId !== oldId) {
      loadInitialData(Number(newId))
    } else if (!newId) {
      chatHistory.value = []
      conversationId.value = null
      conversationTitle.value = ''
      userInput.value = ''
    }
  },
)
</script>

<style scoped>
/* 基础样式 */
.search-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  min-height: 100vh;
  background-color: #fdfbf7;
  /* 奶油色背景 */
  padding: 150px 40px 80px;
  box-sizing: border-box;
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans',
    sans-serif;
  text-align: center;
  width: 100%;
  position: relative;
  /* 删除overflow-y: auto，避免双滚动条 */
  overflow: hidden;
}

/* 对话标题样式 */
.conversation-title {
  position: absolute;
  top: 10px;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(253, 251, 247, 0.9);
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: #556b2f;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 10;
  backdrop-filter: blur(2px);
  max-width: 90%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 标题区域 */
.search-title {
  position: relative;
  margin-bottom: 40px;
  text-align: center;
  margin-top: 60px;
  /* 增加上边距 */
  transition: all 0.5s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-title h1 {
  font-size: 32px;
  font-weight: 600;
  color: #3c2a1a;
  /* 深木色文字 */
}

.clear-history-btn {
  position: absolute;
  right: -40px;
  top: 50%;
  transform: translateY(-50%);
}

/* 聊天历史存在时的标题样式 */
.chat-history-active .search-title {
  position: sticky;
  top: 0;
  margin-top: 20px;
  margin-bottom: 20px;
  z-index: 10;
  background-color: rgba(253, 251, 247, 0.9);
  backdrop-filter: blur(5px);
  padding: 10px 0;
  width: 100%;
}

.chat-history-active .search-title h1 {
  font-size: 24px;
}

/* 搜索输入区域 */
.search-container {
  width: 100%;
  max-width: 900px;
  /* 增加宽度与聊天容器一致 */
  margin: 0 auto;
  margin-top: 60px;
  /* 增加上边距 */
  transition: all 0.5s ease;
}

/* 搜索框最小化样式 */
.search-minimized {
  margin-top: 20px;
  position: sticky;
  bottom: 20px;
  z-index: 10;
}

/* Element Plus 输入框样式覆盖 */
.search-input-el {
  width: 100%;
  --el-input-border-radius: 12px;
  --el-input-height: 50px;
  --el-input-font-size: 16px;
}

.input-icon {
  color: #556b2f;
  /* 与主题颜色相匹配 */
  font-size: 18px;
  margin-right: 8px;
}

:deep(.el-input__wrapper) {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05) !important;
  background-color: white;
  padding: 0 10px;
}

:deep(.el-input__inner) {
  color: #3c2a1a;
}

:deep(.el-input-group__append) {
  padding: 0;
}

:deep(.el-input-group__append .el-button) {
  border-top-left-radius: 0;
  border-bottom-left-radius: 0;
  height: 100%;
  margin: 0;
  background-color: #556b2f;
  border-color: #556b2f;
}

:deep(.el-input-group__append .el-button:hover) {
  background-color: #475a27;
  border-color: #475a27;
}

:deep(.el-input__placeholder) {
  color: #a89e8d;
}

/* 推荐搜索样式 */
.suggested-searches {
  width: 100%;
  max-width: 900px;
  /* 与其他容器宽度一致 */
  margin: 30px auto;
}

.suggested-searches h3 {
  font-size: 16px;
  font-weight: 600;
  color: #3c2a1a;
  /* 深木色文字 */
  margin-bottom: 20px;
  text-align: center;
  /* 确保标题居中 */
}

.suggested-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

/* Element Plus 卡片样式覆盖 */
.suggested-item-card {
  cursor: pointer;
  transition:
    transform 0.2s,
    box-shadow 0.2s;
  color: #3c2a1a;
  /* 深木色文字 */
  font-size: 14px;
  background-color: #eff4ed !important;
  border: 1px solid #d9e5d6 !important;
}

.suggested-item-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1) !important;
  background-color: #d9e5d6 !important;
  border-color: #98c9a3 !important;
  /* 薄荷绿边框 */
}

:deep(.suggested-item-card .el-card__body) {
  padding: 12px 16px;
}

/* 底部区域 */
.footer {
  margin-top: 60px;
  width: 100%;
  text-align: center;
  padding: 20px 0;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 10px;
}

.footer-link {
  color: #5a4a3a;
  text-decoration: none;
  font-size: 14px;
}

.footer-link:hover {
  color: #d9984a;
  /* 秋叶橙高亮 */
}

.copyright {
  color: #8a7a6a;
  font-size: 12px;
}

/* 聊天容器样式 */
.chat-container {
  width: 100%;
  max-width: 900px;
  /* 增加容器最大宽度 */
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 400px);
  min-height: 300px;
  transition: all 0.3s ease;
}

.chat-messages {
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  padding: 20px 0;
  flex-grow: 1;
  scroll-behavior: smooth;
}

.chat-message {
  margin-bottom: 20px;
  max-width: 80%;
  animation: fadeIn 0.3s ease;
  position: relative;
}

.user-message {
  align-self: flex-end;
}

.ai-message {
  align-self: flex-start;
}

.message-content {
  display: flex;
  align-items: flex-start;
}

.user-message .message-content {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 10px;
  background-color: #eff4ed;
  font-size: 20px;
  flex-shrink: 0;
}

.ai-message .message-avatar {
  background-color: #556b2f;
  color: white;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 15px;
  line-height: 1.5;
  text-align: left;
  word-wrap: break-word;
  overflow-wrap: break-word;
  max-width: 600px;
  /* 增加最大宽度 */
}

.user-message .message-text {
  background-color: #556b2f;
  color: white;
  border-top-right-radius: 4px;
}

.ai-message .message-text {
  background-color: #eff4ed;
  color: #3c2a1a;
  border-top-left-radius: 4px;
}

/* 错误消息样式 */
.chat-message[data-is-error='true'] .message-text {
  background-color: #fdecec;
  color: #f56c6c;
  border: 1px solid #f56c6c;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  padding: 0 10px;
}

.user-message .message-time {
  text-align: right;
  padding-right: 56px; /*
  Avatar(36) + margin(10*2) */
}

.ai-message .message-time {
  text-align: left;
  padding-left: 56px;
}

/* 系统消息样式 */
.chat-message[data-type='system'] {
  align-self: center;
  max-width: 90%;
}
.chat-message[data-type='system'] .message-content {
  justify-content: center;
}
.chat-message[data-type='system'] .message-avatar {
  display: none; /* 系统消息通常不需要头像 */
}

.chat-message[data-type='system'] .message-text {
  background-color: #f2f6fc;
  color: #909399;
  font-style: italic;
  border: 1px dashed #dcdfe6;
  text-align: center;
}

/* 错误提示样式 */
.error-alert {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 90%;
  max-width: 500px;
  z-index: 9999;
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 加载指示器样式 */
.loading-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(85, 107, 47, 0.1);
  border-radius: 20px;
  padding: 8px 16px;
  margin: 20px auto;
  width: auto;
  max-width: 200px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.loading-dot {
  width: 8px;
  height: 8px;
  background-color: #556b2f;
  border-radius: 50%;
  margin: 0 3px;
  display: inline-block;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dot:nth-child(2) {
  animation-delay: -0.16s;
}

.loading-text {
  color: #556b2f;
  font-size: 14px;
  font-weight: 500;
  margin-left: 8px;
}

@keyframes bounce {
  0%,
  80%,
  100% {
    transform: scale(0);
  }

  40% {
    transform: scale(1);
  }
}

/* Markdown 样式 */
.ai-message .message-text :deep(code) {
  background-color: rgba(0, 0, 0, 0.05);
  padding: 0.2em 0.4em;
  margin: 0;
  font-size: 85%;
  border-radius: 3px;
  font-family:
    SFMono-Regular,
    Consolas,
    Liberation Mono,
    Menlo,
    monospace;
}

.ai-message .message-text :deep(pre) {
  background-color: rgba(0, 0, 0, 0.05);
  padding: 16px;
  border-radius: 6px;
  overflow: auto;
  margin: 10px 0;
  line-height: 1.45;
}

.ai-message .message-text :deep(pre code) {
  background-color: transparent;
  padding: 0;
  font-size: inherit;
  line-height: inherit;
  display: block;
  word-break: normal;
}

.ai-message .message-text :deep(h1),
.ai-message .message-text :deep(h2),
.ai-message .message-text :deep(h3) {
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  font-weight: 600;
  line-height: 1.25;
}

.ai-message .message-text :deep(h1) {
  font-size: 1.5em;
}

.ai-message .message-text :deep(h2) {
  font-size: 1.3em;
}

.ai-message .message-text :deep(h3) {
  font-size: 1.1em;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .search-content {
    padding: 100px 20px 60px;
  }

  .search-container,
  .suggested-searches,
  .chat-container {
    max-width: 100%;
    padding: 0 5px;
  }

  .suggested-items {
    grid-template-columns: 1fr;
    /* 在小屏幕上改为单列 */
  }

  .chat-message {
    max-width: 90%;
  }

  .search-title h1 {
    font-size: 24px;
  }

  .chat-history-active .search-title h1 {
    font-size: 20px;
  }
}

/* 适配较小的屏幕 */
@media (max-width: 480px) {
  .search-title h1 {
    font-size: 20px;
  }

  .chat-history-active .search-title h1 {
    font-size: 18px;
  }

  .chat-container {
    height: calc(100vh - 300px);
  }

  .message-text {
    font-size: 14px;
    padding: 10px 12px;
  }
}
</style>
