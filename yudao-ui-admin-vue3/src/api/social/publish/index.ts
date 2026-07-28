import request from '@/config/axios'

export interface SocialPublishTaskVO {
  id?: number
  accountId: number
  title: string
  description?: string
  tags?: string
  fileUrl: string
  scheduleTime?: Date
  status?: number
  errorMsg?: string
  createTime?: Date
}

export const createTask = (data: SocialPublishTaskVO) => {
  return request.post({ url: '/social/publish/create', data })
}

export const getTask = (id: number) => {
  return request.get({ url: '/social/publish/get?id=' + id })
}

export const getTaskPage = (params: any) => {
  return request.get({ url: '/social/publish/page', params })
}

export const syncTaskStatus = (id: number) => {
  return request.post({ url: '/social/publish/sync-status?id=' + id })
}
