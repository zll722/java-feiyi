import request from '@/utils/request'

export function getMyMedia(params: any) {
    return request({
        url: '/api/inheritor/media',
        method: 'get',
        params
    })
}

export function createMedia(data: any) {
    return request({
        url: '/api/media',
        method: 'post',
        data
    })
}

export function updateMedia(id: number, data: any) {
    return request({
        url: `/api/media/${id}`,
        method: 'put',
        data
    })
}

export function deleteMedia(id: number) {
    return request({
        url: `/api/media/${id}`,
        method: 'delete'
    })
}
