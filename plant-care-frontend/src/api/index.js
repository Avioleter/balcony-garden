import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

// ============ Dict Items ============
export function fetchDictItems(typeCode) {
  return api.get('/dict/items', { params: { typeCode } })
}

// ============ Plant Varieties ============
export function fetchVarieties() {
  return api.get('/varieties')
}

export function fetchVariety(id) {
  return api.get(`/varieties/${id}`)
}

export function searchVarieties(name) {
  return api.get('/varieties/search', { params: { name } })
}

export function createVariety(data) {
  return api.post('/varieties', data)
}

export function updateVariety(id, data) {
  return api.put(`/varieties/${id}`, data)
}

export function deleteVariety(id) {
  return api.delete(`/varieties/${id}`)
}

// ============ My Plants ============
export function fetchPlants(status) {
  const params = status ? { status } : {}
  return api.get('/plants', { params })
}

export function fetchPlant(id) {
  return api.get(`/plants/${id}`)
}

export function searchPlants(name) {
  return api.get('/plants/search', { params: { name } })
}

export function createPlant(data) {
  return api.post('/plants', data)
}

export function updatePlant(id, data) {
  return api.put(`/plants/${id}`, data)
}

export function deletePlant(id) {
  return api.delete(`/plants/${id}`)
}

// ============ Care Logs ============
export function fetchCareLogs(plantId) {
  const params = plantId ? { plantId } : {}
  return api.get('/care-logs', { params })
}

export function createCareLog(data) {
  return api.post('/care-logs', data)
}

export function deleteCareLog(id) {
  return api.delete(`/care-logs/${id}`)
}

// ============ Care Reminders ============
export function fetchReminders(plantId, showAll = false) {
  const params = {}
  if (plantId) params.plantId = plantId
  if (showAll) params.showAll = true
  return api.get('/reminders', { params })
}

export function createReminder(data) {
  return api.post('/reminders', data)
}

export function completeReminder(id) {
  return api.put(`/reminders/${id}/complete`)
}

export function deleteReminder(id) {
  return api.delete(`/reminders/${id}`)
}

// ============ Dashboard stats (composite) ============
export async function fetchDashboardData() {
  const [plantsRes, remindersRes, logsRes] = await Promise.all([
    fetchPlants(),
    fetchReminders(),
    fetchCareLogs(),
  ])
  return {
    plants: plantsRes.data,
    reminders: remindersRes.data,
    recentLogs: logsRes.data.slice(0, 5),
  }
}
