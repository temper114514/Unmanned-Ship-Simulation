import request from '@/utils/request'

// 查询无人机场列表
export function listDock(query) {
  return request({
    url: '/system/dock/list',
    method: 'get',
    params: query
  })
}

// 查询无人机场详细
export function getDock(dockId) {
  return request({
    url: '/system/dock/' + dockId,
    method: 'get'
  })
}

// 新增无人机场
export function addDock(data) {
  return request({
    url: '/system/dock',
    method: 'post',
    data: data
  })
}

// 修改无人机场
export function updateDock(data) {
  return request({
    url: '/system/dock',
    method: 'put',
    data: data
  })
}

// 删除无人机场
export function delDock(dockId) {
  return request({
    url: '/system/dock/' + dockId,
    method: 'delete'
  })
}
