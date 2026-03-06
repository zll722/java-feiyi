import request from '@/utils/request'

// 获取公开评论（免登录或带 Token）
export function getPublicComments(params: any) {
    return request({
        url: '/api/portal/comments',
        method: 'get',
        params
    })
}

// 登录用户发表评论（含打分）
export function postUserComment(data: any) {
    return request({
        url: '/api/user/comments',
        method: 'post',
        data
    })
}
