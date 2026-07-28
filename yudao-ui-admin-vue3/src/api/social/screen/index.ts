import request from '@/config/axios'

export interface TrendPointVO {
  ts: number
  time: string
  value: number
}

export interface LiveTransactionVO {
  id: number
  storeId: number
  storeName: string
  city: string
  region: string
  service: string
  amount: number
  time: string
  ts: number
}

export interface ScreenDashboardVO {
  statDate: string
  region: string
  summary: {
    totalRevenue: number
    revenueTarget: number
    revenueRate: number
    videoCompletionRate: number
    videoTargetPerStore: number
    totalStores: number
    revenueQualifiedStores: number
    videoQualifiedStores: number
    revenueUnqualifiedCount: number
    videoUnqualifiedCount: number
    bothUnqualifiedCount: number
  }
  regionRanks: Array<{
    region: string
    revenue: number
    revenueTarget: number
    revenueRate: number
    videoCompletionRate: number
    storeCount: number
  }>
  warningStores: StoreItem[]
  storeList: StoreItem[]
  mapPoints: Array<{
    name: string
    city: string
    value: number
    lng: number
    lat: number
    videoQualified: boolean
    revenueQualified: boolean
    /** 近几秒内刚出单（用于地图脉冲高亮） */
    hot?: boolean
  }>
  /** 实时营收走势（约 3 秒一个点） */
  trend?: TrendPointVO[]
  /** 实时成交流水 */
  liveTransactions?: LiveTransactionVO[]
}

export interface StoreItem {
  id: number
  name: string
  city: string
  region: string
  revenue: number
  revenueTarget: number
  revenueRate: number
  revenueQualified: boolean
  videoPublished: number
  videoTarget: number
  videoGap: number
  videoCompletionRate: number
  videoQualified: boolean
  manager: string
}

import { buildMockDashboard } from '@/views/screen/headquarters/mockData'

const useMock = import.meta.env.VITE_APP_SCREEN_MOCK !== 'false'

export const getDashboard = async (params?: { region?: string; date?: string }): Promise<ScreenDashboardVO> => {
  if (useMock) {
    return buildMockDashboard(params?.region, params?.date)
  }
  try {
    return await request.get<ScreenDashboardVO>({ url: '/social/screen/dashboard', params })
  } catch {
    // 后端未就绪或无权限时，降级为演示数据
    return buildMockDashboard(params?.region, params?.date)
  }
}
