import request from '@/utils/request'

// 查询无人机列表
export function listDrone(query) {
  return request({
    url: '/system/drone/list',
    method: 'get',
    params: query
  })
}

// 查询无人机详细
export function getDrone(droneId) {
  return request({
    url: '/system/drone/' + droneId,
    method: 'get'
  })
}

// 新增无人机
export function addDrone(data) {
  return request({
    url: '/system/drone',
    method: 'post',
    data: data
  })
}

// 修改无人机
export function updateDrone(data) {
  return request({
    url: '/system/drone',
    method: 'put',
    data: data
  })
}

// 删除无人机
export function delDrone(droneId) {
  return request({
    url: '/system/drone/' + droneId,
    method: 'delete'
  })
}
