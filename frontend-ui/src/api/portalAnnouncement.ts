import request from '@/utils/request'

export function getPortalAnnouncements() {
  return request.get('/api/portal/announcements')
}

export function getPortalAnnouncementDetail(id: number) {
  return request.get(`/api/portal/announcements/${id}`)
}
