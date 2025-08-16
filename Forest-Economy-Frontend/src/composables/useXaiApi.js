import { ref } from 'vue'

// API配置
const apiConfig = {
  apiKey: import.meta.env.VITE_API_KEY,
  apiEndpoint: import.meta.env.VITE_API_ENDPOINT,
  model: import.meta.env.VITE_MODEL,
}

export function useXaiApi() {
  const isLoading = ref(false)
  const error = ref(null)

  // 调用XAI API
  const callXaiApi = async (message) => {
    const requestOptions = {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${apiConfig.apiKey}`,
      },
      body: JSON.stringify({
        model: apiConfig.model,
        messages: [
          {
            role: 'user',
            content: message,
          },
        ],
        temperature: 0.7,
        max_tokens: 800,
      }),
    }

    try {
      isLoading.value = true
      error.value = null
      const response = await fetch(apiConfig.apiEndpoint, requestOptions)

      if (!response.ok) {
        let errorDetail = ''
        try {
          const errorData = await response.json()
          errorDetail = JSON.stringify(errorData)
        } catch (e) {
          errorDetail = `无法解析错误详情: ${e.message}`
        }
        throw new Error(`API错误: ${response.status} ${response.statusText}. 详情: ${errorDetail}`)
      }

      const data = await response.json()
      const messageContent = data.choices?.[0]?.message?.content

      if (!messageContent) {
        return '未能从API响应中获取到回答'
      }

      return messageContent
    } catch (e) {
      if (
        e.name === 'AbortError' ||
        e.message.includes('network') ||
        e.message.includes('timeout')
      ) {
        e.isNetworkError = true
      }
      error.value = e
      throw e
    } finally {
      isLoading.value = false
    }
  }

  // 生成对话标题
  const generateTitle = async (userMessage) => {
    try {
      const requestOptions = {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${apiConfig.apiKey}`,
        },
        body: JSON.stringify({
          model: apiConfig.model,
          messages: [
            {
              role: 'user',
              content: `根据以下问题生成一个简短的标题（不超过15个字）："${userMessage}"`,
            },
          ],
          temperature: 0.7,
          max_tokens: 50,
        }),
      }

      const response = await fetch(apiConfig.apiEndpoint, requestOptions)

      if (!response.ok) {
        throw new Error(`标题生成API错误: ${response.status}`)
      }

      const data = await response.json()
      let title = data.choices?.[0]?.message?.content?.trim()

      if (title && title.length > 15) {
        title = title.substring(0, 15) + '...'
      }

      title = title.replace(/["']/g, '')
      return title
    } catch (e) {
      console.error('生成标题失败:', e)
      return userMessage.length > 10 ? userMessage.substring(0, 10) + '...' : userMessage
    }
  }

  return {
    isLoading,
    error,
    callXaiApi,
    generateTitle,
  }
}
