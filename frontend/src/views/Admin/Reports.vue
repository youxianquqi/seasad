<template>
  <div class="page">
    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">用户治理</h2>
          <p class="section-subtitle">管理用户状态，执行封禁与解封。</p>
        </div>
      </div>
      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="email" label="邮箱" min-width="220" />
        <el-table-column prop="nickname" label="昵称" min-width="160" />
        <el-table-column prop="role" label="角色" width="120" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="row.status === 'active' ? 'ok' : 'danger'">
              {{ row.status === 'active' ? '正常' : '已封禁' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'active'"
              type="danger"
              link
              @click="ban(row.id)"
            >
              封禁
            </el-button>
            <el-button
              v-else
              type="success"
              link
              @click="unban(row.id)"
            >
              解封
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂无用户数据" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { admin } from '@/api/modules'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const rows = ref<any[]>([])

const load = async () => {
  loading.value = true
  try {
    rows.value = await admin.users()
  } finally {
    loading.value = false
  }
}

const ban = async (id: number) => {
  await admin.banUser(id)
  ElMessage.success('用户已封禁')
  await load()
}

const unban = async (id: number) => {
  await admin.unbanUser(id)
  ElMessage.success('用户已解封')
  await load()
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
