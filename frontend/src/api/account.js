import request from './request'

export const getAccounts = (userId) => {
  return request.get(`/accounts/user/${userId}`)
}

export const createAccount = (data) => {
  return request.post('/accounts', data)
}

export const updateAccount = (id, data) => {
  return request.put(`/accounts/${id}`, data)
}

export const freezeAccount = (id) => {
  return request.put(`/accounts/${id}/freeze`)
}

export const unfreezeAccount = (id) => {
  return request.put(`/accounts/${id}/unfreeze`)
}

export const closeAccount = (id) => {
  return request.put(`/accounts/${id}/close`)
}

