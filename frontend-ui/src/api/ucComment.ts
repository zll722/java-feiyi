import request from '@/utils/request'

export function getCommentPage(params: any) {
    return request({
        url: '/api/admin/comments/page',
        method: 'get',
        params
    })
}

export function updateCommentStatus(id: number, status: number) {
    return request({
        url: `/api/admin/comments/${id}/status/${status}`,
        method: 'put'
    })
}

export function deleteComment(id: number) {
    return request({
        url: `/api/admin/comments/${id}`,
        method: 'delete'
    })
}
