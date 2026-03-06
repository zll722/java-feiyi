import request from '@/utils/request'

export function getUserPage(params: any) {
    return request({
        url: '/api/admin/users/page',
        method: 'get',
        params
    })
}

export function saveUser(data: any) {
    return request({
        url: '/api/admin/users',
        method: 'post',
        data
    })
}

export function updateUser(id: number, data: any) {
    return request({
        url: `/api/admin/users/${id}`,
        method: 'put',
        data
    })
}

export function deleteUser(id: number) {
    return request({
        url: `/api/admin/users/${id}`,
        method: 'delete'
    })
}

export function updateStatus(id: number, status: number) {
    return request({
        url: `/api/admin/users/${id}/status/${status}`,
        method: 'put'
    })
}

export function resetPassword(id: number, newPassword?: string) {
    return request({
        url: `/api/admin/users/${id}/reset-password`,
        method: 'put',
        params: { newPassword }
    })
}
