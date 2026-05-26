import request from '@/utils/request'

// 获取所有分类
export const getCategories = () => {
    return request({
        url: '/categories',
        method: 'get'
    })
}

// 获取一级分类
export const getParentCategories = () => {
    return request({
        url: '/categories/parents',
        method: 'get'
    })
}

// 获取子分类
export const getChildCategories = (parentId) => {
    return request({
        url: `/categories/child/${parentId}`,
        method: 'get'
    })
}