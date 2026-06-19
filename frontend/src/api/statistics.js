import request from './request'

export const getStatistics = (userId, type, startDate, endDate) => {
  return request.get(`/statistics/${userId}`, {
    params: { type, startDate, endDate }
  })
}

