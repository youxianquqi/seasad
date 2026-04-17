import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { auth, user } from '@/api/modules'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<any>(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: any) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const login = async (email: string, password: string) => {
    const response = await auth.login({ email, password })
    setToken(response.token)
    setUserInfo(response.user)
  }

  const logout = async () => {
    try {
      await auth.logout()
    } catch (_error) {
      // ignore logout API failures and clean local state anyway
    }
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const register = async (data: any) => {
    return auth.register(data)
  }

  const fetchProfile = async () => {
    if (!token.value) {
      return
    }
    const profile = await user.profile()
    setUserInfo(profile)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setToken,
    setUserInfo,
    login,
    logout,
    register,
    fetchProfile,
  }
})
