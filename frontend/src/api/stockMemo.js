import axios from 'axios'
import { Message } from 'element-ui'

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.response.use(
  res => {
    const body = res.data
    if (body && typeof body.code !== 'undefined' && body.code !== 0) {
      Message.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  err => {
    const msg = err.response && err.response.data && err.response.data.message
      ? err.response.data.message
      : err.message || '网络错误'
    Message.error(msg)
    return Promise.reject(err)
  }
)

export function listByMonth(year, month) {
  return http.get('/memos', { params: { year, month } })
}

export function listByDate(date) {
  return http.get('/memos/by-date', { params: { date } })
}

export function createMemo(payload) {
  return http.post('/memos', payload)
}

export function updateMemo(id, payload) {
  return http.put(`/memos/${id}`, payload)
}

export function deleteMemo(id) {
  return http.delete(`/memos/${id}`)
}
