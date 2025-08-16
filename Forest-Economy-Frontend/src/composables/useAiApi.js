import { ref } from 'vue'
import OpenAI from 'openai'

// 建议将 client 的初始化逻辑放在一个单独的文件中，避免重复创建
const client = new OpenAI({
  apiKey: import.meta.env.VITE_API_KEY, // ⚠️ 警告：在前端暴露 API 密钥是不安全的，这里仅为演示目的。生产环境中应通过后端服务器调用。
  baseURL: 'https://api.deepseek.com',
  dangerouslyAllowBrowser: true,
})

export function useAiApi() {
  const isLoading = ref(false)
  const error = ref(null)

  /**
   * 调用 AI API 获取聊天回复
   * @param {string} message - 用户发送的消息
   * @returns {Promise<string>} AI 的回复内容
   */
  const callAiApi = async (message) => {
    try {
      isLoading.value = true
      error.value = null
      const completion = await client.chat.completions.create({
        model: 'deepseek-reasoner',
        messages: [{ role: 'user', content: String(message ?? '') }],
        temperature: 0.7,
        max_tokens: 800,
      })
      return completion.choices?.[0]?.message?.content || '未能从API响应中获取到回答'
    } catch (e) {
      error.value = e
      throw e // 将错误继续向上抛出，以便调用方可以处理
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 根据用户消息生成一个简短的对话标题
   * @param {string} userMessage - 用户的原始消息
   * @returns {Promise<string>} 生成的标题
   */
  const generateTitle = async (userMessage) => {
    const messageString = String(userMessage ?? '')
    try {
      const completion = await client.chat.completions.create({
        model: 'deepseek-chat',
        messages: [
          {
            role: 'user',
            content: `根据以下问题生成一个简短的标题（不超过10个字）："${messageString}"。请只输出标题本身，不要包含任何引号或多余的解释。`,
          },
        ],
        temperature: 0.7,
      })

      // 1. 获取AI返回的标题，并提供一个安全的默认值（空字符串）
      let title = completion.choices?.[0]?.message?.content?.trim() || ''

      // 2. 移除AI可能添加的任何形式的引号
      title = title.replace(/["'“”‘’]/g, '')

      // 3. 如果标题过长，则进行截断
      if (title.length > 15) {
        title = title.substring(0, 15) + '...'
      }

      // 4. 如果处理后标题为空，则使用用户消息作为回退
      if (!title) {
        return messageString.length > 10 ? messageString.substring(0, 10) + '...' : messageString
      }

      return title
    } catch (e) {
      console.error('生成标题失败:', e)
      error.value = e
      // 在API调用失败时，使用用户消息截断作为回退方案
      return messageString.length > 10 ? messageString.substring(0, 10) + '...' : messageString
    }
  }

  return { isLoading, error, callAiApi, generateTitle }
}
