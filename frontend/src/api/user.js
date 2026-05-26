import request from '@/utils/request'

// 获取用户信息
export const getUserInfo = () => {
    return request({
        url: '/user/info',
        method: 'get'
    })
}

// 更新用户资料
export const updateUserProfile = (data) => {
    return request({
        url: '/user/profile',
        method: 'put',
        data
    })
}

// 更新手机号
export const updateUserPhone = (phone) => {
    return request({
        url: '/user/phone',
        method: 'put',
        params: { phone }
    })
}

// 更新昵称
export const updateNickname = (nickname) => {
    return request({
        url: '/user/nickname',
        method: 'put',
        params: { nickname }
    })
}

// 更新头像
export const updateAvatar = (avatar) => {
    return request({
        url: '/user/avatar',
        method: 'put',
        params: { avatar }
    })
}

// 提交实名认证
export const submitVerification = (data) => {
    return request({
        url: '/user/verification',
        method: 'post',
        data
    })
}

// 获取实名认证状态
export const getVerificationStatus = () => {
    return request({
        url: '/user/verification/status',
        method: 'get'
    })
}