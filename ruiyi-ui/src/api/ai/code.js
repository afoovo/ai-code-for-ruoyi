import request from '@/utils/request'

// 查询会话列表
export function listSession(query) {
  return request({
    url: '/ai/code/session/list',
    method: 'get',
    params: query
  })
}

// 获取当前用户的会话列表
export function getMySessions() {
  return request({
    url: '/ai/code/session/my',
    method: 'get'
  })
}

// 获取会话详情
export function getSession(sessionId) {
  return request({
    url: '/ai/code/session/' + sessionId,
    method: 'get'
  })
}

// 新建会话
export function addSession(data) {
  return request({
    url: '/ai/code/session',
    method: 'post',
    data: data
  })
}

// 更新会话
export function updateSession(data) {
  return request({
    url: '/ai/code/session',
    method: 'put',
    data: data
  })
}

// 删除会话
export function delSession(sessionIds) {
  return request({
    url: '/ai/code/session/' + sessionIds,
    method: 'delete'
  })
}

// 查询生成记录列表
export function listGeneration(query) {
  return request({
    url: '/ai/code/generation/list',
    method: 'get',
    params: query
  })
}

// 获取会话的生成记录
export function getGenerationBySessionId(sessionId) {
  return request({
    url: '/ai/code/generation/session/' + sessionId,
    method: 'get'
  })
}

// 获取生成记录详情
export function getGeneration(generationId) {
  return request({
    url: '/ai/code/generation/' + generationId,
    method: 'get'
  })
}

// 发送 AI 请求
export function chat(data) {
  return request({
    url: '/ai/code/chat',
    method: 'post',
    data: data,
    timeout: 300000 // AI生成需要较长时间，设置5分钟超时
  })
}

// 应用代码修改
export function applyCode(data) {
  return request({
    url: '/ai/code/apply',
    method: 'post',
    data: data
  })
}

// 分析代码缺陷
export function analyzeCode(data) {
  return request({
    url: '/ai/code/analyze',
    method: 'post',
    data: data,
    timeout: 300000 // AI分析需要较长时间，设置5分钟超时
  })
}

// 优化代码
export function optimizeCode(data) {
  return request({
    url: '/ai/code/optimize',
    method: 'post',
    data: data,
    timeout: 300000 // AI优化需要较长时间，设置5分钟超时
  })
}

// 获取 AI 配置
export function getConfig() {
  return request({
    url: '/ai/code/config',
    method: 'get'
  })
}