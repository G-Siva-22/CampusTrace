import api, { unwrap } from './axios'

export const getReports = (params = {}) => api.get('/reports', { params }).then(unwrap)
export const createReport = (payload) => api.post('/reports', payload).then(unwrap)
export const createReportWithPhotos = (payload, photos = []) => {
  const formData = new FormData()
  formData.append('report', new Blob([JSON.stringify(payload)], { type: 'application/json' }))
  photos.forEach((photo) => formData.append('photos', photo))
  return api.post('/reports/multipart', formData).then(unwrap)
}
export const getReport = (id) => api.get(`/reports/${id}`).then(unwrap)
export const getMyReports = () => api.get('/reports/my').then(unwrap)
export const updateReportStatus = (id, status) => api.patch(`/reports/${id}/status`, { status }).then(unwrap)
export const getReportMatches = (id) => api.get(`/reports/${id}/matches`).then(unwrap)
export const getAdminReports = (params = {}) => api.get('/admin/reports', { params }).then(unwrap)
export const getAdminStats = () => api.get('/admin/stats').then(unwrap)
export const adminUpdateReportStatus = (id, status) =>
  api.patch(`/admin/reports/${id}/status`, { status }).then(unwrap)
