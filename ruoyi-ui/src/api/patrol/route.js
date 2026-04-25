import request from '@/utils/request'

export function listRoute(query) {
  return request({
    url: '/system/route/list',
    method: 'get',
    params: query
  })
}

export function getRoute(routeId) {
  return request({
    url: '/system/route/' + routeId,
    method: 'get'
  })
}

export function addRoute(data) {
  return request({
    url: '/system/route',
    method: 'post',
    data
  })
}

export function updateRoute(data) {
  return request({
    url: '/system/route',
    method: 'put',
    data
  })
}

export function delRoute(routeId) {
  return request({
    url: '/system/route/' + routeId,
    method: 'delete'
  })
}

export function listRouteOptions() {
  return request({
    url: '/system/route/optionselect',
    method: 'get'
  })
}
