import request from '@/utils/request'

export function getArtworkPage(params: any) {
    return request({
        url: '/api/admin/inheritor-artworks/page',
        method: 'get',
        params
    })
}

export function deleteArtwork(id: number) {
    return request({
        url: `/api/admin/inheritor-artworks/${id}`,
        method: 'delete'
    })
}
