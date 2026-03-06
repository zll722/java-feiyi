import request from '@/utils/request'

export function getConsultationPage(params: any) {
    return request({
        url: '/api/admin/consultations/page',
        method: 'get',
        params
    })
}

export function deleteConsultation(id: number) {
    return request({
        url: `/api/admin/consultations/${id}`,
        method: 'delete'
    })
}
