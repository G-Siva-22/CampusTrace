import api, { unwrap } from './axios'

export const getHandoff = (id) => api.get(`/handoffs/${id}`).then(unwrap)
export const resolveHandoff = (id, payload) => api.patch(`/handoffs/${id}/resolve`, payload).then(unwrap)
