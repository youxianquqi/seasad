<template>
  <div class="container">
    <section class="auth-wrap">
      <article class="auth-side panel">
        <p class="eyebrow">社会方入驻</p>
        <h1>创建社会方账号</h1>
        <p class="muted">用于发布招募合作、对接社团项目、建立长期协作关系。</p>
      </article>
      <article class="auth-panel panel">
        <h2>社会方注册</h2>
        <el-form :model="form" label-position="top" @submit.prevent="handleRegister">
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="contact@org.com" />
          </el-form-item>
          <el-form-item label="机构名称">
            <el-input v-model="form.nickname" placeholder="请输入机构名" />
          </el-form-item>
          <el-form-item label="机构类型">
            <el-select v-model="form.orgType" placeholder="请选择机构类型">
              <el-option label="企业" value="enterprise" />
              <el-option label="政府机构" value="government" />
              <el-option label="公益组织" value="ngo" />
              <el-option label="知名人士" value="celebrity" />
            </el-select>
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button type="primary" class="submit" @click="handleRegister">注册社会方账号</el-button>
        </el-form>
        <p class="switch">
          已有账号？
          <router-link to="/login">去登录</router-link>
        </p>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  email: '',
  nickname: '',
  password: '',
  role: 'organization',
  orgType: '',
})

const handleRegister = async () => {
  if (!form.email || !form.nickname || !form.password || !form.orgType) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  try {
    await userStore.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (_error) {
    ElMessage.error('注册失败，请稍后重试')
  }
}
</script>

<style scoped>
.auth-wrap {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 16px;
}

.auth-side,
.auth-panel {
  min-height: 560px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.auth-side h1,
.auth-panel h2 {
  margin: 0 0 10px;
}

.eyebrow {
  margin: 0 0 10px;
  color: var(--accent-strong);
  font-weight: 700;
}

.submit {
  width: 100%;
}

.switch {
  margin: 14px 0 0;
  text-align: center;
}

.switch a {
  color: var(--accent-strong);
  font-weight: 600;
}

@media (max-width: 900px) {
  .auth-wrap {
    grid-template-columns: 1fr;
  }

  .auth-side,
  .auth-panel {
    min-height: auto;
  }
}
</style>
