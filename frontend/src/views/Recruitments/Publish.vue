<template>
  <div class="container page">
    <section class="panel publish-shell">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">发布招募</h2>
          <p class="section-subtitle">完善招募信息并提交平台审核。</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-form">
        <div class="nexus-grid cols-2">
          <el-form-item label="机会类型" prop="type">
            <el-select v-model="form.type" placeholder="请选择类型">
              <el-option label="实习" value="internship" />
              <el-option label="全职" value="recruitment" />
              <el-option label="任务" value="task" />
              <el-option label="合作" value="cooperation" />
            </el-select>
          </el-form-item>
          <el-form-item label="地点">
            <el-input v-model="form.location" placeholder="例如：上海 / 远程 / 线上线下结合" />
          </el-form-item>
        </div>

        <div class="nexus-grid cols-2">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入招募标题" />
          </el-form-item>
          <el-form-item label="待遇">
            <el-input v-model="form.salary" placeholder="例如：180-250/天 或 面议" />
          </el-form-item>
        </div>

        <el-form-item label="截止时间">
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            placeholder="请选择截止时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="7"
            placeholder="请描述岗位/项目要求、技能期待与协作方式"
          />
        </el-form-item>

        <div class="actions">
          <el-button type="primary" :loading="submitting" @click="submit">提交审核</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { recruitments } from '@/api/modules'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = ref({
  type: '',
  title: '',
  location: '',
  salary: '',
  deadline: '',
  description: '',
})

const rules: FormRules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请填写描述', trigger: 'blur' }],
}

const submit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    await recruitments.create(form.value)
    ElMessage.success('招募已提交，等待管理员审核')
    await router.push('/recruitments/manage')
  } catch (_error) {
    ElMessage.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const reset = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  if (userStore.userInfo?.role !== 'organization') {
    ElMessage.error('仅社会方账号可发布招募')
    router.push('/recruitments')
  }
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.publish-shell {
  background: linear-gradient(150deg, rgba(15, 139, 141, 0.06), rgba(255, 255, 255, 0.7) 38%);
}

.publish-form {
  max-width: 760px;
}

.actions {
  display: flex;
  gap: 8px;
}
</style>
