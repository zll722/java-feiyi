import request from '@/utils/request'

export function getUgcPage(params: any) {
    return request({
        url: '/api/admin/ugc/page',
        method: 'get',
        params
    })
}

export function updateUgcStatus(id: number, status: number) {
    return request({
        url: `/api/admin/ugc/${id}/status/${status}`,
        method: 'put'
    })
}

export function deleteUgc(id: number) {
    return request({
        url: `/api/admin/ugc/${id}`,
        method: 'delete'
    })
}
