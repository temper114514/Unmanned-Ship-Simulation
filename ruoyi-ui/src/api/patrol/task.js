import request from '@/utils/request'

export function listTask(query) {
  return request({
    url: '/system/task/list',
    method: 'get',
    params: query
  })
}

export function getTask(taskId) {
  return request({
    url: '/system/task/' + taskId,
    method: 'get'
  })
}

export function addTask(data) {
  return request({
    url: '/system/task',
    method: 'post',
    data
  })
}

export function updateTask(data) {
  return request({
    url: '/system/task',
    method: 'put',
    data
  })
}

export function startTask(taskId) {
  return request({
    url: '/system/task/' + taskId + '/start',
    method: 'put'
  })
}

export function updateTaskProgress(taskId, data) {
  return request({
    url: '/system/task/' + taskId + '/progress',
    method: 'put',
    data
  })
}

export function completeTask(taskId) {
  return request({
    url: '/system/task/' + taskId + '/complete',
    method: 'put'
  })
}

export function cancelTask(taskId) {
  return request({
    url: '/system/task/' + taskId + '/cancel',
    method: 'put'
  })
}

export function delTask(taskId) {
  return request({
    url: '/system/task/' + taskId,
    method: 'delete'
  })
}
