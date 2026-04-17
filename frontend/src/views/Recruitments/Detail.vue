<template>
  <div class="container page">
    <section class="panel detail-shell" v-loading="loading">
      <div class="head">
        <div>
          <p class="kicker">招募详情</p>
          <h1>{{ detail?.title || '机会详情' }}</h1>
          <p class="muted">{{ detail?.location || '地点不限' }}</p>
        </div>
        <div class="actions" v-if="loggedIn">
          <el-button type="primary" @click="apply">立即投递</el-button>
          <el-button v-if="canChat" plain @click="startChat">发起沟通</el-button>
        </div>
      </div>

      <div class="nexus-grid cols-2">
        <article class="info-card">
          <h3>机会概览</h3>
          <p class="muted">{{ detail?.description || '暂无描述。' }}</p>
          <div class="meta-list">
            <div><span>类型</span><strong>{{ typeText(detail?.type) }}</strong></div>
            <div><span>待遇</span><strong>{{ detail?.salary || '面议' }}</strong></div>
            <div><span>审核状态</span><strong>{{ auditText(detail?.auditStatus) }}</strong></div>
            <div><span>截止时间</span><strong>{{ formatDate(detail?.deadline) }}</strong></div>
          </div>
        </article>

        <article class="info-card">
          <h3>投递建议</h3>
          <ul class="tips">
            <li>简介尽量简洁，突出结果与贡献。</li>
            <li>写明可投入时间和相关项目经验。</li>
            <li>投递后主动沟通可提升回复效率。</li>
          </ul>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { messages, recruitments } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loggedIn = computed(() => userStore.isLoggedIn)

const loading = ref(false)
const detail = ref<any>(null)
const id = Number(route.params.id)

const canChat = computed(() => {
  if (!detail.value?.publisherId || !userStore.userInfo?.id) {
    return false
  }
  return Number(detail.value.publisherId) !== Number(userStore.userInfo.id)
})

const load = async () => {
  loading.value = true
  try {
    detail.value = await recruitments.detail(id)
  } finally {
    loading.value = false
  }
}

const apply = async () => {
  await recruitments.apply(id, { note: '我对该机会很感兴趣，希望进一步沟通。' })
  ElMessage.success('投递成功')
}

const startChat = async () => {
  if (!detail.value?.publisherId) return
  const conversation = await messages.start({
    targetUserId: detail.value.publisherId,
    sceneType: 'recruitment',
    sceneId: detail.value.id,
  })
  ElMessage.success(`已创建会话 #${conversation.id}`)
  await router.push('/messages')
}

const typeText = (type?: string) => {
  const map: Record<string, string> = {
    internship: '实习',
    recruitment: '全职',
    task: '任务',
    cooperation: '合作',
  }
  return map[type || ''] || type || '未分类'
}

const auditText = (status?: string) => {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

const formatDate = (value?: string) => {
  if (!value) return '未设置'
  return value.slice(0, 16).replace('T', ' ')
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-shell {
  background: linear-gradient(150deg, rgba(15, 139, 141, 0.06), rgba(255, 255, 255, 0.7) 38%);
}

.head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.kicker {
  margin: 0;
  font-size: 12px;
  color: var(--accent-strong);
  font-weight: 700;
  text-transform: uppercase;
}

.head h1 {
  margin: 4px 0 6px;
}

.actions {
  display: flex;
  gap: 8px;
}

.info-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  padding: 16px;
  background: #fff;
}

.info-card h3 {
  margin: 0 0 10px;
}

.meta-list {
  margin-top: 12px;
  display: grid;
  gap: 8px;
}

.meta-list div {
  display: flex;
  justify-content: space-between;
  padding: 8px 10px;
  border-radius: 10px;
  background: #eff7f6;
}

.meta-list span {
  color: var(--text-subtle);
}

.tips {
  margin: 0;
  padding-left: 18px;
  color: var(--text-subtle);
  line-height: 1.7;
}

@media (max-width: 768px) {
  .head {
    flex-direction: column;
  }
}
</style>
