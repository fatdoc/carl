import type { LiveTransactionVO, ScreenDashboardVO, TrendPointVO } from '@/api/social/screen'
import { formatDate } from '@/utils/formatTime'

const VIDEO_DAILY_TARGET = 3
/** 实时演播节奏：每 3 秒一个采样周期 */
const TICK_MS = 3000
const TREND_LEN = 40
const TX_LEN = 40
const HOT_WINDOW_MS = 9000

interface MockStore {
  id: number
  name: string
  city: string
  region: string
  revenue: number
  revenueTarget: number
  videoPublished: number
  lng: number
  lat: number
  manager: string
}

const BASE_STORES: MockStore[] = [
  { id: 1, name: '卡尔男士·上海徐汇店', city: '上海', region: '华东', revenue: 42800, revenueTarget: 50000, videoPublished: 2, lng: 121.44, lat: 31.19, manager: '张店长' },
  { id: 2, name: '卡尔男士·上海静安店', city: '上海', region: '华东', revenue: 51200, revenueTarget: 50000, videoPublished: 3, lng: 121.45, lat: 31.23, manager: '李店长' },
  { id: 3, name: '卡尔男士·杭州西湖店', city: '杭州', region: '华东', revenue: 38600, revenueTarget: 45000, videoPublished: 1, lng: 120.15, lat: 30.28, manager: '王店长' },
  { id: 4, name: '卡尔男士·南京新街口店', city: '南京', region: '华东', revenue: 46800, revenueTarget: 48000, videoPublished: 3, lng: 118.78, lat: 32.04, manager: '赵店长' },
  { id: 5, name: '卡尔男士·苏州工业园店', city: '苏州', region: '华东', revenue: 55200, revenueTarget: 52000, videoPublished: 3, lng: 120.72, lat: 31.32, manager: '陈店长' },
  { id: 6, name: '卡尔男士·北京朝阳店', city: '北京', region: '华北', revenue: 49800, revenueTarget: 55000, videoPublished: 2, lng: 116.46, lat: 39.92, manager: '刘店长' },
  { id: 7, name: '卡尔男士·北京海淀店', city: '北京', region: '华北', revenue: 61200, revenueTarget: 55000, videoPublished: 3, lng: 116.31, lat: 39.98, manager: '周店长' },
  { id: 8, name: '卡尔男士·天津滨江道店', city: '天津', region: '华北', revenue: 33400, revenueTarget: 42000, videoPublished: 0, lng: 117.2, lat: 39.13, manager: '孙店长' },
  { id: 9, name: '卡尔男士·广州天河店', city: '广州', region: '华南', revenue: 58900, revenueTarget: 56000, videoPublished: 3, lng: 113.33, lat: 23.13, manager: '黄店长' },
  { id: 10, name: '卡尔男士·深圳福田店', city: '深圳', region: '华南', revenue: 63500, revenueTarget: 60000, videoPublished: 2, lng: 114.05, lat: 22.54, manager: '吴店长' },
  { id: 11, name: '卡尔男士·深圳南山店', city: '深圳', region: '华南', revenue: 57100, revenueTarget: 60000, videoPublished: 3, lng: 113.93, lat: 22.53, manager: '郑店长' },
  { id: 12, name: '卡尔男士·成都春熙路店', city: '成都', region: '西南', revenue: 44600, revenueTarget: 48000, videoPublished: 1, lng: 104.08, lat: 30.66, manager: '何店长' },
  { id: 13, name: '卡尔男士·重庆解放碑店', city: '重庆', region: '西南', revenue: 41200, revenueTarget: 46000, videoPublished: 2, lng: 106.58, lat: 29.56, manager: '罗店长' },
  { id: 14, name: '卡尔男士·武汉江汉路店', city: '武汉', region: '华中', revenue: 39800, revenueTarget: 45000, videoPublished: 3, lng: 114.3, lat: 30.58, manager: '梁店长' },
  { id: 15, name: '卡尔男士·长沙五一广场店', city: '长沙', region: '华中', revenue: 36500, revenueTarget: 43000, videoPublished: 0, lng: 112.98, lat: 28.19, manager: '谢店长' },
  { id: 16, name: '卡尔男士·西安钟楼店', city: '西安', region: '西北', revenue: 35200, revenueTarget: 40000, videoPublished: 2, lng: 108.95, lat: 34.26, manager: '唐店长' },
  { id: 17, name: '卡尔男士·郑州二七店', city: '郑州', region: '华中', revenue: 31800, revenueTarget: 40000, videoPublished: 1, lng: 113.67, lat: 34.75, manager: '冯店长' },
  { id: 18, name: '卡尔男士·厦门思明店', city: '厦门', region: '华南', revenue: 47600, revenueTarget: 48000, videoPublished: 3, lng: 118.09, lat: 24.48, manager: '蔡店长' },
  { id: 19, name: '卡尔男士·青岛万象城店', city: '青岛', region: '华北', revenue: 44100, revenueTarget: 46000, videoPublished: 2, lng: 120.38, lat: 36.07, manager: '许店长' },
  { id: 20, name: '卡尔男士·合肥银泰店', city: '合肥', region: '华东', revenue: 32900, revenueTarget: 42000, videoPublished: 1, lng: 117.28, lat: 31.86, manager: '邓店长' }
]

