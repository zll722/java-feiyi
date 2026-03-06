import request from '@/utils/request'

export function getLogPage(params: any) {
    return request({
        url: '/api/admin/inheritor-logs/page',
        method: 'get',
        params
    })
}

export function deleteLog(id: number) {
    return request({
        url: `/api/admin/inheritor-logs/${id}`,
        method: 'delete'
    })
}
