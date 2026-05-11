<template>
  <ChatRoom
    title="AI 超级智能体"
    api-endpoint="/ai/manus/chat"
    app-type="manus"
  />
</template>

<script>
import ChatRoom from '../components/ChatRoom.vue'

export default {
  name: 'ManusApp',
  components: {
    ChatRoom
  }
}
</script>
