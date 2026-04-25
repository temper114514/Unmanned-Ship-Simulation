import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/system/overview',
    method: 'get'
  })
}
