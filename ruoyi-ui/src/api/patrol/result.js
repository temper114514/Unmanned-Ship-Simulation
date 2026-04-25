import request from '@/utils/request'

export function listResult(query) {
  return request({
    url: '/system/result/list',
    method: 'get',
    params: query
  })
}

export function getResult(resultId) {
  return request({
    url: '/system/result/' + resultId,
    method: 'get'
  })
}

export function updateResult(data) {
  return request({
    url: '/system/result',
    method: 'put',
    data
  })
}

export function delResult(resultId) {
  return request({
    url: '/system/result/' + resultId,
    method: 'delete'
  })
}

export function aiScanResult(resultId, file) {
  const data = new FormData()
  if (file) {
    data.append('file', file, file.name)
  }
  return request({
    url: '/system/result/' + resultId + '/ai-scan',
    method: 'post',
    data,
    headers: { repeatSubmit: false },
    transformRequest: [(data) => data],
    timeout: 120000
  })
}
