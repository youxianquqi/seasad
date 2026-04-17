<template>
  <div class="container home">
    <section class="brand-header panel">
      <div class="brand-bg-glow brand-bg-glow-a" aria-hidden="true"></div>
      <div class="brand-bg-glow brand-bg-glow-b" aria-hidden="true"></div>
      <div class="brand-mark-wrap">
        <div class="brand-mark">
          <img :src="platformLogo" alt="漠海渺沙 Logo" />
        </div>
      </div>
      <div class="brand-copy">
        <p class="brand-eyebrow">校园协作平台</p>
        <h1 class="brand-title">漠海渺沙</h1>
        <p class="brand-desc">连接高校社团与社会机会的一站式平台</p>
        <div class="brand-actions">
          <button class="solid-chip" @click="enterSection('student', '/clubs')">进入学生社区</button>
          <button class="ghost-chip" @click="enterSection('recruitment', '/recruitments')">进入社会招募</button>
        </div>
      </div>
    </section>

    <section class="hero-carousel panel">
      <div class="hero-meta">
        <div>
          <p class="eyebrow">热门推荐</p>
          <h2 class="hero-title">校园脉搏</h2>
        </div>
        <div class="hero-pills">
          <span class="hero-pill" v-for="item in quickStats" :key="item.label">
            <strong>{{ item.value }}</strong>{{ item.label }}
          </span>
        </div>
      </div>
      <div class="hero-orb hero-orb-a" aria-hidden="true"></div>
      <div class="hero-orb hero-orb-b" aria-hidden="true"></div>

      <el-carousel
        height="360px"
        :interval="4500"
        indicator-position="outside"
        arrow="always"
        trigger="click"
      >
        <el-carousel-item v-for="(img, idx) in heroSlides" :key="img.src">
          <div class="hero-slide">
            <img :src="img.src" :alt="img.alt || `banner-${idx + 1}`" />
            <div class="hero-slide-mask">
              <p>{{ img.title }}</p>
              <span>{{ img.desc }}</span>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <section class="split-entry panel">
      <div class="entry-head">
        <p class="eyebrow">双分区入口</p>
        <h1>一个平台，连接两类核心场景</h1>
        <p class="section-subtitle">
          学生日常分区聚焦社团协作与活动成长，社会招募分区聚焦企业、政府和社会组织机会对接。
        </p>
      </div>
      <div class="entry-grid">
        <article class="entry-card student">
          <span class="entry-kicker">日常模式</span>
          <h2>学生日常</h2>
          <p>社团交流、活动报名、知识沉淀、校园协作一体化。</p>
          <ul>
            <li>发现并加入感兴趣社团</li>
            <li>活动报名与取消报名</li>
            <li>知识发布与阅读复用</li>
          </ul>
          <button class="solid-chip" @click="enterSection('student', '/clubs')">进入学生日常</button>
        </article>
        <article class="entry-card social">
          <span class="entry-kicker">机会模式</span>
          <h2>社会招募</h2>
          <p>面向企业、政府与社会组织的岗位、项目、合作机会。</p>
          <ul>
            <li>公开招募浏览与筛选</li>
            <li>学生投递与沟通对接</li>
            <li>机构发布与管理招募</li>
          </ul>
          <button class="solid-chip" @click="enterSection('recruitment', '/recruitments')">
            进入社会招募
          </button>
        </article>
      </div>
    </section>

    <section class="page-section">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">热门社团</h2>
          <p class="section-subtitle">学生日常分区中最活跃的社团。</p>
        </div>
        <router-link class="ghost-chip" to="/clubs">查看全部</router-link>
      </div>
      <div class="nexus-grid cols-3">
        <article class="panel nexus-card card" v-for="club in clubs" :key="club.id">
          <div class="card-head">
            <h3>{{ club.name }}</h3>
            <span class="status-tag" :class="club.certStatus === 'approved' ? 'ok' : 'warn'">
              {{ certText(club.certStatus) }}
            </span>
          </div>
          <p class="muted body">{{ club.description || '暂无简介。' }}</p>
          <div class="tiny">{{ club.school || '未知学校' }} · 成员 {{ club.memberCount || 0 }}</div>
          <div class="row">
            <router-link class="ghost-chip" :to="`/clubs/${club.id}`">详情</router-link>
          </div>
        </article>
      </div>
    </section>

    <section class="page-section">
      <div class="nexus-toolbar">
        <div>
          <h2 class="section-title">精选招募</h2>
          <p class="section-subtitle">面向学生的最新社会机会。</p>
        </div>
        <router-link class="ghost-chip" to="/recruitments">查看全部</router-link>
      </div>
      <div class="nexus-grid cols-3">
        <article class="panel nexus-card card" v-for="item in recruitmentList" :key="item.id">
          <div class="card-head">
            <h3>{{ item.title }}</h3>
            <span class="status-tag ok">{{ item.type || '开放中' }}</span>
          </div>
          <p class="muted body">{{ item.description || '暂无简介。' }}</p>
          <div class="tiny">{{ item.location || '地点不限' }}</div>
          <div class="tiny">{{ formatDate(item.deadline) }}</div>
          <div class="row">
            <router-link class="solid-chip" :to="`/recruitments/${item.id}`">查看</router-link>
          </div>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSectionStore } from '@/stores/section'
