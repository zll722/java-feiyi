import request from '@/utils/request'

export function getAnnouncementPage(params: any) {
    return request({
        url: '/api/admin/announcements/page',
        method: 'get',
        params
    })
}

export function saveAnnouncement(data: any) {
    return request({
        url: '/api/admin/announcements',
        method: 'post',
        data
    })
}

export function updateAnnouncement(id: number, data: any) {
    return request({
        url: `/api/admin/announcements/${id}`,
        method: 'put',
        data
    })
}

export function deleteAnnouncement(id: number) {
    return request({
        url: `/api/admin/announcements/${id}`,
        method: 'delete'
    })
}

export function updateAnnouncementStatus(id: number, status: number) {
    return request({
        url: `/api/admin/announcements/${id}/status/${status}`,
        method: 'put'
    })
}
