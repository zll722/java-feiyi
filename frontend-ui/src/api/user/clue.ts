import request from '@/utils/request'

export function getMyClues(params: any) {
    return request({
        url: '/api/user/clues',
        method: 'get',
        params
    })
}

export function submitClue(data: any) {
    return request({
        url: `/api/user/clues`,
        method: 'post',
        data
    })
}
