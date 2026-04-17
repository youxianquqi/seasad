<template>
  <div class="container page">
    <section class="panel student-hero">
      <div>
        <p class="hero-kicker">学生日常分区</p>
        <h1>找到你的社群并持续成长</h1>
        <p class="muted">
          按兴趣和学校发现社团，加入团队并保持长期协作活力。
        </p>
      </div>
      <div class="hero-actions">
        <el-input v-model="keyword" placeholder="按社团名或学校搜索" clearable @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </section>

    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">社团广场</h2>
          <p class="section-subtitle">面向高校学生的公开社群。</p>
        </div>
      </div>

      <div v-loading="loading" class="nexus-grid cols-3">
        <article v-for="club in rows" :key="club.id" class="club-card">
          <div class="card-head">
            <h3>{{ club.name }}</h3>
            <span class="status-tag" :class="statusClass(club.certStatus)">
              {{ certText(club.certStatus) }}
            </span>
          </div>
          <p class="muted desc">{{ club.description || '暂无介绍。' }}</p>
          <div class="tiny">{{ club.school || '未知学校' }}</div>
          <div class="tiny">成员 {{ club.memberCount || 0 }}</div>
          <div class="actions">
            <el-button @click="toDetail(club.id)">详情</el-button>
            <el-button v-if="loggedIn" type="primary" plain @click="join(club.id)">加入</el-button>
          </div>
        </article>
      </div>

      <el-empty v-if="!loading && !rows.length" description="未找到社团" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { clubs as clubApi } from '@/api/modules'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loggedIn = computed(() => userStore.isLoggedIn)

const rows = ref<any[]>([])
const keyword = ref('')
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    rows.value = await clubApi.list(keyword.value ? { keyword: keyword.value } : undefined)
  } finally {
    loading.value = false
  }
}

const toDetail = (id: number) => {
  router.push(`/clubs/${id}`)
}

const join = async (id: number) => {
  await clubApi.join(id)
  ElMessage.success('加入申请已提交')
  await load()
}

const certText = (status?: string) => {
  if (status === 'approved') return '已认证'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

const statusClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  return 'warn'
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
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 14px;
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

.hero-actions {
  display: flex;
  gap: 8px;
  width: min(420px, 100%);
}

.club-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  background: #fff;
  padding: 16px;
  min-height: 206px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  transition: transform .15s ease, box-shadow .2s ease;
}

.club-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(21, 77, 179, 0.14);
}

.card-head {
  display: flex;
  justify-content: space-between;
  gap: 8px;
}

.card-head h3 {
  margin: 0;
}

.desc {
  margin: 0;
  min-height: 44px;
}

.actions {
  margin-top: auto;
  display: flex;
  gap: 8px;
}

@media (max-width: 860px) {
  .student-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .hero-actions {
    width: 100%;
    flex-direction: column;
  }
}
</style>
