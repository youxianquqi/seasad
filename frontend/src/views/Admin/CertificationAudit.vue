<template>
  <div class="page">
    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">审核中心</h2>
          <p class="section-subtitle">处理社团认证与招募内容审核。</p>
        </div>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="社团认证" name="clubs">
          <el-table :data="clubRows" v-loading="loading" stripe>
            <el-table-column prop="name" label="社团名称" min-width="200" />
            <el-table-column prop="school" label="学校" min-width="160" />
            <el-table-column prop="certStatus" label="状态" width="120" />
            <el-table-column label="创建时间" min-width="160">
              <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link @click="auditClub(row.id, 'approved')">通过</el-button>
                <el-button type="danger" link @click="auditClub(row.id, 'rejected')">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && !clubRows.length" description="暂无待审社团" />
        </el-tab-pane>

        <el-tab-pane label="招募审核" name="recruitments">
          <el-table :data="recruitmentRows" v-loading="loading" stripe>
            <el-table-column prop="title" label="标题" min-width="220" />
            <el-table-column prop="type" label="类型" width="120" />
            <el-table-column prop="publisherType" label="发布方" width="120" />
            <el-table-column label="创建时间" min-width="160">
              <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link @click="auditRecruitment(row.id, 'approved')">通过</el-button>
                <el-button type="danger" link @click="auditRecruitment(row.id, 'rejected')">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && !recruitmentRows.length" description="暂无待审招募" />
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { admin } from '@/api/modules'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const activeTab = ref<'clubs' | 'recruitments'>('clubs')
const clubRows = ref<any[]>([])
const recruitmentRows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    const [clubs, recruitments] = await Promise.all([
      admin.pendingClubs(),
      admin.pendingRecruitments(),
    ])
    clubRows.value = clubs
    recruitmentRows.value = recruitments
  } finally {
    loading.value = false
  }
}

const auditClub = async (id: number, status: 'approved' | 'rejected') => {
  await admin.auditClubCertification(id, status)
  ElMessage.success(status === 'approved' ? '已通过社团认证' : '已拒绝社团认证')
  await load()
}

const auditRecruitment = async (id: number, status: 'approved' | 'rejected') => {
  await admin.auditRecruitment(id, status)
  ElMessage.success(status === 'approved' ? '已通过招募审核' : '已拒绝招募审核')
  await load()
}

const formatDate = (value?: string) => {
  if (!value) return '未知'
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
</style>
