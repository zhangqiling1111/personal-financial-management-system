import request from './request'

// 获取用户的所有分类
export const getCategories = (userId) => {
  return request.get(`/categories/user/${userId}`)
}

// 获取用户指定类型的分类
export const getCategoriesByType = (userId, type) => {
  return request.get(`/categories/user/${userId}/type/${type}`)
}

// 获取用户指定父分类下的子分类
export const getSubCategories = (userId, parentId) => {
  return request.get(`/categories/user/${userId}/parent/${parentId}`)
}

// 获取单个分类详情
export const getCategory = (id) => {
  return request.get(`/categories/${id}`)
}

// 创建新分类
export const createCategory = (data) => {
  return request.post('/categories', data)
}

// 更新分类
export const updateCategory = (id, data) => {
  return request.put(`/categories/${id}`, data)
}

// 删除分类
export const deleteCategory = (id) => {
  return request.delete(`/categories/${id}`)
}
