import request from '@/utils/request'

export function updateProfileInfo(data: any) {
    return request({
        url: '/api/user/profile/info',
        method: 'put',
        data
    })
}

export function updatePassword(data: any) {
    return request({
        url: '/api/user/profile/password',
        method: 'put',
        data
    })
}
