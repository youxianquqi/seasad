<template>
  <div class="container page">
    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">我的文章</h2>
          <p class="section-subtitle">管理你发布的知识库文章。</p>
        </div>
        <el-button @click="$router.back()">返回知识库</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="审核状态" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="statusClass(row.auditStatus)">{{ statusText(row.auditStatus) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="阅读" width="80" />
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">{{ formatDate(row.publishedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/knowledge/${row.id}`)">查看</el-button>
            <el-button type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination layout="prev, pager, next" :total="total" :page-size="pageSize" :current-page="page" @current-change="onPage" />
      </div>

      <el-empty v-if="!loading && !rows.length" description="暂无文章" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { knowledge } from '@/api/modules'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const rows = ref<any[]>([])
const page = ref(1)
const pageSize = 20
const total = ref(0)

const load = async () => {
  loading.value = true
  try {
    const res = await knowledge.myArticles({ page: page.value, size: pageSize })
    rows.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const onPage = (p: number) => {
  page.value = p
  load()
}

const handleDelete = async (id: number) => {
  await ElMessageBox.confirm('确认删除？', '删除确认', { type: 'warning' })
  await knowledge.delete(id)
  ElMessage.success('已删除')
  load()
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

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
