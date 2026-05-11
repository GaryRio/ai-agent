<template>
  <div class="chat-room">
    <header class="chat-header">
      <button class="back-btn" @click="goBack">← 返回</button>
      <h2>{{ title }}</h2>
      <div class="chat-info">
        <span class="chat-id">房间ID: {{ chatId }}</span>
      </div>
    </header>

    <div class="chat-messages" ref="messagesContainer">
      <div
        v-for="(message, index) in messages"
        :key="index"
        :class="['message', message.sender === 'user' ? 'user-message' : 'ai-message']"
      >
        <div class="message-avatar">
          <img
            :src="message.sender === 'user' ? getUserAvatar() : getAiAvatar()"
            :alt="message.sender === 'user' ? '用户头像' : 'AI头像'"
            class="avatar-img"
          />
        </div>
        <div class="message-content">
          <div class="message-text" v-html="parseMarkdown(message.text)"></div>
          <div class="message-time">{{ formatTime(message.timestamp) }}</div>
        </div>
      </div>

      <!-- 流式显示的AI消息（仅Love应用使用） -->
      <div v-if="appType === 'love' && streamingMessage" class="message ai-message streaming">
        <div class="message-avatar">
          <img
            :src="getAiAvatar()"
            alt="AI头像"
            class="avatar-img"
          />
        </div>
        <div class="message-content">
          <div class="message-text" v-html="streamingMessageHtml"></div>
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>

      <div v-else-if="isTyping" class="message ai-message typing">
        <div class="message-avatar">
          <img
            :src="getAiAvatar()"
            alt="AI头像"
            class="avatar-img"
          />
        </div>
        <div class="message-content">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input">
      <form @submit.prevent="sendMessage">
        <input
          v-model="inputMessage"
          type="text"
          placeholder="输入您的问题..."
          :disabled="isTyping"
          @keydown.enter.prevent="sendMessage"
        />
        <button type="submit" :disabled="isTyping || !inputMessage.trim()">
          发送
        </button>
      </form>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import MarkdownIt from 'markdown-it'

