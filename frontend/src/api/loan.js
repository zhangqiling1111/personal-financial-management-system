import request from './request'

// 获取借贷记录列表
export const getLoans = (userId) => {
  return request.get(`/loans/user/${userId}`)
}

// 获取单个借贷记录详情
export const getLoanDetail = (id) => {
  return request.get(`/loans/${id}`)
}

// 创建新的借贷记录
export const createLoan = (data) => {
  return request.post('/loans', data)
}

// 更新借贷记录
export const updateLoan = (id, data) => {
  return request.put(`/loans/${id}`, data)
}

// 删除借贷记录
export const deleteLoan = (id) => {
  return request.delete(`/loans/${id}`)
}

// 还款（对应后端 PUT /loans/{id}/repay）
export const repayLoan = (id, data) => {
  return request.put(`/loans/${id}/repay`, data)
}

// 获取借贷统计信息
export const getLoanStatistics = (userId) => {
  return request.get(`/loans/user/${userId}/statistics`)
}
