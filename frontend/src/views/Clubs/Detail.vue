<template>
  <div class="container page">
    <section class="panel detail-shell" v-loading="loading">
      <div class="head">
        <div>
          <p class="kicker">社团详情</p>
          <h1>{{ club?.name || '社团详情' }}</h1>
          <p class="muted">{{ club?.school || '未知学校' }}</p>
          <span class="cert-badge" :class="certClass(club?.certStatus)">{{ certText(club?.certStatus) }}</span>
        </div>
        <div class="head-actions" v-if="loggedIn">
          <el-button type="primary" @click="join">加入社团</el-button>
          <el-button @click="leave">退出社团</el-button>
          <el-button v-if="isOwner" type="warning" @click="openCertDialog">提交认证</el-button>
        </div>
      </div>

      <div v-if="club?.certStatus === 'approved'" class="cert-banner ok">
        该社团已通过平台认证。
      </div>
      <div v-if="club?.certStatus === 'pending'" class="cert-banner warn">
        社团认证正在审核中。
      </div>

      <div class="nexus-grid cols-2 body-grid">
        <article class="info-card">
          <h3>社团档案</h3>
          <p class="muted">{{ club?.description || '暂无介绍。' }}</p>
          <div class="meta-list">
            <div><span>成员数</span><strong>{{ club?.memberCount || 0 }}</strong></div>
            <div><span>认证状态</span><strong>{{ certText(club?.certStatus) }}</strong></div>
            <div><span>创建时间</span><strong>{{ formatDate(club?.createdAt) }}</strong></div>
          </div>
        </article>

        <article class="info-card">
          <h3>加入须知</h3>
          <ul class="tips">
            <li>加入前建议先查看社团简介与近期活动。</li>
            <li>加入后可在个人中心管理参与记录。</li>
            <li>部分功能会随认证状态变化。</li>
          </ul>
        </article>
      </div>
    </section>

    <el-dialog v-model="showCert" title="提交社团认证" width="580px">
      <el-form :model="certForm" label-position="top">
        <el-form-item label="章程 / 规则">
          <el-input
            v-model="certForm.charter"
            type="textarea"
            :rows="3"
            placeholder="请填写章程说明或材料链接"
          />
        </el-form-item>
        <el-form-item label="负责人信息">
          <el-input v-model="certForm.leader" placeholder="姓名 + 联系方式" />
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input v-model="certForm.extra" type="textarea" :rows="4" placeholder="补充材料或说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCert = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCert">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { clubs as clubApi } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()

const loggedIn = computed(() => userStore.isLoggedIn)
const isOwner = computed(() => club.value && userStore.userInfo?.id === club.value.ownerId)

const club = ref<any>(null)
const loading = ref(false)
const id = Number(route.params.id)

const showCert = ref(false)
const submitting = ref(false)
const certForm = reactive({
  charter: '',
  leader: '',
  extra: '',
})

const load = async () => {
  loading.value = true
  try {
    club.value = await clubApi.detail(id)
  } finally {
    loading.value = false
  }
}

const join = async () => {
  await clubApi.join(id)
  ElMessage.success('加入成功')
  await load()
}

const leave = async () => {
  await clubApi.leave(id)
  ElMessage.success('已退出社团')
  await load()
}

const certText = (status?: string) => {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

const certClass = (status?: string) => {
  if (status === 'approved') return 'ok'
  if (status === 'rejected') return 'danger'
  if (status === 'pending') return 'warn'
  return 'info'
}

const formatDate = (value?: string) => {
  if (!value) return '暂无'
  return value.replace('T', ' ').slice(0, 16)
}

const openCertDialog = () => {
  certForm.charter = ''
  certForm.leader = ''
  certForm.extra = ''
  showCert.value = true
}

const submitCert = async () => {
  if (!certForm.charter || !certForm.leader) {
    ElMessage.warning('请填写章程与负责人信息')
    return
  }
  submitting.value = true
  try {
    await clubApi.submitCertification(id, certForm)
    ElMessage.success('认证已提交')
    showCert.value = false
    await load()
  } finally {
    submitting.value = false
  }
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

.detail-shell {
  background: linear-gradient(140deg, rgba(31, 111, 235, 0.08), rgba(255, 255, 255, 0.72) 36%);
}

.head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 16px;
}

.kicker {
  margin: 0;
  font-size: 12px;
  color: var(--accent-strong);
  font-weight: 700;
  text-transform: uppercase;
}

.head h1 {
  margin: 4px 0 6px;
}

.cert-badge {
  display: inline-block;
  padding: 3px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  margin-top: 8px;
}

.cert-badge.ok {
  background: #e6f7ed;
  color: #1a7f37;
}

.cert-badge.warn {
  background: #fff3e0;
  color: #e65100;
}

.cert-badge.danger {
  background: #fde8e8;
  color: #d32f2f;
}

.cert-badge.info {
  background: #f0f4ff;
  color: #5b6abf;
}

.cert-banner {
  border-radius: 12px;
  padding: 10px 14px;
  margin-bottom: 12px;
  font-weight: 600;
}

.cert-banner.ok {
  background: #e6f7ed;
  color: #1a7f37;
}

.cert-banner.warn {
  background: #fff3e0;
  color: #e65100;
}

.head-actions {
  display: flex;
  gap: 8px;
}

.info-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  background: #fff;
  padding: 16px;
}

.info-card h3 {
  margin: 0 0 10px;
}

.meta-list {
  display: grid;
  gap: 8px;
  margin-top: 14px;
}

.meta-list div {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 10px;
  background: #f3f6fb;
}

.meta-list span {
  color: var(--text-subtle);
}

.tips {
  margin: 0;
  padding-left: 18px;
  color: var(--text-subtle);
  line-height: 1.7;
}

@media (max-width: 768px) {
  .head {
    flex-direction: column;
  }
}
</style>
