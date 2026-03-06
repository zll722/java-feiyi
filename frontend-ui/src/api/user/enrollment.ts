import request from '@/utils/request'

export function getMyEnrollments() {
    return request({
        url: '/api/enrollments/mine',
        method: 'get'
    })
}

export function cancelEnrollment(id: number) {
    return request({
        url: `/api/enrollments/${id}/cancel`,
        method: 'post'
    })
}
