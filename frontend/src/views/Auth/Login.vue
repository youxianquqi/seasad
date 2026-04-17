<template>
  <div class="container">
    <section class="auth-wrap">
      <article class="auth-side panel">
        <p class="eyebrow">漠海渺沙</p>
        <h1>回到社团协作主场</h1>
        <p class="muted">
          登录后可继续管理社团、参与活动报名、处理招募投递与站内私信。
        </p>
        <div class="points">
          <span class="status-tag">社团管理</span>
          <span class="status-tag ok">活动报名</span>
          <span class="status-tag warn">招募投递</span>
        </div>
      </article>

      <article class="auth-panel panel">
        <h2>账号登录</h2>
        <p class="tiny">使用注册邮箱与密码登录</p>
        <el-form :model="form" label-position="top" @submit.prevent="handleLogin">
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="name@school.edu.cn" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button class="submit" type="primary" @click="handleLogin">登录</el-button>
        </el-form>
        <p class="switch">
          还没有账号？
          <router-link to="/register">立即注册</router-link>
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
  password: '',
})

const handleLogin = async () => {
  if (!form.email || !form.password) {
    ElMessage.warning('请先填写邮箱和密码')
    return
  }
  try {
    await userStore.login(form.email, form.password)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (_error) {
    ElMessage.error('登录失败，请检查账号信息')
  }
}
</script>

<style scoped>
.auth-wrap {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 1fr);
  gap: 16px;
}

.auth-side {
  min-height: 560px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.auth-side h1 {
  margin: 0;
  font-size: clamp(28px, 4vw, 42px);
}

.eyebrow {
  margin: 0 0 10px;
  color: var(--accent-strong);
  font-weight: 700;
}

.points {
  margin-top: 18px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.auth-panel {
  min-height: 560px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.auth-panel h2 {
  margin: 0;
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