export default {
  name: 'ChatRoom',
  props: {
    title: {
      type: String,
      required: true
    },
    apiEndpoint: {
      type: String,
      required: true
    },
    appType: {
      type: String,
      default: 'love' // 'love' 或 'manus'
    }
  },
  setup(props) {
    const router = useRouter()
    const messages = ref([])
    const inputMessage = ref('')
    const isTyping = ref(false)
    const chatId = ref('')
    const messagesContainer = ref(null)
    const eventSource = ref(null)
    const streamingMessage = ref('')
    const hasReceivedAnyData = ref(false)

    // 初始化markdown解析器
    const md = new MarkdownIt({
      html: false, // 禁用HTML标签
      linkify: true, // 自动转换URL为链接
      typographer: true, // 智能标点
      breaks: true // 将换行符转换为<br>标签
    })

    // 解析markdown的方法
    const parseMarkdown = (text) => {
      if (!text) return ''
      return md.render(text)
    }

    // 获取AI头像
    const getAiAvatar = () => {
      if (props.appType === 'manus') {
        // Manus AI头像 - 蓝色机器人
        return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjAiIGN5PSIyMCIgcj0iMjAiIGZpbGw9IiMwMDdiZmYiLz4KPHBhdGggZD0iTTIwIDI1QzIyLjIwOTEgMjUgMjQgMjIuMjA5MSAyNCAyMEMyNCAxNy43OTA5IDIyLjIwOTEgMTYgMjAgMTZDMTcuNzkwOSAxNiAxNiAxNy43OTA5IDE2IDIwQzE2IDIyLjIwOTEgMTcuNzkwOSAyNSAyMCAyNVoiIGZpbGw9IndoaXRlIi8+CjxjaXJjbGUgY3g9IjE2IiBjeT0iMTgiIHI9IjEiIGZpbGw9IndoaXRlIi8+CjxjaXJjbGUgY3g9IjI0IiBjeT0iMTgiIHI9IjEiIGZpbGw9IndoaXRlIi8+CjxwYXRoIGQ9Ik0xNSAyN0gxOFYyN0gxNVoiIGZpbGw9IndoaXRlIi8+CjxwYXRoIGQ9Ik0yMiAyN0gyNVYyN0gyMloiIGZpbGw9IndoaXRlIi8+Cjwvc3ZnPgo='
      } else {
        // Love AI头像 - 粉色爱心机器人
        return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjAiIGN5PSIyMCIgcj0iMjAiIGZpbGw9IiNmZjY5YjQiLz4KPHBhdGggZD0iTTIwIDI1QzIyLjIwOTEgMjUgMjQgMjIuMjA5MSAyNCAyMEMyNCAxNy43OTA5IDIyLjIwOTEgMTYgMjAgMTZDMTcuNzkwOSAxNiAxNiAxNy43OTA5IDE2IDIwQzE2IDIyLjIwOTEgMTcuNzkwOSAyNSAyMCAyNVoiIGZpbGw9IndoaXRlIi8+CjxwYXRoIGQ9Ik0xNiAxOEgxOFYxOEgxNloiIGZpbGw9IiNmZjY5YjQiLz4KPHBhdGggZD0iTTIyIDE4SDI0VjE4SDIyWiIgZmlsbD0iI2ZmNjliNCIvPgo8cGF0aCBkPSJNMjAgMTJDMjMuMTM4IDEyIDI2IDE0Ljg2MiAyNiAxOEMyNiAyMS4xMzggMjMuMTM4IDI0IDIwIDI0QzE2Ljg2MiAyNCAxNCAyMS4xMzggMTQgMThDMTQgMTQuODYyIDE2Ljg2MiAxMiAyMCAxMlpNMjAgMTVBMiAyIDAgMCAxIDIyIDE4QzIyIDE5LjEwNDYgMjEuMTA0NiAyMCAyMCAyMEMxOC44OTU0IDIwIDE4IDE5LjEwNDYgMTggMThDMTggMTYuODk1NCAxOC44OTU0IDE1IDIwIDE1WiIgZmlsbD0id2hpdGUiLz4KPC9zdmc+Cg=='
      }
    }

    // 获取用户头像
    const getUserAvatar = () => {
      return 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAiIGhlaWdodD0iNDAiIHZpZXdCb3g9IjAgMCA0MCA0MCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPGNpcmNsZSBjeD0iMjAiIGN5PSIyMCIgcj0iMjAiIGZpbGw9IiM2ZjczODUiLz4KPHBhdGggZD0iTTIwIDI1QzIyLjIwOTEgMjUgMjQgMjIuMjA5MSAyNCAyMEMyNCAxNy43OTA5IDIyLjIwOTEgMTYgMjAgMTZDMTcuNzkwOSAxNiAxNiAxNy43OTA5IDE2IDIwQzE2IDIyLjIwOTEgMTcuNzkwOSAyNSAyMCAyNVoiIGZpbGw9IndoaXRlIi8+CjxjaXJjbGUgY3g9IjE2IiBjeT0iMTgiIHI9IjEiIGZpbGw9IndoaXRlIi8+CjxjaXJjbGUgY3g9IjI0IiBjeT0iMTgiIHI9IjEiIGZpbGw9IndoaXRlIi8+Cjwvc3ZnPgo='
    }

    // 为流式消息创建计算属性
    const streamingMessageHtml = computed(() => {
      if (!streamingMessage.value) return ''
      return md.render(streamingMessage.value)
    })

    const generateChatId = () => {
      return Date.now().toString(36) + Math.random().toString(36).substr(2)
    }

    const goBack = () => {
      if (eventSource.value) {
        eventSource.value.close()
      }
      router.push('/')
    }

    const formatTime = (timestamp) => {
      return new Date(timestamp).toLocaleTimeString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    const addMessage = (text, sender) => {
      messages.value.push({
        text,
        sender,
        timestamp: new Date()
      })
      nextTick(() => {
        scrollToBottom()
      })
    }

    const scrollToBottom = () => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }

    const sendMessage = async () => {
      const message = inputMessage.value.trim()
      if (!message || isTyping.value) return

      addMessage(message, 'user')
      inputMessage.value = ''
      isTyping.value = true

      try {
        const params = new URLSearchParams({
          message: message,
          ...(chatId.value && { chatId: chatId.value })
        })

        // const url = `http://localhost:8123/api${props.apiEndpoint}?${params}`
        const url = `/api${props.apiEndpoint}?${params}`

        eventSource.value = new EventSource(url)
        streamingMessage.value = ''
        hasReceivedAnyData.value = false

        eventSource.value.onopen = () => {
          console.log('SSE connection opened')
        }

        eventSource.value.onmessage = (event) => {
          console.log('SSE message received:', event.data)
          const data = event.data.trim()

          // 处理不同的结束信号
          if (data === '[DONE]' || data === '' || data.includes('[DONE]')) {
            if (props.appType === 'love' && streamingMessage.value) {
              addMessage(streamingMessage.value, 'ai')
              console.log('Final message:', streamingMessage.value)
            }
            streamingMessage.value = ''
            isTyping.value = false
            eventSource.value.close()
            return
          }

          // 处理数据，移除可能的前缀
          let cleanData = data
          if (data.startsWith('data: ')) {
            cleanData = data.substring(6)
          }

          // 如果数据包含结束标记，只取前面的内容
          const doneIndex = cleanData.indexOf('[DONE]')
          if (doneIndex !== -1) {
            cleanData = cleanData.substring(0, doneIndex)
          }

          if (props.appType === 'manus') {
            // Manus应用：每个消息都是独立的步骤，立即显示为新消息
            if (cleanData.trim()) {
              addMessage(cleanData, 'ai')
              console.log('Manus step message:', cleanData)
              // 短暂延迟后继续显示打字指示器，为下一个步骤做准备
              setTimeout(() => {
                if (isTyping.value && eventSource.value && eventSource.value.readyState === 1) {
                  // 仍在连接中，继续显示打字指示器
                }
              }, 500)
            }
          } else {
            // Love应用：累积流式输出
            streamingMessage.value += cleanData
            console.log('Streaming message:', streamingMessage.value)
          }

          hasReceivedAnyData.value = true

          // 自动滚动到底部
          nextTick(() => {
            scrollToBottom()
          })
        }

        eventSource.value.onerror = (error) => {
          console.error('SSE Error:', error)
          console.error('EventSource readyState:', eventSource.value.readyState)
          console.error('EventSource URL:', eventSource.value.url)

          // 如果有未保存的流式消息，先保存它
          if (streamingMessage.value) {
            addMessage(streamingMessage.value, 'ai')
            console.log('Streaming message saved on error:', streamingMessage.value)
            hasReceivedAnyData.value = true
          }

          streamingMessage.value = ''
          isTyping.value = false

          if (eventSource.value) {
            eventSource.value.close()
          }

          // 只有在整个会话中都没有收到任何有效数据的情况下才显示错误信息
          // 避免在正常结束时显示错误
          if (!hasReceivedAnyData.value) {
            console.log('No data received during session, showing error message')
            addMessage('连接服务器失败，请检查网络连接或稍后再试。', 'ai')
          } else {
            console.log('Data was received during session, not showing error message')
          }
        }

      } catch (error) {
        console.error('发送消息失败:', error)
        addMessage('抱歉，发生了错误，请稍后再试。', 'ai')
        isTyping.value = false
      }
    }

    onMounted(() => {
      chatId.value = generateChatId()
      addMessage(`欢迎使用${props.title}！请开始您的对话。`, 'ai')
    })

    onUnmounted(() => {
      if (eventSource.value) {
        eventSource.value.close()
      }
    })

    return {
      messages,
      inputMessage,
      isTyping,
      chatId,
      messagesContainer,
      streamingMessage,
      streamingMessageHtml,
      hasReceivedAnyData,
      parseMarkdown,
      getAiAvatar,
      getUserAvatar,
      goBack,
      formatTime,
      sendMessage
    }
  }
}
</script>

