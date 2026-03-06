import request from '@/utils/request'

export function listAllBanners() {
    return request({
        url: '/api/admin/banners/list',
        method: 'get'
    })
}

export function saveBanner(data: any) {
    return request({
        url: '/api/admin/banners',
        method: 'post',
        data
    })
}

export function updateBanner(id: number, data: any) {
    return request({
        url: `/api/admin/banners/${id}`,
        method: 'put',
        data
    })
}

export function deleteBanner(id: number) {
    return request({
        url: `/api/admin/banners/${id}`,
        method: 'delete'
    })
}

export function updateBannerStatus(id: number, status: number) {
    return request({
        url: `/api/admin/banners/${id}/status/${status}`,
        method: 'put'
    })
}
