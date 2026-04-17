import request from './index'

// 认证相关
export const auth = {
  register: (data: any) => request.post('/auth/register', data),
  login: (data: any) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  refreshToken: () => request.post('/auth/refresh'),
}

// 用户相关
export const user = {
  profile: () => request.get('/user/profile'),
  updateProfile: (data: any) => request.put('/user/profile', data),
  notifications: () => request.get('/user/notifications'),
}

// 社团相关
export const clubs = {
  list: (params?: any) => request.get('/clubs', { params }),
  detail: (id: number) => request.get(`/clubs/${id}`),
  create: (data: any) => request.post('/clubs', data),
  update: (id: number, data: any) => request.put(`/clubs/${id}`, data),
  join: (id: number) => request.post(`/clubs/${id}/join`),
  leave: (id: number) => request.post(`/clubs/${id}/leave`),
  my: () => request.get('/clubs/my'),
  search: (keyword: string) => request.get('/clubs/search', { params: { keyword } }),
  submitCertification: (id: number, materials: any) => request.post(`/clubs/${id}/certifications`, materials),
  getCertification: (id: number) => request.get(`/clubs/${id}/certifications`),
}

// 活动相关
export const activities = {
  list: (params?: any) => request.get('/activities', { params }),
  detail: (id: number) => request.get(`/activities/${id}`),
  create: (data: any) => request.post('/activities', data),
  register: (id: number) => request.post(`/activities/${id}/register`),
  cancel: (id: number) => request.post(`/activities/${id}/cancel`),
}

// 知识库相关
export const knowledge = {
  list: (params?: any) => request.get('/knowledge', { params }),
  create: (data: any) => request.post('/knowledge', data),
  update: (id: number, data: any) => request.put(`/knowledge/${id}`, data),
  delete: (id: number) => request.delete(`/knowledge/${id}`),
  detail: (id: number) => request.get(`/knowledge/${id}/detail`),
  myArticles: (params?: any) => request.get('/knowledge/user/articles', { params }),
}

// 标签相关
export const tags = {
  list: (category?: string) => request.get('/tags', { params: category ? { category } : {} }),
  getTargetTags: (targetType: string, targetId: number) => request.get(`/tags/target/${targetType}/${targetId}`),
  addTags: (targetType: string, targetId: number, tags: string[]) => request.post(`/tags/target/${targetType}/${targetId}`, { tags }),
  removeTags: (targetType: string, targetId: number, tags: string[]) => request.delete(`/tags/target/${targetType}/${targetId}`, { data: { tags } }),
  searchByTags: (targetType: string, tags: string[]) => request.get('/tags/search', { params: { targetType, tags } }),
}
export const recruitments = {
  list: (params?: any) => request.get('/recruitments', { params }),
  detail: (id: number) => request.get(`/recruitments/${id}`),
  create: (data: any) => request.post('/recruitments', data),
  update: (id: number, data: any) => request.put(`/recruitments/${id}`, data),
  apply: (id: number, data: any) => request.post(`/recruitments/${id}/apply`, data),
  close: (id: number) => request.post(`/recruitments/${id}/close`),
  reopen: (id: number) => request.post(`/recruitments/${id}/reopen`),
  mine: (params?: any) => request.get('/recruitments/mine', { params }),
  applications: (id: number, params?: any) => request.get(`/recruitments/${id}/applications`, { params }),
  reviewApplication: (appId: number, status: string) => request.post(`/recruitments/applications/${appId}/review`, null, { params: { status } }),
  stats: (id: number) => request.get(`/recruitments/${id}/stats`),
}

// 消息相关
export const messages = {
  conversations: () => request.get('/messages/conversations'),
  start: (data: any) => request.post('/messages/conversations/start', data),
  history: (conversationId: number) => request.get(`/messages/${conversationId}`),
  send: (conversationId: number, data: any) => request.post(`/messages/${conversationId}/send`, data),
  unreadCount: () => request.get('/messages/unread/count'),
  markRead: (conversationId: number) => request.post(`/messages/${conversationId}/read`),
  markAllRead: () => request.post('/messages/read/all'),
}

// 排名相关
export const rankings = {
  list: (params?: any) => request.get('/rankings', { params }),
  detail: (id: number) => request.get(`/rankings/${id}`),
  rules: () => request.get('/rankings/rules'),
  history: (period: string) => request.get('/rankings/history', { params: { period } }),
  periods: () => request.get('/rankings/history/periods'),
}

export const admin = {
  pendingClubs: () => request.get('/admin/clubs/pending'),
  auditClubCertification: (id: number, status: 'approved' | 'rejected') =>
    request.post(`/admin/clubs/${id}/certification`, null, { params: { status } }),
  pendingRecruitments: () => request.get('/admin/recruitments/pending'),
  auditRecruitment: (id: number, status: 'approved' | 'rejected') =>
    request.post(`/admin/recruitments/${id}/audit`, null, { params: { status } }),
  users: () => request.get('/admin/users'),
  banUser: (id: number) => request.post(`/admin/users/${id}/ban`),
  unbanUser: (id: number) => request.post(`/admin/users/${id}/unban`),
  pendingCertifications: (params?: any) => request.get('/admin/clubs/certifications/pending', { params }),
  reviewClubCertification: (id: number, status: string, remark?: string) =>
    request.post(`/admin/clubs/certifications/${id}/review`, null, { params: { status, remark } }),
  pendingReports: (params?: any) => request.get('/admin/reports', { params }),
  processReport: (id: number, action: string, resultNote?: string) =>
    request.post(`/admin/reports/${id}/process`, null, { params: { action, resultNote } }),
}
