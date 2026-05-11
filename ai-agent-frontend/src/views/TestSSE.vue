<template>
  <div class="test-sse">
    <h2>SSE连接测试</h2>
    <div class="test-controls">
      <button @click="testConnection" :disabled="isTesting">测试连接</button>
      <button @click="clearLogs">清除日志</button>
    </div>

    <div class="test-logs">
      <h3>连接日志:</h3>
      <div class="logs-container">
        <div v-for="(log, index) in logs" :key="index" class="log-entry">
          <span class="timestamp">{{ formatTime(log.timestamp) }}</span>
          <span class="level" :class="log.level">{{ log.level.toUpperCase() }}</span>
          <span class="message">{{ log.message }}</span>
        </div>
      </div>
    </div>

    <div class="back-link">
      <button @click="goBack">返回主页</button>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'TestSSE',
  setup() {
    const router = useRouter()
    const logs = ref([])
    const isTesting = ref(false)
    const hasReceivedAnyData = ref(false)
    const eventSource = ref(null)

    const addLog = (level, message) => {
      logs.value.push({
        timestamp: new Date(),
        level,
        message
      })
    }

    const formatTime = (timestamp) => {
      return new Date(timestamp).toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        fractionalSecondDigits: 3
      })
    }

    const testConnection = () => {
      if (isTesting.value) return

      isTesting.value = true
      addLog('info', '开始测试SSE连接...')

      const testMessage = '你好，这是一个测试消息'
      const testChatId = 'test_' + Date.now()

      const params = new URLSearchParams({
        message: testMessage,
        chatId: testChatId
      })

      const url = `http://localhost:8123/api/ai/love_app/chat/sse?${params}`

      addLog('info', `连接URL: ${url}`)

      try {
        eventSource.value = new EventSource(url)
        hasReceivedAnyData.value = false

        eventSource.value.onopen = () => {
          addLog('success', 'SSE连接已建立')
        }

        eventSource.value.onmessage = (event) => {
          addLog('data', `收到数据: "${event.data}"`)
          hasReceivedAnyData.value = true

          // 显示流式效果
          const data = event.data.trim()
          if (data && data !== '[DONE]' && !data.includes('[DONE]')) {
            let cleanData = data
            if (data.startsWith('data: ')) {
              cleanData = data.substring(6)
            }
            const doneIndex = cleanData.indexOf('[DONE]')
            if (doneIndex !== -1) {
              cleanData = cleanData.substring(0, doneIndex)
            }

            // 实时更新显示（这里只是演示，实际应用中应该有更好的UI）
            addLog('stream', `流式内容: ${cleanData}`)
          }
        }

        eventSource.value.onerror = (error) => {
          addLog('error', `连接错误: ${error}`)
          addLog('error', `ReadyState: ${eventSource.value.readyState}`)

          // 只有在没有收到任何数据时才认为连接失败
          if (!hasReceivedAnyData.value) {
            addLog('error', '连接失败：未收到任何数据')
          } else {
            addLog('info', '连接结束：已收到数据')
          }

          isTesting.value = false
          eventSource.value.close()
        }

        // 设置超时
        setTimeout(() => {
          if (eventSource.value && eventSource.value.readyState !== 2) {
            addLog('warning', '测试超时，关闭连接')
            eventSource.value.close()
            isTesting.value = false
          }
        }, 10000)

      } catch (error) {
        addLog('error', `创建连接失败: ${error.message}`)
        isTesting.value = false
      }
    }

    const clearLogs = () => {
      logs.value = []
    }

    const goBack = () => {
      if (eventSource.value) {
        eventSource.value.close()
      }
      router.push('/')
    }

    return {
      logs,
      isTesting,
      testConnection,
      clearLogs,
      goBack,
      formatTime
    }
  }
}
</script>

<style scoped>
.test-sse {
  max-width: 800px;
  margin: 0 auto;
  padding: 2rem;
}

.test-controls {
  display: flex;
  gap: 1rem;
  margin-bottom: 2rem;
}

.test-controls button {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}

.test-controls button:first-child {
  background-color: #007bff;
  color: white;
}

.test-controls button:first-child:disabled {
  background-color: #6c757d;
  cursor: not-allowed;
}

.test-controls button:last-child {
  background-color: #6c757d;
  color: white;
}

.test-logs {
  background-color: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 4px;
  padding: 1rem;
}

.test-logs h3 {
  margin-top: 0;
  margin-bottom: 1rem;
}

.logs-container {
  max-height: 400px;
  overflow-y: auto;
  font-family: monospace;
  font-size: 0.9rem;
}

.log-entry {
  display: flex;
  gap: 1rem;
  margin-bottom: 0.5rem;
  padding: 0.25rem;
  border-radius: 2px;
}

.timestamp {
  color: #6c757d;
  min-width: 100px;
}

.level {
  font-weight: bold;
  min-width: 60px;
  text-align: center;
  border-radius: 2px;
  padding: 0.1rem 0.3rem;
}

.level.info {
  background-color: #d1ecf1;
  color: #0c5460;
}

.level.success {
  background-color: #d4edda;
  color: #155724;
}

.level.warning {
  background-color: #fff3cd;
  color: #856404;
}

.level.error {
  background-color: #f8d7da;
  color: #721c24;
}

.level.data {
  background-color: #e2e3e5;
  color: #383d41;
}

.level.stream {
  background-color: #cce5ff;
  color: #004085;
}

.back-link {
  margin-top: 2rem;
  text-align: center;
}

.back-link button {
  padding: 0.75rem 1.5rem;
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
}
</style>
