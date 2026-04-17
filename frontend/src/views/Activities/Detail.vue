<template>
  <div class="container page">
    <section class="panel detail-shell" v-loading="loading">
      <div class="head">
        <div>
          <p class="kicker">活动详情</p>
          <h1>{{ detail?.title || '活动详情' }}</h1>
          <p class="muted">{{ detail?.location || '地点待定' }}</p>
        </div>
        <div class="actions" v-if="loggedIn">
          <el-button type="primary" @click="register">立即报名</el-button>
          <el-button @click="cancel">取消报名</el-button>
        </div>
      </div>

      <div class="nexus-grid cols-2">
        <article class="info-card">
          <h3>活动信息</h3>
          <p class="muted">{{ detail?.description || '暂无活动介绍。' }}</p>
          <div class="meta-list">
            <div><span>开始时间</span><strong>{{ formatDate(detail?.startTime) }}</strong></div>
            <div><span>结束时间</span><strong>{{ formatDate(detail?.endTime) }}</strong></div>
            <div><span>已报名</span><strong>{{ detail?.registeredCount || 0 }}</strong></div>
          </div>
        </article>
        <article class="info-card">
          <h3>参与须知</h3>
          <ul class="tips">
            <li>报名后可在个人中心跟踪状态。</li>
            <li>请在活动开始前到场签到。</li>
            <li>若行程变化，请尽早取消报名。</li>
          </ul>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { activities } from '@/api/modules'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const loggedIn = computed(() => userStore.isLoggedIn)

const id = Number(route.params.id)
const detail = ref<any>(null)
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    detail.value = await activities.detail(id)
  } finally {
    loading.value = false
  }
}

const register = async () => {
  await activities.register(id)
  ElMessage.success('报名成功')
  await load()
}

const cancel = async () => {
  await activities.cancel(id)
  ElMessage.success('已取消报名')
  await load()
}

const formatDate = (value?: string) => {
  if (!value) return '待定'
  return value.replace('T', ' ').slice(0, 16)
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
  background: linear-gradient(140deg, rgba(31, 111, 235, 0.08), rgba(255, 255, 255, 0.72) 36%);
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
  background: #f3f6fb;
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
