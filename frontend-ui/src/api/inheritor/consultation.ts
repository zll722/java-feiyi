// @ts-ignore
import request from '@/utils/request'

export function getMyConsultations(params: any) {
    return request({
        url: '/api/inheritor/consultations/page',
        method: 'get',
        params
    })
}

export function replyConsultation(id: number, data: any) {
    return request({
        url: `/api/inheritor/consultations/${id}/reply`,
        method: 'post',
        data
    })
}
