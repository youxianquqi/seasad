<template>
  <div class="container page">
    <section class="panel chat-shell">
      <aside class="conversation-list">
        <div class="list-head">
          <h3>会话列表</h3>
          <span class="tiny">共 {{ conversations.length }} 个</span>
        </div>
        <el-empty v-if="!conversations.length" description="暂无会话" />
        <button
          v-for="conversation in conversations"
          v-else
          :key="conversation.id"
          class="conversation-item"
          :class="{ active: conversation.id === activeConversationId }"
          @click="selectConversation(conversation.id)"
        >
          <span>会话 #{{ conversation.id }}</span>
          <span class="tiny">{{ formatDate(conversation.updatedAt || conversation.createdAt) }}</span>
        </button>
      </aside>

      <main class="message-panel">
        <div class="list-head">
          <h3>消息内容</h3>
          <span class="tiny" v-if="activeConversationId">当前会话 #{{ activeConversationId }}</span>
        </div>
        <div class="chat-list">
          <el-empty v-if="!messagesList.length" description="暂无消息" />
          <div v-for="message in messagesList" :key="message.id" class="bubble">
            <div class="meta">发送人 {{ message.senderId }} · {{ formatDate(message.createdAt) }}</div>
            <div>{{ message.content }}</div>
          </div>
        </div>
        <el-input
          v-model="content"
          type="textarea"
          :rows="3"
          placeholder="输入消息内容"
          :disabled="!activeConversationId"
        />
        <div class="send-wrap">
          <el-button type="primary" :disabled="!activeConversationId || !content.trim()" @click="send">
            发送消息
          </el-button>
        </div>
      </main>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { messages } from '@/api/modules'
import { ElMessage } from 'element-plus'

const conversations = ref<any[]>([])
const messagesList = ref<any[]>([])
const activeConversationId = ref<number | null>(null)
const content = ref('')

const loadConversations = async () => {
  conversations.value = await messages.conversations()
  if (conversations.value.length && !activeConversationId.value) {
    await selectConversation(conversations.value[0].id)
  }
}

const selectConversation = async (id: number) => {
  activeConversationId.value = id
  messagesList.value = await messages.history(id)
}

const send = async () => {
  if (!activeConversationId.value || !content.value.trim()) {
    return
  }
  await messages.send(activeConversationId.value, { content: content.value })
  content.value = ''
  await selectConversation(activeConversationId.value)
  ElMessage.success('发送成功')
}

const formatDate = (value?: string) => {
  if (!value) return '刚刚'
  return value.replace('T', ' ').slice(0, 16)
}

onMounted(loadConversations)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-shell {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 14px;
  padding: 14px;
}

.conversation-list,
.message-panel {
  border: 1px solid var(--line-soft);
  border-radius: 14px;
  background: #fff;
  padding: 12px;
}

.list-head {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  align-items: center;
  margin-bottom: 10px;
}

.list-head h3 {
  margin: 0;
}

.conversation-item {
  width: 100%;
  border: 1px solid transparent;
  background: #f3f6fb;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 8px;
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 2px;
  cursor: pointer;
}

.conversation-item.active {
  border-color: #cfe1ff;
  background: #ecf3ff;
}

.chat-list {
  min-height: 280px;
  max-height: 440px;
  overflow: auto;
  padding-right: 4px;
  margin-bottom: 12px;
}

.bubble {
  border: 1px solid #e2e8f3;
  border-radius: 12px;
  padding: 10px;
  margin-bottom: 8px;
  background: #fafcff;
}

.meta {
  color: var(--text-faint);
  font-size: 12px;
  margin-bottom: 6px;
}

.send-wrap {
  margin-top: 10px;
  text-align: right;
}

@media (max-width: 900px) {
  .chat-shell {
    grid-template-columns: 1fr;
  }
}
</style>
