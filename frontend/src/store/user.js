import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getUserInfo as getUserInfoApi } from '@/api/auth'
import { updateUserProfile, updateUserPhone } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: localStorage.getItem('userId') || '',
    nickname: localStorage.getItem('nickname') || '',
    avatar: localStorage.getItem('avatar') || '',
    phone: localStorage.getItem('phone') || '',
    role: parseInt(localStorage.getItem('role') || '0')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.role === 1,
    userInfo: (state) => ({
      userId: state.userId,
      nickname: state.nickname,
      avatar: state.avatar,
      phone: state.phone,
      role: state.role
    })
  },

  actions: {
    // 初始化
    init() {
      this.token = localStorage.getItem('token') || ''
      this.userId = localStorage.getItem('userId') || ''
      this.nickname = localStorage.getItem('nickname') || ''
      this.avatar = localStorage.getItem('avatar') || ''
      this.phone = localStorage.getItem('phone') || ''
      this.role = parseInt(localStorage.getItem('role') || '0')
    },

    // 登录
    async login(loginData) {
      try {
        const res = await loginApi(loginData)
        if (res.code === 200) {
          const { token, userId, nickname, avatar, role } = res.data

          this.token = token
          this.userId = userId
          this.nickname = nickname
          this.avatar = avatar || ''
          this.role = role || 0

          localStorage.setItem('token', token)
          localStorage.setItem('userId', userId)
          localStorage.setItem('nickname', nickname)
          localStorage.setItem('avatar', avatar || '')
          localStorage.setItem('role', role || 0)

          return true
        }
        throw new Error(res.message || '登录失败')
      } catch (error) {
        console.error('登录失败:', error)
        throw error
      }
    },

    // 注册
    async register(registerData) {
      try {
        const res = await registerApi(registerData)
        if (res.code === 200) {
          const { token, userId, nickname, avatar, role } = res.data

          this.token = token
          this.userId = userId
          this.nickname = nickname
          this.avatar = avatar || ''
          this.role = role || 0

          localStorage.setItem('token', token)
          localStorage.setItem('userId', userId)
          localStorage.setItem('nickname', nickname)
          localStorage.setItem('avatar', avatar || '')
          localStorage.setItem('role', role || 0)

          return true
        }
        throw new Error(res.message || '注册失败')
      } catch (error) {
        console.error('注册失败:', error)
        throw error
      }
    },

    // 获取用户信息
    async getUserInfo() {
      if (!this.token) return null

      try {
        const res = await getUserInfoApi()
        if (res.code === 200) {
          const { userId, nickname, avatar, phone, role } = res.data

          this.userId = userId
          this.nickname = nickname
          this.avatar = avatar || ''
          this.phone = phone || ''
          this.role = role || 0

          localStorage.setItem('userId', userId)
          localStorage.setItem('nickname', nickname)
          localStorage.setItem('avatar', avatar || '')
          localStorage.setItem('phone', phone || '')
          localStorage.setItem('role', role || 0)

          return res.data
        }
        return null
      } catch (error) {
        console.error('获取用户信息失败:', error)
        return null
      }
    },

    // 更新用户信息
    async updateUserInfo(data) {
      try {
        const res = await updateUserProfile(data)
        if (res.code === 200) {
          if (data.nickname !== undefined) {
            this.nickname = data.nickname
            localStorage.setItem('nickname', this.nickname)
          }
          if (data.avatar !== undefined) {
            this.avatar = data.avatar
            localStorage.setItem('avatar', this.avatar)
          }
          if (data.phone !== undefined) {
            this.phone = data.phone
            localStorage.setItem('phone', this.phone)
          }
          return true
        }
        throw new Error(res.message || '更新失败')
      } catch (error) {
        console.error('更新用户信息失败:', error)
        throw error
      }
    },

    // 更新头像
    async updateAvatar(avatarUrl) {
      return this.updateUserInfo({ avatar: avatarUrl })
    },

    // 更新昵称
    async updateNickname(nickname) {
      return this.updateUserInfo({ nickname: nickname })
    },

    // 更新手机号
    async updatePhone(phone) {
      try {
        const res = await updateUserPhone(phone)
        if (res.code === 200) {
          this.phone = phone
          localStorage.setItem('phone', phone)
          return true
        }
        throw new Error(res.message || '更新失败')
      } catch (error) {
        console.error('更新手机号失败:', error)
        throw error
      }
    },

    // 登出
    logout() {
      this.token = ''
      this.userId = ''
      this.nickname = ''
      this.avatar = ''
      this.phone = ''
      this.role = 0

      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('nickname')
      localStorage.removeItem('avatar')
      localStorage.removeItem('phone')
      localStorage.removeItem('role')
    }
  }
})
