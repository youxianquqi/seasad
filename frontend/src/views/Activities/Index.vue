<template>
  <div class="container page">
    <section class="panel student-hero">
      <div>
        <p class="hero-kicker">学生日常分区</p>
        <h1>校园活动中心</h1>
        <p class="muted">快速参与已发布活动，并集中管理你的报名状态。</p>
      </div>
    </section>

    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">活动大厅</h2>
          <p class="section-subtitle">按时间排序展示社团已发布活动。</p>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="title" label="活动名称" min-width="230" />
        <el-table-column prop="location" label="活动地点" min-width="150" />
        <el-table-column label="开始时间" min-width="180">
          <template #default="{ row }">{{ formatDate(row.startTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <span class="status-tag ok">{{ row.status || '已发布' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="toDetail(row.id)">详情</el-button>
            <el-button v-if="loggedIn" link @click="register(row.id)">报名</el-button>
            <el-button v-if="loggedIn" link @click="cancel(row.id)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !rows.length" description="暂无活动数据" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { activities } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loggedIn = computed(() => userStore.isLoggedIn)

const loading = ref(false)
const rows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    rows.value = await activities.list()
  } finally {
    loading.value = false
  }
}

const toDetail = (id: number) => router.push(`/activities/${id}`)

const register = async (id: number) => {
  await activities.register(id)
  ElMessage.success('报名成功')
  await load()
}

const cancel = async (id: number) => {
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

.student-hero {
  background: linear-gradient(130deg, rgba(31, 111, 235, 0.09), rgba(21, 77, 179, 0.03));
}

.student-hero h1 {
  margin: 4px 0 8px;
}

.hero-kicker {
  margin: 0;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--accent-strong);
}
</style>
