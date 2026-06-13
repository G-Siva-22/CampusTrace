import api, { unwrap } from './axios'

export const getMatches = () => api.get('/matches').then(unwrap)
export const claimMatch = (id) => api.post(`/matches/${id}/claim`, {}).then(unwrap)
export const rejectMatch = (id) => api.patch(`/matches/${id}`, { status: 'REJECTED' }).then(unwrap)
