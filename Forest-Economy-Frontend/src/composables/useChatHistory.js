import { ref } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { getUserConversationsApi } from '@/api/chat'

export function useChatHistory() {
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
}
