import request from '@/config/axios'

export interface SocialAccountVO {
  id?: number
  name: string
  platform: string
  accountKey?: string
  status?: number
  cookiePath?: string
  remark?: string
  createTime?: Date
}

export const createAccount = (data: SocialAccountVO) => {
  return request.post({ url: '/social/account/create', data })
}

export const updateAccount = (data: SocialAccountVO) => {
  return request.put({ url: '/social/account/update', data })
}

export const deleteAccount = (id: number) => {
  return request.delete({ url: '/social/account/delete?id=' + id })
}

export const getAccount = (id: number) => {
  return request.get({ url: '/social/account/get?id=' + id })
}

export const getAccountPage = (params: any) => {
  return request.get({ url: '/social/account/page', params })
}

export const getAccountList = () => {
  return request.get({ url: '/social/account/list-all-simple' })
}

export const startLogin = (id: number) => {
  return request.post({ url: '/social/account/login?id=' + id })
}

export const getLoginStatus = (id: number, sessionId: string) => {
  return request.get({ url: '/social/account/login-status', params: { id, sessionId } })
}

export const checkAccount = (id: number) => {
  return request.post({ url: '/social/account/check?id=' + id })
}
