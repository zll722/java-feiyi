import request from '@/utils/request'

export function getPortalProjectUgc(projectId: number | string) {
  return request.get(`/api/portal/projects/${projectId}/ugc`)
}

export function submitProjectUgc(data: any) {
  return request.post('/api/user/ugc', data)
}
