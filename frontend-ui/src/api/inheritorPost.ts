import request from '@/utils/request'

export function getPostPage(params: any) {
    return request({
        url: '/api/admin/inheritor-posts/page',
        method: 'get',
        params
    })
}

export function deletePost(id: number) {
    return request({
        url: `/api/admin/inheritor-posts/${id}`,
        method: 'delete'
    })
}
