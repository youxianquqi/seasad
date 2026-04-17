<template>
  <div class="container page">
    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">社团排行榜</h2>
          <p class="section-subtitle">按活跃度与参与规模动态更新。</p>
        </div>
        <div class="toolbar-actions">
          <el-select v-model="selectedPeriod" placeholder="当前期次" clearable @change="load" style="width: 180px">
            <el-option label="实时排行" value="" />
            <el-option v-for="p in periods" :key="p" :label="p" :value="p" />
          </el-select>
          <el-button type="info" link @click="showRules = true">查看规则</el-button>
        </div>
      </div>

      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column type="index" label="排名" width="70" />
        <el-table-column prop="name" label="社团名称" min-width="200" />
        <el-table-column prop="school" label="学校" min-width="160" />
        <el-table-column prop="memberCount" label="成员数" width="120" />
        <el-table-column prop="activityScore" label="活跃分" width="120" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="toDetail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && !rows.length" :description="selectedPeriod ? '该期次暂无数据' : '暂无排行数据'" />
    </section>

    <el-dialog v-model="showRules" title="排行榜规则" width="600px">
      <div v-loading="rulesLoading">
        <div v-if="rules">
          <p class="muted">{{ rules.description }}</p>
          <el-table :data="rules.dimensions" stripe>
            <el-table-column prop="name" label="维度" width="120" />
            <el-table-column prop="description" label="说明" />
            <el-table-column prop="weight" label="权重" width="80">
              <template #default="{ row }">{{ row.weight }}%</template>
            </el-table-column>
            <el-table-column prop="maxScore" label="满分" width="80" />
          </el-table>
          <p class="tiny" style="margin-top: 12px">更新时间：{{ rules.updatedAt?.replace('T', ' ').slice(0, 16) }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { rankings } from '@/api/modules'

const router = useRouter()
const loading = ref(false)
const rows = ref<any[]>([])
const periods = ref<string[]>([])
const selectedPeriod = ref('')
const showRules = ref(false)
const rules = ref<any>(null)
const rulesLoading = ref(false)

const load = async () => {
  loading.value = true
  try {
    if (selectedPeriod.value) {
      rows.value = await rankings.history(selectedPeriod.value)
    } else {
      rows.value = await rankings.list()
    }
  } finally {
    loading.value = false
  }
}

const loadPeriods = async () => {
  try {
    periods.value = await rankings.periods()
  } catch (_error) {
    // ignore
  }
}

const loadRules = async () => {
  rulesLoading.value = true
  try {
    rules.value = await rankings.rules()
  } finally {
    rulesLoading.value = false
  }
}

const toDetail = (id: number) => router.push(`/clubs/${id}`)

onMounted(() => {
  load()
  loadPeriods()
  loadRules()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
