<template>
  <div class="container page">
    <section class="panel social-hero">
      <div>
        <p class="hero-kicker">社会招募分区</p>
        <h1>连接校园人才与真实机会</h1>
        <p class="muted">
          所有用户均可浏览，社会方账号可发布和管理招募机会。
        </p>
      </div>
      <div class="hero-actions">
        <router-link v-if="isOrg" class="solid-chip" to="/recruitments/publish">发布招募</router-link>
        <router-link v-if="isOrg" class="ghost-chip" to="/recruitments/manage">管理招募</router-link>
      </div>
    </section>

    <section class="panel">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">机会广场</h2>
          <p class="section-subtitle">实习、全职、任务、合作等多类型机会。</p>
        </div>
        <div class="toolbar-actions">
          <el-select v-model="typeFilter" clearable placeholder="按类型筛选" @change="load">
            <el-option label="实习" value="internship" />
            <el-option label="全职" value="recruitment" />
            <el-option label="任务" value="task" />
            <el-option label="合作" value="cooperation" />
          </el-select>
        </div>
      </div>

      <div class="tag-filter" v-if="allTags.length">
        <span class="tag-filter-label">标签筛选</span>
        <button
          v-for="t in allTags"
          :key="t.name"
          :class="['tag-chip', { active: selectedTags.includes(t.name) }]"
          @click="toggleTag(t.name)"
        >
          {{ t.name }}
          <span class="tag-count">({{ t.usageCount }})</span>
        </button>
      </div>

      <div v-loading="loading" class="card-grid">
        <article
          v-for="item in filteredRows"
          :key="item.id"
          class="recruit-card"
          @click="$router.push(`/recruitments/${item.id}`)"
        >
          <div class="card-header">
            <h3 class="card-title">{{ item.title }}</h3>
            <span class="type-tag">{{ typeText(item.type) }}</span>
          </div>
          <p class="card-preview">{{ truncate(item.description, 140) }}</p>
          <div class="card-meta">
            <span class="muted">{{ item.location || '地点不限' }}</span>
            <span class="salary">{{ item.salary || '面议' }}</span>
          </div>
          <div class="card-tags" v-if="itemTags[item.id]?.length">
            <span v-for="tag in itemTags[item.id]" :key="tag" class="mini-tag">{{ tag }}</span>
          </div>
        </article>
      </div>

      <el-empty v-if="!loading && !filteredRows.length" description="暂无招募数据" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { recruitments, tags } from '@/api/modules'

const userStore = useUserStore()
const isOrg = computed(() => userStore.userInfo?.role === 'organization')

const loading = ref(false)
const rows = ref<any[]>([])
const typeFilter = ref('')

const allTags = ref<any[]>([])
const selectedTags = ref<string[]>([])
const itemTags = ref<Record<number, string[]>>({})
const tagsLoaded = ref(false)

const loadTags = async () => {
  try {
    allTags.value = await tags.list('recruitment')
    tagsLoaded.value = true
    for (const row of rows.value) {
      try {
        const res = await tags.getTargetTags('recruitment', row.id)
        itemTags.value[row.id] = res.map((t: any) => t.name)
      } catch (_error) {
        itemTags.value[row.id] = []
      }
    }
  } catch (_error) {
    allTags.value = []
  }
}

const filteredRows = computed(() => {
  if (selectedTags.value.length === 0) return rows.value
  return rows.value.filter((r) => {
    const current = itemTags.value[r.id] || []
    return selectedTags.value.some((s) => current.includes(s))
  })
})

const load = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (typeFilter.value) params.type = typeFilter.value
    rows.value = await recruitments.list(params)
    itemTags.value = {}
    if (tagsLoaded.value) {
      void loadTags()
    }
  } finally {
    loading.value = false
  }
}

const toggleTag = (name: string) => {
  const idx = selectedTags.value.indexOf(name)
  if (idx >= 0) selectedTags.value.splice(idx, 1)
  else selectedTags.value.push(name)
}

const truncate = (text: string, len: number) => {
  if (!text) return ''
  return text.length > len ? `${text.slice(0, len)}...` : text
}

const typeText = (type?: string) => {
  const map: Record<string, string> = {
    internship: '实习',
    recruitment: '全职',
    task: '任务',
    cooperation: '合作',
  }
  return map[type || ''] || type || '未分类'
}

onMounted(() => {
  void load()
  void loadTags()
})
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.social-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 14px;
  background: linear-gradient(120deg, rgba(15, 139, 141, 0.08), rgba(10, 95, 111, 0.02));
}

.social-hero h1 {
  margin: 4px 0 8px;
}

.hero-kicker {
  margin: 0;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--accent-strong);
}

.hero-actions {
  display: flex;
  gap: 8px;
}

.toolbar-actions {
  width: min(240px, 100%);
}

.tag-filter {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.tag-filter-label {
  font-size: 13px;
  color: var(--text-subtle);
  font-weight: 600;
}

.tag-chip {
  padding: 5px 14px;
  border-radius: 999px;
  border: 1px solid var(--line-soft);
  background: #fff;
  color: var(--text-subtle);
  font-size: 13px;
  cursor: pointer;
  transition: all .15s ease;
}

.tag-chip:hover {
  border-color: var(--accent);
  color: var(--accent);
}

.tag-chip.active {
  background: var(--accent);
  color: #fff;
  border-color: transparent;
}

.tag-count {
  font-size: 11px;
  opacity: .72;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.recruit-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  padding: 16px;
  background: #fff;
  cursor: pointer;
  transition: box-shadow .2s ease, transform .15s ease;
}

.recruit-card:hover {
  box-shadow: 0 10px 28px rgba(10, 95, 111, 0.16);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.card-title {
  margin: 0;
  font-size: 16px;
  color: var(--text-main);
  flex: 1;
}

.type-tag {
  padding: 3px 10px;
  border-radius: 999px;
  background: #ddf4f3;
  color: #0a5f6f;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.card-preview {
  margin: 10px 0;
  color: var(--text-subtle);
  line-height: 1.6;
  font-size: 14px;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.salary {
  font-weight: 700;
  color: var(--accent-strong);
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.mini-tag {
  padding: 2px 8px;
  border-radius: 999px;
  background: #edf9f8;
  color: #0f6d72;
  font-size: 11px;
}

@media (max-width: 860px) {
  .social-hero {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
