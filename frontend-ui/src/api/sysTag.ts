import request from '@/utils/request'

export function listAllTags() {
    return request({
        url: '/api/admin/tags/list',
        method: 'get'
    })
}

export function saveTag(data: any) {
    return request({
        url: '/api/admin/tags',
        method: 'post',
        data
    })
}

export function updateTag(id: number, data: any) {
    return request({
        url: `/api/admin/tags/${id}`,
        method: 'put',
        data
    })
}

export function deleteTag(id: number) {
    return request({
        url: `/api/admin/tags/${id}`,
        method: 'delete'
    })
}