import { clubs as clubApi, recruitments } from '@/api/modules'
import bannerAnime from '@/assets/banners/banner-anime.png'
import bannerTrophy from '@/assets/banners/banner-trophy.png'
import bannerSolo from '@/assets/banners/banner-solo.png'
import platformLogo from '@/assets/banners/logo-mohaimiaosha.png'

type SectionType = 'student' | 'recruitment'

const router = useRouter()
const sectionStore = useSectionStore()

const clubs = ref<any[]>([])
const recruitmentList = ref<any[]>([])
const heroImages = [
  { src: bannerAnime, alt: '社团招新' },
  { src: bannerTrophy, alt: '竞赛舞台' },
  { src: bannerSolo, alt: '平台动能' },
]

const heroTitles = [
  { title: '社团招新', desc: '找到同频伙伴，快速加入团队' },
  { title: '赛事舞台', desc: '从校园挑战走向真实项目' },
  { title: '平台动能', desc: '连接团队、导师与社会资源' },
]

const heroSlides = computed(() =>
  heroImages.map((item, idx) => ({
    ...item,
    title: heroTitles[idx]?.title || '校园枢纽',
    desc: heroTitles[idx]?.desc || '连接、协作、共创。',
  }))
)

const quickStats = computed(() => [
  { label: ' 个在线社团', value: String(clubs.value.length || 0) },
  { label: ' 条进行中招募', value: String(recruitmentList.value.length || 0) },
])

const load = async () => {
  const [clubList, recruitmentRows] = await Promise.all([
    clubApi.list(),
    recruitments.list(),
  ])
  clubs.value = (clubList || []).slice(0, 6)
  recruitmentList.value = (recruitmentRows || []).slice(0, 6)
}

