import { request } from './apiClient'

export const listWeightEntries = (accessToken) =>
  request('/weight-entries', {
    accessToken,
  })

export const createWeightEntry = (payload, accessToken) =>
  request('/weight-entries', {
    method: 'POST',
    body: payload,
    accessToken,
  })

export const updateWeightEntry = (id, payload, accessToken) =>
  request(`/weight-entries/${id}`, {
    method: 'PUT',
    body: payload,
    accessToken,
  })

export const deleteWeightEntry = (id, accessToken) =>
  request(`/weight-entries/${id}`, {
    method: 'DELETE',
    accessToken,
  })
