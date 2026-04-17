<template>
  <div class="container page">
    <section class="panel student-hero">
      <div>
        <p class="hero-kicker">学生日常分区</p>
        <h1>可复用的校园实践知识库</h1>
        <p class="muted">沉淀社团与活动中的有效方法，并在团队间共享复用。</p>
      </div>
      <div class="hero-actions" v-if="loggedIn">
        <router-link class="ghost-chip" to="/knowledge/mine">我的文章</router-link>
        <el-button type="primary" @click="openCreate = true">发布文章</el-button>
      </div>
    </section>

    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">知识文章</h2>
          <p class="section-subtitle">公开文章流，含审核状态标识。</p>
        </div>
      </div>

      <div v-loading="loading" class="article-grid">
        <article
          v-for="item in rows"
          :key="item.id"
          class="article-card"
          @click="$router.push(`/knowledge/${item.id}`)"
        >
          <h3 class="article-title">{{ item.title }}</h3>
          <p class="article-preview">{{ truncate(item.content, 140) }}</p>
          <div class="article-meta">
            <span class="muted">{{ formatDate(item.publishedAt) }}</span>
            <span class="status-tag" :class="statusClass(item.auditStatus)">{{ statusText(item.auditStatus) }}</span>
          </div>
        </article>
      </div>

      <el-empty v-if="!loading && !rows.length" description="暂无文章" />
    </section>

    <el-dialog v-model="openCreate" title="发布文章" width="680px">
      <el-form :model="form" label-position="top">
        <el-form-item label="关联社团 ID">
          <el-input v-model.number="form.clubId" placeholder="可选：关联到某个社团" />
        </el-form-item>
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
        <el-form-item label="可见范围">
          <el-select v-model="form.visibility" style="width: 100%">
            <el-option label="公开" value="public" />
            <el-option label="私有" value="private" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="openCreate = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="createArticle">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { knowledge } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loggedIn = computed(() => userStore.isLoggedIn)

const loading = ref(false)
const rows = ref<any[]>([])
const openCreate = ref(false)
const submitting = ref(false)

const form = reactive({
  clubId: undefined as number | undefined,
  title: '',
  content: '',
  visibility: 'public',
})

const load = async () => {
  loading.value = true
  try {
    rows.value = await knowledge.list()
  } finally {
    loading.value = false
  }
}

const createArticle = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  submitting.value = true
  try {
    await knowledge.create(form)
    ElMessage.success('文章发布成功')
    openCreate.value = false
    form.title = ''
    form.content = ''
    form.clubId = undefined
    await load()
  } finally {
    submitting.value = false
  }
}

const truncate = (text: string, len: number) => {
  if (!text) return ''
  return text.length > len ? `${text.slice(0, len)}...` : text
}

const statusText = (status?: string) => {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

const statusClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  return 'warn'
}

const formatDate = (value?: string) => {
  if (!value) return '未发布'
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
}

.article-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.article-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  padding: 16px;
  background: #fff;
  cursor: pointer;
  transition: box-shadow .2s ease, transform .15s ease;
}

.article-card:hover {
  box-shadow: 0 10px 24px rgba(21, 77, 179, 0.14);
  transform: translateY(-2px);
}

.article-title {
  margin: 0 0 8px;
  font-size: 16px;
  color: var(--text-main);
}

.article-preview {
  margin: 0 0 12px;
  color: var(--text-subtle);
  line-height: 1.6;
  font-size: 14px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

@media (max-width: 860px) {
  .student-hero {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
