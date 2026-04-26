import request from '@/utils/request'

export function getPortalInheritorLogs(id: number | string) {
  return request.get(`/api/portal/inheritors/${id}/logs`)
}
