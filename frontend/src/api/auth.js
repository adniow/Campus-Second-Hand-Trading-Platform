import request from '@/utils/request'

// 登录
export const login = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data: {
      account: data.account,
      password: data.password
    }
  })
}

// 注册
export const register = (data) => {
  return request({
    url: '/auth/register',
    method: 'post',
    data: {
      studentId: data.studentId,
      password: data.password,
      confirmPassword: data.confirmPassword,
      nickname: data.nickname || ''
    }
  })
}

// 登出
export const logout = () => {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 获取用户信息（注意路径：/user/info）
export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get'
  })
}