const REGIONS = ['华东', '华南', '华北', '华中', '西南', '西北']

const SERVICES = [
  { name: '精剪造型', min: 88, max: 188 },
  { name: '男士烫发', min: 288, max: 588 },
  { name: '轻奢染发', min: 258, max: 688 },
  { name: '头皮护理', min: 168, max: 398 },
  { name: '剃须修容', min: 68, max: 158 },
  { name: '造型套餐', min: 198, max: 428 },
  { name: '会员充值', min: 500, max: 2000 }
]

const round = (v: number) => Math.round(v * 10) / 10
const rand = (min: number, max: number) => min + Math.random() * (max - min)
const pick = <T,>(arr: T[]): T => arr[Math.floor(Math.random() * arr.length)]

// ==================== 实时演播引擎（模块级状态，随时间自然演进） ====================

const liveStores: MockStore[] = BASE_STORES.map((s) => ({ ...s }))
const lastOrderAt = new Map<number, number>()
const transactions: LiveTransactionVO[] = []
const trendLog: Array<TrendPointVO & { regionValues: Record<string, number> }> = []
let txId = 1
let lastAdvanceAt = 0
let lastTrendAt = 0
let pendingTotal = 0
let pendingByRegion: Record<string, number> = {}

const totalTargetWeight = BASE_STORES.reduce((sum, s) => sum + s.revenueTarget, 0)

/** 按门店体量加权随机挑一家出单门店 */
const pickStoreWeighted = (): MockStore => {
  let r = Math.random() * totalTargetWeight
  for (const s of liveStores) {
    r -= s.revenueTarget
    if (r <= 0) return s
  }
  return liveStores[liveStores.length - 1]
}

const createOrder = (ts: number, affectState = true) => {
  const store = pickStoreWeighted()
  const svc = pick(SERVICES)
  let amount = Math.round(rand(svc.min, svc.max))
  if (svc.name === '会员充值') amount = Math.round(amount / 100) * 100
  if (affectState) {
    store.revenue += amount
    lastOrderAt.set(store.id, ts)
    pendingTotal += amount
    pendingByRegion[store.region] = (pendingByRegion[store.region] || 0) + amount
  }
  transactions.push({
    id: txId++,
    storeId: store.id,
    storeName: store.name,
    city: store.city,
    region: store.region,
    service: svc.name,
    amount,
    time: formatDate(new Date(ts), 'HH:mm:ss'),
    ts
  })
}

