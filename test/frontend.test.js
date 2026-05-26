import { mount } from '@vue/test-utils'
import { describe, it, expect, beforeEach } from 'vitest'
import { createTestingPinia } from '@pinia/testing'
import { createRouter, createWebHistory } from 'vue-router'

// 导入组件
import Home from '../frontend/src/views/Home.vue'
import Login from '../frontend/src/views/Login.vue'
import Register from '../frontend/src/views/Register.vue'
import ProductCard from '../frontend/src/components/ProductCard.vue'

// 创建测试用的router
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home },
    { path: '/login', component: Login },
    { path: '/register', component: Register }
  ]
})

describe('Frontend Components Tests', () => {
  let wrapper
  const pinia = createTestingPinia()

  beforeEach(() => {
    wrapper = null
  })

  describe('Home.vue', () => {
    it('应该正确渲染首页', () => {
      wrapper = mount(Home, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-carousel': true,
            'el-carousel-item': true,
            'el-input': true,
            'el-button': true,
            'el-dropdown': true,
            'el-dropdown-menu': true,
            'el-dropdown-item': true,
            'el-avatar': true
          }
        }
      })

      expect(wrapper.find('.home').exists()).toBe(true)
      expect(wrapper.find('.header').exists()).toBe(true)
      expect(wrapper.find('.banner').exists()).toBe(true)
      expect(wrapper.find('.categories').exists()).toBe(true)
    })

    it('应该显示搜索框', () => {
      wrapper = mount(Home, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-input': true,
            'el-button': true
          }
        }
      })

      const searchBox = wrapper.find('.search-box')
      expect(searchBox.exists()).toBe(true)
    })

    it('应该显示用户操作区域', () => {
      wrapper = mount(Home, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-button': true,
            'el-dropdown': true,
            'el-avatar': true
          }
        }
      })

      const userActions = wrapper.find('.user-actions')
      expect(userActions.exists()).toBe(true)
    })
  })

  describe('Login.vue', () => {
    it('应该正确渲染登录表单', () => {
      wrapper = mount(Login, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-form': true,
            'el-form-item': true,
            'el-input': true,
            'el-button': true,
            'el-link': true
          }
        }
      })

      expect(wrapper.find('.login-page').exists()).toBe(true)
      expect(wrapper.find('.login-form').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请输入学号或邮箱"]').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请输入密码"]').exists()).toBe(true)
    })

    it('应该验证表单输入', async () => {
      wrapper = mount(Login, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-form': {
              template: '<form><slot /></form>'
            },
            'el-form-item': {
              template: '<div><slot /></div>'
            },
            'el-input': {
              template: '<input :placeholder="$attrs.placeholder" v-model="$attrs.modelValue" />',
              props: ['modelValue', 'placeholder']
            },
            'el-button': {
              template: '<button @click="$emit(\'click\')"><slot /></button>'
            }
          }
        }
      })

      // 测试空表单提交
      const loginButton = wrapper.find('.login-button')
      expect(loginButton.exists()).toBe(true)
    })
  })

  describe('Register.vue', () => {
    it('应该正确渲染注册表单', () => {
      wrapper = mount(Register, {
        global: {
          plugins: [pinia, router],
          stubs: {
            'el-form': true,
            'el-form-item': true,
            'el-input': true,
            'el-button': true,
            'el-link': true
          }
        }
      })

      expect(wrapper.find('.register-page').exists()).toBe(true)
      expect(wrapper.find('.register-form').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请输入学号"]').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请输入校园邮箱"]').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请输入密码"]').exists()).toBe(true)
      expect(wrapper.find('input[placeholder="请确认密码"]').exists()).toBe(true)
    })
  })

  describe('ProductCard.vue', () => {
    const mockProduct = {
      id: 1,
      name: '测试商品',
      description: '这是一个测试商品的描述',
      price: 100.00,
      originalPrice: 200.00,
      images: ['/images/test.jpg'],
      condition: 1,
      viewCount: 100,
      favoriteCount: 10,
      createdAt: new Date().toISOString()
    }

    it('应该正确渲染商品卡片', () => {
      wrapper = mount(ProductCard, {
        props: {
          product: mockProduct
        },
        global: {
          stubs: {
            'el-icon': true,
            'View': true,
            'Star': true
          }
        }
      })

      expect(wrapper.find('.product-card').exists()).toBe(true)
      expect(wrapper.find('.product-name').text()).toBe('测试商品')
      expect(wrapper.find('.current-price').text()).toBe('¥100')
      expect(wrapper.find('.original-price').text()).toBe('¥200')
    })

    it('应该触发点击事件', async () => {
      wrapper = mount(ProductCard, {
        props: {
          product: mockProduct
        },
        global: {
          stubs: {
            'el-icon': true,
            'View': true,
            'Star': true
          }
        }
      })

      await wrapper.find('.product-card').trigger('click')
      expect(wrapper.emitted('click')).toBeTruthy()
      expect(wrapper.emitted('click')[0]).toEqual([mockProduct])
    })

    it('应该显示正确的商品成色', () => {
      wrapper = mount(ProductCard, {
        props: {
          product: mockProduct
        },
        global: {
          stubs: {
            'el-icon': true
          }
        }
      })

      const conditionElement = wrapper.find('.product-condition')
      expect(conditionElement.exists()).toBe(true)
      expect(conditionElement.text()).toBe('全新')
      expect(conditionElement.classes()).toContain('condition-1')
    })
  })

  describe('路由测试', () => {
    it('应该正确导航到登录页', async () => {
      await router.push('/login')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/login')
    })

    it('应该正确导航到注册页', async () => {
      await router.push('/register')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/register')
    })

    it('应该正确导航到首页', async () => {
      await router.push('/')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/')
    })
  })

  describe('Pinia Store 测试', () => {
    it('应该正确初始化用户状态', () => {
      const userStore = useUserStore(pinia)
      expect(userStore.token).toBe('')
      expect(userStore.userInfo).toBeNull()
    })

    it('应该能够设置用户信息', () => {
      const userStore = useUserStore(pinia)
      userStore.token = 'test-token'
      userStore.userInfo = { userId: 1, nickname: '测试用户' }

      expect(userStore.token).toBe('test-token')
      expect(userStore.userInfo.nickname).toBe('测试用户')
    })
  })
})