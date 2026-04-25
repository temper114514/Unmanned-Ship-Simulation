export const DEVICE_STATUS_OPTIONS = [
  { value: 'normal', label: '正常', type: 'success' },
  { value: 'repair', label: '维修中', type: 'warning' },
  { value: 'offline', label: '离线', type: 'info' },
  { value: 'tasking', label: '任务中', type: '' },
  { value: 'scrapped', label: '已报废', type: 'danger' }
]

export const DEVICE_ENTRY_STATUS_OPTIONS = [
  { value: 'normal', label: '正常', type: 'success' },
  { value: 'repair', label: '维修中', type: 'warning' },
  { value: 'scrapped', label: '已报废', type: 'danger' }
]

export const DEVICE_MANUAL_STATUS_OPTIONS = [
  { value: 'normal', label: '正常', type: 'success' },
  { value: 'repair', label: '维修中', type: 'warning' },
  { value: 'offline', label: '离线', type: 'info' },
  { value: 'tasking', label: '任务中', type: '' }
]

export const TASK_STATUS_OPTIONS = [
  { value: 'pending', label: '待执行', type: 'info' },
  { value: 'running', label: '执行中', type: 'warning' },
  { value: 'completed', label: '已完成', type: 'success' },
  { value: 'cancelled', label: '已取消', type: 'danger' }
]

export function findStatusMeta(options, value) {
  return options.find(item => item.value === value) || { value, label: value || '-', type: 'info' }
}

export function safeJsonParse(value, fallback = []) {
  if (!value) {
    return fallback
  }
  if (Array.isArray(value) || typeof value === 'object') {
    return value
  }
  try {
    return JSON.parse(value)
  } catch (error) {
    return fallback
  }
}

export function getPointLabel(point, index) {
  return point && point.label ? point.label : `P${index + 1}`
}

export function isGeoPoint(point) {
  return Number.isFinite(Number(point && point.lng)) && Number.isFinite(Number(point && point.lat))
}

export function isLegacyPoint(point) {
  return Number.isFinite(Number(point && point.x)) && Number.isFinite(Number(point && point.y))
}

function clamp(value, min, max) {
  return Math.max(min, Math.min(max, value))
}

function round(value, digits = 6) {
  return Number(Number(value).toFixed(digits))
}

export function buildRoutePointsPayload(points = []) {
  return JSON.stringify(normalizeRoutePoints(points).map((point, index) => {
    if (isGeoPoint(point)) {
      return {
        lng: round(point.lng, 6),
        lat: round(point.lat, 6),
        label: getPointLabel(point, index)
      }
    }
    return {
      x: round(clamp(Number(point.x), 0, 100), 1),
      y: round(clamp(Number(point.y), 0, 100), 1),
      label: getPointLabel(point, index)
    }
  }))
}

export function normalizeRoutePoints(points = []) {
  return safeJsonParse(points, []).map((point, index) => {
    if (isGeoPoint(point)) {
      return {
        lng: round(point.lng, 6),
        lat: round(point.lat, 6),
        label: getPointLabel(point, index)
      }
    }
    if (isLegacyPoint(point)) {
      return {
        x: round(clamp(Number(point.x), 0, 100), 1),
        y: round(clamp(Number(point.y), 0, 100), 1),
        label: getPointLabel(point, index)
      }
    }
    return null
  }).filter(Boolean)
}
