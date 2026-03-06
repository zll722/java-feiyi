import request from '@/utils/request'

export function getCluePage(params: any) {
    return request({
        url: '/api/admin/ich-clues/page',
        method: 'get',
        params
    })
}

export function auditClue(id: number, status: string, remark?: string) {
    return request({
        url: `/api/admin/ich-clues/${id}/audit/${status}`,
        method: 'put',
        params: { remark }
    })
}

export function deleteClue(id: number) {
    return request({
        url: `/api/admin/ich-clues/${id}`,
        method: 'delete'
    })
}
