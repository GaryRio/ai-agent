<template>
  <ChatRoom
    title="AI 恋爱大师"
    api-endpoint="/ai/love_app/chat/sse"
    app-type="love"
  />
</template>

<script>
import ChatRoom from '../components/ChatRoom.vue'

export default {
  name: 'LoveApp',
  components: {
    ChatRoom
  }
}
</script>
