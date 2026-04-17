<template>
  <div class="container">
    <section class="choice-wrap panel">
      <header class="choice-head">
        <p class="eyebrow">创建账号</p>
        <h1>选择你的身份角色</h1>
        <p class="muted">不同角色拥有不同入口与权限，但都基于同一套协作网络。</p>
      </header>

      <div class="nexus-grid cols-2">
        <article class="choice-card" @click="goRegister('student')">
          <div class="badge">学生</div>
          <h3>学生参与者</h3>
          <p class="muted">加入社团、活动报名、投递招募、沉淀知识。</p>
          <span class="tiny">适用于在校学生</span>
        </article>
        <article class="choice-card" @click="goRegister('enterprise')">
          <div class="badge alt">社会方</div>
          <h3>企业 / 机构 / 组织</h3>
          <p class="muted">发布合作招募、筛选投递、与社团建立长期联动。</p>
          <span class="tiny">适用于校外组织</span>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goRegister = (type: string) => {
  router.push(`/register/${type}`)
}
</script>

<style scoped>
.choice-wrap {
  padding: 24px;
}

.choice-head {
  margin-bottom: 16px;
}

.choice-head h1 {
  margin: 4px 0 10px;
}

.eyebrow {
  margin: 0;
  color: var(--accent-strong);
  font-weight: 700;
}

.choice-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  background: #fff;
  padding: 20px;
  cursor: pointer;
  transition: transform .2s ease, box-shadow .2s ease;
}

.choice-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-pop);
}

.choice-card h3 {
  margin: 12px 0 8px;
}

.badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: #325a9f;
  background: #eaf2ff;
  border-radius: 999px;
  padding: 4px 10px;
}

.badge.alt {
  color: #7f5511;
  background: #fff1d8;
}
</style>
