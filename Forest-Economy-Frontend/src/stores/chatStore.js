import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserConversationsApi } from '@/api/chat'
import { useUserStore } from './userStore'

export const useChatStore = defineStore('chat', () => {
  const userStore = useUserStore()
  const conversations = ref([])

  const fetchUserConversations = async () => {
    if (userStore.isLoggedIn && userStore.userInfo?.id) {
      try {
        const response = await getUserConversationsApi(userStore.userInfo.id)
        conversations.value = response.data || []
      } catch (error) {
        console.error('获取聊天记录失败:', error)
        conversations.value = []
      }
    } else {
      conversations.value = []
    }
  }

  return { conversations, fetchUserConversations }
})
