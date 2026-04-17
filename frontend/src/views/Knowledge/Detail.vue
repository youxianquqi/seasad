<template>
  <div class="container page">
    <section class="panel" v-loading="loading">
      <div class="article-header">
        <el-button text @click="$router.back()">返回</el-button>
        <h1>{{ article?.title || '文章详情' }}</h1>
        <div class="article-meta-row">
          <span class="muted">发布于 {{ formatDate(article?.publishedAt) }}</span>
          <span class="muted">阅读 {{ article?.viewCount || 0 }}</span>
          <span class="status-tag" :class="statusClass(article?.auditStatus)">{{ statusText(article?.auditStatus) }}</span>
        </div>
        <div class="article-actions" v-if="isMine">
          <el-button type="primary" @click="editMode = true">编辑</el-button>
          <el-button type="danger" @click="handleDelete">删除</el-button>
        </div>
      </div>

      <div class="article-body">
        <pre class="content-text">{{ article?.content || '暂无内容' }}</pre>
      </div>
    </section>

    <el-dialog v-model="editMode" title="编辑文章" width="640px">
      <el-form :model="editForm" label-position="top">
        <el-form-item label="标题"><el-input v-model="editForm.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="editForm.content" type="textarea" :rows="10" /></el-form-item>
        <el-form-item label="可见范围">
          <el-select v-model="editForm.visibility" style="width: 100%">
            <el-option label="公开" value="public" />
            <el-option label="仅社团成员" value="club" />
            <el-option label="私有" value="private" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editMode = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleUpdate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { knowledge } from '@/api/modules'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const id = Number(route.params.id)
const article = ref<any>(null)
const loading = ref(false)
const editMode = ref(false)
const saving = ref(false)
const editForm = reactive({ title: '', content: '', visibility: 'public' })

const isMine = computed(() => article.value && userStore.userInfo?.id === article.value.authorId)

const load = async () => {
  loading.value = true
  try {
    article.value = await knowledge.detail(id)
  } finally {
    loading.value = false
  }
}

const handleUpdate = async () => {
  if (!editForm.title || !editForm.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  saving.value = true
  try {
    await knowledge.update(id, editForm)
    ElMessage.success('已保存')
    editMode.value = false
    await load()
  } finally {
    saving.value = false
  }
}

const handleDelete = async () => {
  await ElMessageBox.confirm('确认删除该文章？此操作不可撤销。', '删除确认', { type: 'warning' })
  await knowledge.delete(id)
  ElMessage.success('已删除')
  history.back()
}

const statusText = (status?: string) => {
  if (status === 'approved') return '通过'
  if (status === 'rejected') return '拒绝'
  return '待审'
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

onMounted(async () => {
  await load()
  if (article.value) {
    editForm.title = article.value.title || ''
    editForm.content = article.value.content || ''
    editForm.visibility = article.value.visibility || 'public'
  }
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-header {
  margin-bottom: 24px;
}

.article-header h1 {
  margin: 12px 0 8px;
}

.article-meta-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.article-actions {
  margin-top: 12px;
}

.article-body {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  padding: 20px;
  background: #fff;
}

.content-text {
  margin: 0;
  white-space: pre-wrap;
  line-height: 1.8;
  font-family: inherit;
  font-size: 15px;
  color: var(--text-main);
}
</style>
