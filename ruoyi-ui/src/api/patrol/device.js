import request from '@/utils/request'

export function listDevice(query) {
  return request({
    url: '/system/device/list',
    method: 'get',
    params: query
  })
}

export function getDevice(deviceId) {
  return request({
    url: '/system/device/' + deviceId,
    method: 'get'
  })
}

export function addDevice(data) {
  return request({
    url: '/system/device',
    method: 'post',
    data
  })
}

export function updateDevice(data) {
  return request({
    url: '/system/device',
    method: 'put',
    data
  })
}

export function changeDeviceStatus(deviceId, status) {
  return request({
    url: '/system/device/' + deviceId + '/status',
    method: 'put',
    data: { status }
  })
}

export function delDevice(deviceId) {
  return request({
    url: '/system/device/' + deviceId,
    method: 'delete'
  })
}

export function listAvailableDevice() {
  return request({
    url: '/system/device/available',
    method: 'get'
  })
}