const certText = (status?: string) => {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

const formatDate = (value?: string) => {
  if (!value) return '截止时间待定'
  return value.slice(0, 16).replace('T', ' ')
}

const enterSection = async (section: SectionType, path: string) => {
  sectionStore.setSection(section)
  await router.push(path)
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.brand-header {
  position: relative;
  overflow: hidden;
  padding: 18px 22px;
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 18px;
  align-items: center;
  background:
    radial-gradient(circle at 8% 16%, rgba(243, 199, 107, 0.2), transparent 40%),
    radial-gradient(circle at 90% 88%, rgba(25, 64, 136, 0.18), transparent 36%),
    linear-gradient(135deg, #fbfdff 0%, #f4f8ff 52%, #f9f6ef 100%);
  border: 1px solid rgba(13, 41, 88, 0.12);
}

.brand-bg-glow {
  position: absolute;
  border-radius: 999px;
  pointer-events: none;
  filter: blur(18px);
  z-index: 0;
}

.brand-bg-glow-a {
  width: 220px;
  height: 220px;
  background: rgba(40, 86, 196, 0.16);
  top: -80px;
  right: -46px;
}

.brand-bg-glow-b {
  width: 170px;
  height: 170px;
  background: rgba(237, 186, 82, 0.2);
  bottom: -60px;
  left: 120px;
}

.brand-mark-wrap,
.brand-copy {
  position: relative;
  z-index: 1;
}

.brand-mark {
  border-radius: 14px;
  background: linear-gradient(135deg, #fff6de 0%, #f2f8ff 100%);
  border: 1px solid rgba(15, 45, 94, 0.12);
  padding: 14px;
  box-shadow: 0 10px 28px rgba(16, 40, 86, 0.12);
}

.brand-mark img {
  display: block;
  width: 100%;
  height: auto;
  object-fit: contain;
}

.brand-eyebrow {
  margin: 0;
  color: var(--text-subtle);
  letter-spacing: 0.03em;
}

.brand-title {
  margin: 6px 0 8px;
  font-size: clamp(30px, 4.5vw, 44px);
  line-height: 1.1;
  letter-spacing: 0.04em;
}

.brand-desc {
  margin: 0;
  color: var(--text-subtle);
  font-size: 16px;
}

.brand-actions {
  margin-top: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.hero-carousel {
  position: relative;
  padding: 12px;
  overflow: hidden;
}

.hero-meta {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.hero-title {
  margin: 4px 0 0;
  font-size: clamp(20px, 2.2vw, 28px);
}

.hero-pills {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.hero-pill {
  display: inline-flex;
  align-items: baseline;
  gap: 4px;
  padding: 6px 10px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.65);
  background: rgba(255, 255, 255, 0.75);
  font-size: 12px;
  color: var(--text-subtle);
}

.hero-pill strong {
  font-size: 14px;
  color: var(--accent-strong);
}

.hero-orb {
  position: absolute;
  border-radius: 999px;
  pointer-events: none;
  filter: blur(10px);
}

.hero-orb-a {
  width: 180px;
  height: 180px;
  right: -50px;
  top: 10px;
  background: rgba(20, 82, 191, 0.2);
}

.hero-orb-b {
  width: 150px;
  height: 150px;
  left: -55px;
  bottom: 40px;
  background: rgba(237, 191, 88, 0.18);
}

.hero-slide {
  width: 100%;
  height: 100%;
  border-radius: 14px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.42);
  position: relative;
}

.hero-slide img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-slide-mask {
  position: absolute;
  left: 16px;
  bottom: 14px;
  padding: 10px 12px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(11, 27, 54, 0.74), rgba(20, 67, 133, 0.52));
  color: #fff;
  backdrop-filter: blur(4px);
}

.hero-slide-mask p {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
}

.hero-slide-mask span {
  font-size: 12px;
  opacity: 0.92;
}

.split-entry {
  padding: 24px;
}

.entry-head h1 {
  margin: 4px 0 10px;
  font-size: clamp(28px, 4vw, 40px);
}

.eyebrow {
  margin: 0;
  color: var(--accent-strong);
  font-weight: 700;
}

.entry-grid {
  margin-top: 16px;
  display: grid;
  gap: 14px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.entry-card {
  border: 1px solid var(--line-soft);
  border-radius: var(--radius-md);
  background: #fff;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.entry-card.student {
  background: linear-gradient(180deg, #f7faff 0%, #fff 45%);
}

.entry-card.social {
  background: linear-gradient(180deg, #eef8f7 0%, #fff 45%);
}

.entry-kicker {
  width: fit-content;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(31, 111, 235, 0.12);
  color: var(--accent-strong);
  font-size: 12px;
  font-weight: 700;
}

.entry-card h2 {
  margin: 0;
}

.entry-card p {
  margin: 0;
  color: var(--text-subtle);
}

.entry-card ul {
  margin: 4px 0 10px;
  padding-left: 18px;
  color: var(--text-subtle);
  line-height: 1.7;
}

.entry-card button {
  width: fit-content;
}

.card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 220px;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}

.card h3 {
  margin: 0;
  font-size: 18px;
}

.body {
  margin: 0;
  flex: 1;
}

.row {
  display: flex;
  gap: 8px;
  margin-top: auto;
}

@media (max-width: 900px) {
  .brand-header {
    grid-template-columns: 1fr;
    padding: 14px;
  }

  .brand-mark {
    max-width: 240px;
  }

  .brand-actions {
    flex-wrap: wrap;
  }

  .hero-meta {
    align-items: flex-start;
    flex-direction: column;
  }

  .hero-carousel :deep(.el-carousel__container) {
    height: 220px !important;
  }

  .entry-grid {
    grid-template-columns: 1fr;
  }
}
</style>
