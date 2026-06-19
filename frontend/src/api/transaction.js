import request from './request'

export const getTransactions = (userId) => {
  return request.get(`/transactions/user/${userId}`)
}

export const getTransactionsByRange = (userId, start, end) => {
  return request.get(`/transactions/user/${userId}/range`, {
    params: { start, end }
  })
}

export const createTransaction = (data) => {
  return request.post('/transactions', data)
}

export const updateTransaction = (id, data) => {
  return request.put(`/transactions/${id}`, data)
}

export const deleteTransaction = (id) => {
  return request.delete(`/transactions/${id}`)
}

