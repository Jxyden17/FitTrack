import { request } from './apiClient'

export const getWeightInsights = (accessToken) =>
  request('/weight-insights', {
    accessToken,
  })
