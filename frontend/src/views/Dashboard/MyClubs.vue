<template>
  <div class="page">
    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">我的社团</h2>
          <p class="section-subtitle">管理你加入或创建的社团。</p>
        </div>
        <el-button type="primary" @click="openCreate = true">创建社团</el-button>
      </div>

      <el-table :data="rows" v-loading="loading" stripe>
        <el-table-column prop="name" label="社团名称" min-width="220" />
        <el-table-column prop="school" label="学校" min-width="160" />
        <el-table-column prop="memberCount" label="成员数" width="120" />
        <el-table-column label="认证" width="120">
          <template #default="{ row }">
            <span class="status-tag" :class="certClass(row.certStatus)">{{ certText(row.certStatus) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="toDetail(row.id)">详情</el-button>
            <el-button v-if="row.certStatus !== 'approved'" link @click="openCert(row)">认证</el-button>
            <el-button link @click="leave(row.id)">退出</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂未加入任何社团" />
    </section>

    <el-dialog v-model="openCreate" title="创建社团" width="560px">
      <el-form :model="form" label-position="top">
        <el-form-item label="社团名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="学校"><el-input v-model="form.school" /></el-form-item>
        <el-form-item label="社团简介"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="openCreate = false">取消</el-button>
        <el-button type="primary" @click="create">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCert" title="提交社团认证" width="560px">
      <div class="cert-info" v-if="currentClub">
        <p>社团：<strong>{{ currentClub.name }}</strong></p>
        <p>当前状态：<span class="status-tag" :class="certClass(currentClub.certStatus)">{{ certText(currentClub.certStatus) }}</span></p>
      </div>
      <el-form :model="certForm" label-position="top">
        <el-form-item label="社团章程/规章制度"><el-input v-model="certForm.charter" type="textarea" :rows="3" placeholder="简要描述社团章程或上传规章制度链接" /></el-form-item>
        <el-form-item label="负责人信息"><el-input v-model="certForm.leader" placeholder="姓名 + 学号/联系方式" /></el-form-item>
        <el-form-item label="补充材料"><el-input v-model="certForm.extra" type="textarea" :rows="4" placeholder="其他证明材料说明、照片链接等" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCert = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCert">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { clubs } from '@/api/modules'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const rows = ref<any[]>([])
const loading = ref(false)
const openCreate = ref(false)
const form = reactive({
  name: '',
  school: '',
  description: '',
  visibility: 'public',
})

const showCert = ref(false)
const currentClub = ref<any>(null)
const submitting = ref(false)
const certForm = reactive({
  charter: '',
  leader: '',
  extra: '',
})

const load = async () => {
  loading.value = true
  try {
    rows.value = await clubs.my()
  } finally {
    loading.value = false
  }
}

const create = async () => {
  if (!form.name || !form.school || !form.description) {
    ElMessage.warning('请填写完整社团信息')
    return
  }
  await clubs.create(form)
  ElMessage.success('创建成功')
  openCreate.value = false
  form.name = ''
  form.school = ''
  form.description = ''
  await load()
}

const leave = async (id: number) => {
  await clubs.leave(id)
  ElMessage.success('已退出社团')
  await load()
}

const toDetail = (id: number) => router.push(`/clubs/${id}`)

const openCert = (row: any) => {
  currentClub.value = row
  certForm.charter = ''
  certForm.leader = ''
  certForm.extra = ''
  showCert.value = true
}

const submitCert = async () => {
  if (!certForm.charter || !certForm.leader) {
    ElMessage.warning('请填写章程和负责人信息')
    return
  }
  submitting.value = true
  try {
    await clubs.submitCertification(currentClub.value.id, certForm)
    ElMessage.success('认证已提交，等待管理员审核')
    showCert.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

const certText = (status?: string) => {
  if (status === 'approved') return '已认证'
  if (status === 'rejected') return '未通过'
  if (status === 'pending') return '待审核'
  return '未提交'
}

const certClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  if (status === 'pending') return 'warn'
  return ''
}

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cert-info p {
  margin: 4px 0;
  color: var(--text-subtle);
}

.cert-info strong {
  color: var(--text-main);
}
</style>