const pushTrendPoint = (ts: number) => {
  trendLog.push({
    ts,
    time: formatDate(new Date(ts), 'HH:mm:ss'),
    value: Math.round(pendingTotal),
    regionValues: { ...pendingByRegion }
  })
  pendingTotal = 0
  pendingByRegion = {}
  if (trendLog.length > TREND_LEN) trendLog.splice(0, trendLog.length - TREND_LEN)
  lastTrendAt = ts
}

/** 首屏预填历史走势与成交流水，避免图表空白（不计入门店营收） */
const seedHistory = (now: number) => {
  const regionStoreCount = new Map<string, number>()
  BASE_STORES.forEach((s) => regionStoreCount.set(s.region, (regionStoreCount.get(s.region) || 0) + 1))
  for (let i = TREND_LEN; i > 0; i--) {
    const ts = now - i * TICK_MS
    const regionValues: Record<string, number> = {}
    let total = 0
    REGIONS.forEach((r) => {
      const count = regionStoreCount.get(r) || 0
      const v = Math.random() < 0.22 ? 0 : Math.round(rand(60, 420) * count)
      regionValues[r] = v
      total += v
    })
    trendLog.push({ ts, time: formatDate(new Date(ts), 'HH:mm:ss'), value: total, regionValues })
  }
  for (let i = 0; i < 14; i++) {
    createOrder(now - Math.round(rand(2000, 90000)), false)
  }
  transactions.sort((a, b) => b.ts - a.ts)
  lastTrendAt = now
}

/** 根据真实流逝时间推进实时状态：出单、涨营收、发短视频 */
const advanceLive = () => {
  const now = Date.now()
  if (!lastAdvanceAt) {
    lastAdvanceAt = now
    seedHistory(now)
    return
  }
  let elapsed = now - lastAdvanceAt
  if (elapsed < 300) return
  // 页签休眠后回来最多补 10 个周期，避免数据暴涨
  elapsed = Math.min(elapsed, TICK_MS * 10)
  lastAdvanceAt = now

  // 期望订单量：全国约每个周期 1.8 单
  const expected = (elapsed / TICK_MS) * 1.8
  let orders = Math.floor(expected)
  if (Math.random() < expected - orders) orders += 1
  for (let i = 0; i < orders; i++) {
    createOrder(now - Math.round(Math.random() * elapsed))
  }
  transactions.sort((a, b) => b.ts - a.ts)
  if (transactions.length > TX_LEN) transactions.length = TX_LEN

  // 门店短视频进度缓慢推进，预警名单会随时间动态变化
  const steps = Math.max(1, Math.round(elapsed / TICK_MS))
  liveStores.forEach((s) => {
    for (let i = 0; i < steps; i++) {
      if (s.videoPublished < VIDEO_DAILY_TARGET && Math.random() < 0.006) s.videoPublished += 1
      else if (s.videoPublished >= VIDEO_DAILY_TARGET && s.videoPublished < 6 && Math.random() < 0.002) s.videoPublished += 1
    }
  })

  // 留 350ms 容差，避免轮询定时器轻微提前导致丢采样点
  if (now - lastTrendAt >= TICK_MS - 350) pushTrendPoint(now)
}

// ==================== 快照构建 ====================

const toStoreItem = (s: MockStore) => {
  const revenueRate = round((s.revenue * 100) / s.revenueTarget)
  const videoCompletionRate = round((s.videoPublished * 100) / VIDEO_DAILY_TARGET)
  const videoGap = Math.max(VIDEO_DAILY_TARGET - s.videoPublished, 0)
  return {
    id: s.id,
    name: s.name,
    city: s.city,
    region: s.region,
    revenue: s.revenue,
    revenueTarget: s.revenueTarget,
    revenueRate,
    revenueQualified: s.revenue >= s.revenueTarget,
    videoPublished: s.videoPublished,
    videoTarget: VIDEO_DAILY_TARGET,
    videoGap,
    videoCompletionRate,
    videoQualified: s.videoPublished >= VIDEO_DAILY_TARGET,
    manager: s.manager,
    lng: s.lng,
    lat: s.lat
  }
}

