import request from '@/utils/request'

export function getPortalHomeStats() {
  return request.get('/api/portal/home/stats')
}
