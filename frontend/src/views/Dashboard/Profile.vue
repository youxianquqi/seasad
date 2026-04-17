<template>
  <div class="page">
    <section class="panel" v-loading="loading">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">个人资料</h2>
          <p class="section-subtitle">维护个人信息，保持身份资料完整。</p>
        </div>
      </div>
      <el-form :model="form" label-position="top" class="profile-form">
        <el-form-item label="邮箱">
          <el-input :model-value="userStore.userInfo?.email" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="学校">
          <el-input v-model="form.school" :disabled="userStore.userInfo?.role !== 'student'" />
        </el-form-item>
        <el-form-item label="机构类型">
          <el-input v-model="form.orgType" :disabled="userStore.userInfo?.role !== 'organization'" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存修改</el-button>
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { user } from '@/api/modules'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const form = reactive({
  nickname: '',
  school: '',
  orgType: '',
})

const load = async () => {
  loading.value = true
  try {
    const profile = await user.profile()
    userStore.setUserInfo(profile)
    form.nickname = profile.nickname || ''
    form.school = profile.school || ''
    form.orgType = profile.orgType || ''
  } finally {
    loading.value = false
  }
}

const save = async () => {
  const updated = await user.updateProfile(form)
  userStore.setUserInfo(updated)
  ElMessage.success('资料已更新')
}

onMounted(load)
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.profile-form {
  max-width: 620px;
}
</style>