<style scoped>
/* Markdown 样式需要deep选择器，因为内容是通过v-html动态插入的 */
.chat-room {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fa;
}

.chat-header {
  background: white;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #e9ecef;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.back-btn {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #6c757d;
  padding: 0.5rem;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.back-btn:hover {
  background-color: #f8f9fa;
}

.chat-header h2 {
  flex: 1;
  color: #333;
  margin: 0;
  font-size: 1.2rem;
  font-weight: 600;
}

.chat-info {
  color: #6c757d;
  font-size: 0.9rem;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.message {
  display: flex;
  gap: 0.75rem;
  margin-bottom: 1rem;
  align-items: flex-start;
}

.user-message {
  flex-direction: row-reverse;
}

.ai-message {
  flex-direction: row;
}

.message-avatar {
  flex-shrink: 0;
}

.avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e9ecef;
  transition: border-color 0.2s;
}

.message:hover .avatar-img {
  border-color: #007bff;
}

.message-content {
  max-width: calc(100% - 60px);
  padding: 0.75rem 1rem;
  border-radius: 18px;
  position: relative;
  flex: 1;
}

.user-message .message-content {
  background-color: #007bff;
  color: white;
  border-bottom-right-radius: 4px;
  margin-left: auto;
}

.ai-message .message-content {
  background-color: white;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  margin-right: auto;
}

.message-text {
  line-height: 1.4;
  word-wrap: break-word;
  white-space: pre-wrap;
}

/* Markdown 样式 - 使用deep选择器以应用到v-html内容 */
.message-text :deep(h1),
.message-text :deep(h2),
.message-text :deep(h3),
.message-text :deep(h4),
.message-text :deep(h5),
.message-text :deep(h6) {
  margin: 0.5rem 0;
  font-weight: 600;
}

.message-text :deep(h1) { font-size: 1.4em; }
.message-text :deep(h2) { font-size: 1.3em; }
.message-text :deep(h3) { font-size: 1.2em; }
.message-text :deep(h4) { font-size: 1.1em; }

.message-text :deep(p) {
  margin: 0.5rem 0;
}

.message-text :deep(ul),
.message-text :deep(ol) {
  margin: 0.5rem 0;
  padding-left: 1.5rem;
}

.message-text :deep(li) {
  margin: 0.25rem 0;
}

.message-text :deep(blockquote) {
  margin: 0.5rem 0;
  padding-left: 1rem;
  border-left: 3px solid #007bff;
  color: #6c757d;
  font-style: italic;
}

.message-text :deep(code) {
  background-color: #f8f9fa;
  padding: 0.125rem 0.25rem;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 0.9em;
}

.message-text :deep(pre) {
  background-color: #f8f9fa;
  padding: 0.75rem;
  border-radius: 4px;
  overflow-x: auto;
  margin: 0.5rem 0;
  border: 1px solid #e9ecef;
}

.message-text :deep(pre code) {
  background: none;
  padding: 0;
  border-radius: 0;
}

.message-text :deep(a) {
  color: #007bff;
  text-decoration: none;
}

.message-text :deep(a:hover) {
  text-decoration: underline;
}

.message-text :deep(strong),
.message-text :deep(b) {
  font-weight: 600;
}

.message-text :deep(em),
.message-text :deep(i) {
  font-style: italic;
}

.message-text :deep(hr) {
  border: none;
  border-top: 1px solid #e9ecef;
  margin: 1rem 0;
}

.message-time {
  font-size: 0.75rem;
  opacity: 0.7;
  margin-top: 0.25rem;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 0.5rem 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #6c757d;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }

.streaming {
  opacity: 0.9;
}

.streaming .message-text {
  position: relative;
}

.streaming .message-text::after {
  content: '|';
  animation: blink 1s infinite;
  color: #007bff;
  font-weight: bold;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.chat-input {
  background: white;
  padding: 1rem 1.5rem;
  border-top: 1px solid #e9ecef;
}

.chat-input form {
  display: flex;
  gap: 0.5rem;
}

.chat-input input {
  flex: 1;
  padding: 0.75rem 1rem;
  border: 1px solid #dee2e6;
  border-radius: 25px;
  outline: none;
  font-size: 1rem;
}

.chat-input input:focus {
  border-color: #007bff;
}

.chat-input button {
  padding: 0.75rem 1.5rem;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.2s;
}

.chat-input button:hover:not(:disabled) {
  background-color: #0056b3;
}

.chat-input button:disabled {
  background-color: #6c757d;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .message {
    gap: 0.5rem;
  }

  .avatar-img {
    width: 32px;
    height: 32px;
  }

  .message-content {
    max-width: calc(100% - 50px);
    padding: 0.5rem 0.75rem;
  }

  .message-text {
    font-size: 0.9rem;
  }

  .chat-header {
    padding: 0.75rem 1rem;
  }

  .chat-header h2 {
    font-size: 1.1rem;
  }

  .chat-input {
    padding: 0.75rem 1rem;
  }

  .chat-input input {
    padding: 0.5rem 0.75rem;
    font-size: 0.9rem;
  }

  .chat-input button {
    padding: 0.5rem 1rem;
    font-size: 0.9rem;
  }
}
</style>
