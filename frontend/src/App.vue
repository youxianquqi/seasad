<template>
  <div :class="['site-shell', sectionShellClass]">
    <header class="topbar">
      <div class="container topbar-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">
            <img :src="platformLogo" alt="MoHaiMiaoSha Logo" />
          </span>
          <span class="brand-copy">
            <span class="brand-text">漠海渺沙</span>
            <span class="brand-sub">漠海渺沙</span>
          </span>
        </router-link>

        <nav class="topnav desktop-only">
          <router-link
            v-for="item in visibleNavItems"
            :key="item.path"
            :to="item.path"
            class="topnav-link"
          >
            {{ item.label }}
            <span v-if="item.path === '/messages' && unreadCount > 0" class="unread-badge">
              {{ unreadCount > 99 ? '99+' : unreadCount }}
            </span>
          </router-link>
        </nav>

        <div class="top-actions desktop-only">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click">
              <button class="ghost-chip">
                {{ userStore.userInfo?.nickname || '用户' }}
                <span v-if="unreadCount > 0" class="header-unread-dot">
                  {{ unreadCount > 99 ? '99+' : unreadCount }}
                </span>
                <el-icon><ArrowDown /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>
                    <router-link to="/dashboard">个人中心</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item>
                    <router-link to="/messages">消息中心</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item v-if="userStore.userInfo?.role === 'admin'">
                    <router-link to="/admin">管理后台</router-link>
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link class="ghost-chip" to="/login">登录</router-link>
            <router-link class="solid-chip" to="/register">注册</router-link>
          </template>
        </div>

        <button class="mobile-menu-btn mobile-only" @click="mobileOpen = true">
          <el-icon><Menu /></el-icon>
        </button>
      </div>
    </header>

    <div class="section-bar container">
      <button
        :class="['section-tab', { active: sectionStore.section === 'student' }]"
        @click="switchSection('student')"
      >
        学生日常
      </button>
      <button
        :class="['section-tab', { active: sectionStore.section === 'recruitment' }]"
        @click="switchSection('recruitment')"
      >
        社会招募
      </button>
    </div>

    <main class="page-main">
      <router-view />
    </main>

    <el-drawer v-model="mobileOpen" :with-header="false" size="78%">
      <div class="mobile-panel">
        <div class="mobile-section-tabs">
          <button
            :class="['mobile-section-tab', { active: sectionStore.section === 'student' }]"
            @click="switchSection('student')"
          >
            学生区
          </button>
          <button
            :class="['mobile-section-tab', { active: sectionStore.section === 'recruitment' }]"
            @click="switchSection('recruitment')"
          >
            社会区
          </button>
        </div>

        <router-link
          v-for="item in visibleNavItems"
          :key="item.path"
          :to="item.path"
          class="mobile-link"
          @click="mobileOpen = false"
        >
          {{ item.label }}
        </router-link>

        <div class="mobile-auth">
          <template v-if="userStore.isLoggedIn">
            <router-link to="/dashboard" class="mobile-link" @click="mobileOpen = false">
              个人中心
            </router-link>
            <router-link to="/messages" class="mobile-link" @click="mobileOpen = false">
              消息中心
            </router-link>
            <router-link
              v-if="userStore.userInfo?.role === 'admin'"
              to="/admin"
              class="mobile-link"
              @click="mobileOpen = false"
            >
              管理后台
            </router-link>
            <button class="solid-chip full" @click="handleLogout">退出登录</button>
          </template>
          <template v-else>
            <router-link class="ghost-chip full" to="/login" @click="mobileOpen = false">登录</router-link>
            <router-link class="solid-chip full" to="/register" @click="mobileOpen = false">注册</router-link>
          </template>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useSectionStore } from '@/stores/section'
import { messages } from '@/api/modules'
import { ElMessage } from 'element-plus'
import { ArrowDown, Menu } from '@element-plus/icons-vue'
import platformLogo from '@/assets/banners/logo-mohaimiaosha.png'

type SectionType = 'student' | 'recruitment'

const userStore = useUserStore()
const sectionStore = useSectionStore()
const route = useRoute()
const router = useRouter()

const mobileOpen = ref(false)
const unreadCount = ref(0)
let unreadTimer: ReturnType<typeof setInterval> | null = null

const studentNavItems = [
  { path: '/clubs', label: '社团' },
  { path: '/activities', label: '活动' },
  { path: '/knowledge', label: '知识库' },
  { path: '/rankings', label: '排行榜' },
  { path: '/messages', label: '消息' },
]

const recruitmentNavItems = [
  { path: '/recruitments', label: '招募广场' },
  { path: '/messages', label: '消息' },
  { path: '/recruitments/publish', label: '发布招募', role: 'organization' },
  { path: '/recruitments/manage', label: '招募管理', role: 'organization' },
]

const currentSectionNavItems = computed(() => {
  return sectionStore.section === 'student' ? studentNavItems : recruitmentNavItems
})

const sectionShellClass = computed(() =>
  sectionStore.section === 'student' ? 'section-student' : 'section-social'
)

const visibleNavItems = computed(() => {
  return currentSectionNavItems.value.filter((item) => {
    if (!('role' in item)) return true
    return userStore.userInfo?.role === item.role
  })
})

const inferSectionByPath = (path: string): SectionType | null => {
  if (path.startsWith('/recruitments')) return 'recruitment'
  if (
    path.startsWith('/clubs') ||
    path.startsWith('/activities') ||
    path.startsWith('/knowledge') ||
    path.startsWith('/rankings')
  ) {
    return 'student'
  }
  return null
}

const fetchUnreadCount = async () => {
  if (!userStore.isLoggedIn) {
    unreadCount.value = 0
    return
  }
  try {
    const res = await messages.unreadCount()
    unreadCount.value = res.total || res.count || 0
  } catch (_error) {
    // Ignore unsupported unread endpoint for now.
  }
}

const startUnreadPolling = () => {
  void fetchUnreadCount()
  unreadTimer = setInterval(() => {
    void fetchUnreadCount()
  }, 30000)
}

const stopUnreadPolling = () => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
}

const switchSection = async (section: SectionType) => {
  sectionStore.setSection(section)
  mobileOpen.value = false

  const targetPrefix = section === 'student' ? '/clubs' : '/recruitments'
  const current = inferSectionByPath(route.path)
  if (current !== section) {
    await router.push(targetPrefix)
  }
}

const handleLogout = async () => {
  stopUnreadPolling()
  await userStore.logout()
  ElMessage.success('已退出登录')
  location.href = '/'
}

watch(
  () => route.path,
  (path) => {
    const inferred = inferSectionByPath(path)
    if (inferred && inferred !== sectionStore.section) {
      sectionStore.setSection(inferred)
    }
  },
  { immediate: true }
)

watch(
  () => userStore.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) {
      startUnreadPolling()
    } else {
      stopUnreadPolling()
      unreadCount.value = 0
    }
  },
  { immediate: true }
)

onMounted(() => {
  const inferred = inferSectionByPath(route.path)
  if (inferred) {
    sectionStore.setSection(inferred)
  }
})

onUnmounted(() => {
  stopUnreadPolling()
})
</script>
