import request from '@/utils/request'

export function getMyArtworks(params: any) {
    return request({
        url: '/api/inheritor/artworks/page',
        method: 'get',
        params
    })
}

export function getArtworkDetail(id: number) {
    return request({
        url: `/api/inheritor/artworks/${id}`,
        method: 'get'
    })
}

export function createArtwork(data: any) {
    return request({
        url: '/api/inheritor/artworks',
        method: 'post',
        data
    })
}

export function updateArtwork(id: number, data: any) {
    return request({
        url: `/api/inheritor/artworks/${id}`,
        method: 'put',
        data
    })
}

export function deleteArtwork(id: number) {
    return request({
        url: `/api/inheritor/artworks/${id}`,
        method: 'delete'
    })
}
