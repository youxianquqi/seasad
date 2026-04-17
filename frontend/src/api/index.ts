import axios, { type AxiosInstance } from 'axios'

declare module 'axios' {
  interface AxiosInstance {
    request<T = any, D = any>(config: import('axios').AxiosRequestConfig<D>): Promise<T>
    get<T = any, D = any>(url: string, config?: import('axios').AxiosRequestConfig<D>): Promise<T>
    delete<T = any, D = any>(url: string, config?: import('axios').AxiosRequestConfig<D>): Promise<T>
    head<T = any, D = any>(url: string, config?: import('axios').AxiosRequestConfig<D>): Promise<T>
    options<T = any, D = any>(url: string, config?: import('axios').AxiosRequestConfig<D>): Promise<T>
    post<T = any, D = any>(
      url: string,
      data?: D,
      config?: import('axios').AxiosRequestConfig<D>
    ): Promise<T>
    put<T = any, D = any>(
      url: string,
      data?: D,
      config?: import('axios').AxiosRequestConfig<D>
    ): Promise<T>
    patch<T = any, D = any>(
      url: string,
      data?: D,
      config?: import('axios').AxiosRequestConfig<D>
    ): Promise<T>
  }
}

const instance: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 5000,
})

// 请求拦截器：添加 JWT token
instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：处理错误和刷新 token
instance.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload === 'object' && 'code' in payload) {
      if (payload.code !== 200) {
        const error = new Error(payload.message || 'Request failed')
        ;(error as any).code = payload.code
        throw error
      }
      return payload.data
    }
    return payload
  },
  (error) => {
    if (error.response?.status === 401) {
      // Token 过期，清空并跳转登录
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default instance
