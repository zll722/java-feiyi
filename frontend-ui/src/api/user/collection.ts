import request from '@/utils/request'

export function getMyCollections(params: any) {
    return request({
        url: '/api/user/collections',
        method: 'get',
        params
    })
}

export function toggleCollection(targetType: string, targetId: number) {
    return request({
        url: `/api/user/collections/${targetType}/${targetId}`,
        method: 'post'
    })
}

export function checkCollectionStatus(targetType: string, targetId: number) {
    return request({
        url: `/api/user/collections/${targetType}/${targetId}/status`,
        method: 'get'
    })
}
