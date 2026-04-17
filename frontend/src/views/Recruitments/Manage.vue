<template>
  <div class="container page">
    <section class="panel manage-shell">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">招募管理</h2>
          <p class="section-subtitle">跟踪状态、审核投递并管理招募生命周期。</p>
        </div>
        <el-button type="primary" @click="$router.push('/recruitments/publish')">新建招募</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">{{ typeText(row.type) }}</template>
        </el-table-column>
        <el-table-column label="审核" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="auditClass(row.auditStatus)">{{ auditText(row.auditStatus) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="statusClass(row.status)">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="170">
          <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="toDetail(row.id)">详情</el-button>
            <el-button v-if="row.status === 'published'" type="warning" link @click="closeRecruitment(row.id)">
              关闭
            </el-button>
            <el-button v-if="row.status === 'closed'" link @click="reopenRecruitment(row.id)">重新开启</el-button>
            <el-button type="info" link @click="viewApplications(row)">投递列表</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-if="total > 0"
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="handlePageChange"
        />
      </div>

      <el-empty v-if="!loading && !rows.length" description="暂无招募发布，请先创建一条。" />
    </section>

    <el-dialog v-model="showApps" :title="currentRecruitment?.title || '投递列表'" width="760px">
      <el-table :data="applications" v-loading="appsLoading">
        <el-table-column prop="applicantName" label="申请人" width="140" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="appStatusClass(row.status)">{{ appStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="note" label="备注" min-width="220" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button v-if="row.status === 'pending'" type="success" size="small" link @click="reviewApp(row.id, 'approved')">
              通过
            </el-button>
            <el-button v-if="row.status === 'pending'" type="danger" size="small" link @click="reviewApp(row.id, 'rejected')">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!appsLoading && !applications.length" description="暂无投递" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { recruitments } from '@/api/modules'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const rows = ref<any[]>([])
const page = ref(1)
const pageSize = 20
const total = ref(0)

const showApps = ref(false)
const appsLoading = ref(false)
const applications = ref<any[]>([])
const currentRecruitment = ref<any>(null)

const load = async () => {
  loading.value = true
  try {
    const res = await recruitments.mine({ page: page.value, size: pageSize })
    rows.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (p: number) => {
  page.value = p
  void load()
}

const toDetail = (id: number) => router.push(`/recruitments/${id}`)

const closeRecruitment = async (id: number) => {
  await ElMessageBox.confirm('确认关闭这条招募吗？', '关闭确认', { type: 'warning' })
  await recruitments.close(id)
  ElMessage.success('招募已关闭')
  await load()
}

const reopenRecruitment = async (id: number) => {
  await recruitments.reopen(id)
  ElMessage.success('招募已重新开启')
  await load()
}

const viewApplications = async (row: any) => {
  currentRecruitment.value = row
  showApps.value = true
  appsLoading.value = true
  try {
    const res = await recruitments.applications(row.id, { page: 1, size: 50 })
    applications.value = res.records || []
  } finally {
    appsLoading.value = false
  }
}

const reviewApp = async (appId: number, status: string) => {
  await recruitments.reviewApplication(appId, status)
  ElMessage.success(status === 'approved' ? '已通过投递' : '已拒绝投递')
  if (currentRecruitment.value) {
    await viewApplications(currentRecruitment.value)
  }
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

const auditClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  return 'warn'
}

const statusText = (status?: string) => {
  if (status === 'published') return '已发布'
  if (status === 'closed') return '已关闭'
  if (status === 'cancelled') return '已取消'
  return status || '草稿'
}

const statusClass = (status?: string) => {
  if (status === 'published') return 'ok'
  if (status === 'closed') return 'warn'
  return 'danger'
}

const appStatusText = (status?: string) => {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待处理'
}

const appStatusClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  return 'warn'
}

const formatDate = (value?: string) => {
  if (!value) return '未设置'
  return value.slice(0, 16).replace('T', ' ')
}

onMounted(() => {
  if (userStore.userInfo?.role !== 'organization') {
    ElMessage.error('仅社会方账号可管理招募')
    router.push('/recruitments')
    return
  }
  void load()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.manage-shell {
  background: linear-gradient(150deg, rgba(15, 139, 141, 0.06), rgba(255, 255, 255, 0.7) 38%);
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: center;
}
</style>