/** 演示用 Mock 大屏数据（实时演进），后续对接真实 SaaS / 社媒巡检接口 */
export const buildMockDashboard = (region = '全国', date?: string): ScreenDashboardVO => {
  advanceLive()
  const now = Date.now()
  const statDate = date || formatDate(new Date(), 'YYYY-MM-DD')
  const filterRegion = region || '全国'

  const stores = liveStores.filter((s) => filterRegion === '全国' || filterRegion === s.region).map(toStoreItem)

  const totalRevenue = stores.reduce((sum, s) => sum + s.revenue, 0)
  const revenueTarget = stores.reduce((sum, s) => sum + s.revenueTarget, 0)
  const revenueQualified = stores.filter((s) => s.revenueQualified).length
  const videoQualified = stores.filter((s) => s.videoQualified).length
  const bothUnqualified = stores.filter((s) => !s.revenueQualified && !s.videoQualified).length
  const videoCompletionRate = round(
    stores.reduce((sum, s) => sum + s.videoCompletionRate, 0) / (stores.length || 1)
  )

  const regionMap = new Map<string, MockStore[]>()
  liveStores.forEach((s) => {
    if (filterRegion !== '全国' && filterRegion !== s.region) return
    const list = regionMap.get(s.region) || []
    list.push(s)
    regionMap.set(s.region, list)
  })

  const regionRanks = Array.from(regionMap.entries())
    .map(([r, list]) => {
      const revenue = list.reduce((sum, s) => sum + s.revenue, 0)
      const target = list.reduce((sum, s) => sum + s.revenueTarget, 0)
      const videoRate = round(
        list.reduce((sum, s) => sum + (s.videoPublished * 100) / VIDEO_DAILY_TARGET, 0) / list.length
      )
      return {
        region: r,
        revenue,
        revenueTarget: target,
        revenueRate: round((revenue * 100) / target),
        videoCompletionRate: videoRate,
        storeCount: list.length
      }
    })
    .sort((a, b) => b.revenue - a.revenue)

  const warningStores = stores
    .filter((s) => !s.revenueQualified || !s.videoQualified)
    .sort((a, b) => {
      if (a.videoQualified !== b.videoQualified) return a.videoQualified ? 1 : -1
      if (a.revenueQualified !== b.revenueQualified) return a.revenueQualified ? 1 : -1
      return 0
    })

  const mapPoints = stores.map((s) => ({
    name: s.name,
    city: s.city,
    value: s.revenue,
    lng: s.lng,
    lat: s.lat,
    videoQualified: s.videoQualified,
    revenueQualified: s.revenueQualified,
    hot: (lastOrderAt.get(s.id) || 0) > now - HOT_WINDOW_MS
  }))

  const trend = trendLog.map((p) => ({
    ts: p.ts,
    time: p.time,
    value: filterRegion === '全国' ? p.value : p.regionValues[filterRegion] || 0
  }))

  const liveTransactions = transactions
    .filter((t) => filterRegion === '全国' || t.region === filterRegion)
    .slice(0, 24)

  return {
    statDate,
    region: filterRegion,
    summary: {
      totalRevenue,
      revenueTarget,
      revenueRate: round((totalRevenue * 100) / revenueTarget),
      videoCompletionRate,
      videoTargetPerStore: VIDEO_DAILY_TARGET,
      totalStores: stores.length,
      revenueQualifiedStores: revenueQualified,
      videoQualifiedStores: videoQualified,
      revenueUnqualifiedCount: stores.length - revenueQualified,
      videoUnqualifiedCount: stores.length - videoQualified,
      bothUnqualifiedCount: bothUnqualified
    },
    regionRanks,
    warningStores,
    storeList: stores,
    mapPoints,
    trend,
    liveTransactions
  }
}
