import request from '@/utils/request'

export function getProjectLineageTree(projectId: number) {
    return request({
        url: `/api/admin/lineage/tree/${projectId}`,
        method: 'get'
    })
}

export function saveLineage(data: any) {
    return request({
        url: '/api/admin/lineage',
        method: 'post',
        data
    })
}

export function updateLineage(id: number, data: any) {
    return request({
        url: `/api/admin/lineage/${id}`,
        method: 'put',
        data
    })
}

export function deleteLineage(id: number) {
    return request({
        url: `/api/admin/lineage/${id}`,
        method: 'delete'
    })
}
