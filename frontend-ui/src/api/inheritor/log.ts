// @ts-ignore
import request from '@/utils/request'

export function getMyLogs(params: any) {
    return request({
        url: '/api/inheritor/logs/page',
        method: 'get',
        params
    })
}

export function getLogDetail(id: number) {
    return request({
        url: `/api/inheritor/logs/${id}`,
        method: 'get'
    })
}

export function createLog(data: any) {
    return request({
        url: '/api/inheritor/logs',
        method: 'post',
        data
    })
}

export function updateLog(id: number, data: any) {
    return request({
        url: `/api/inheritor/logs/${id}`,
        method: 'put',
        data
    })
}

export function deleteLog(id: number) {
    return request({
        url: `/api/inheritor/logs/${id}`,
        method: 'delete'
    })
}
