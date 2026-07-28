<template>
  <div class="screen-page">
    <div class="screen-scale-host">
      <div class="screen-index" :style="scaleStyle">
        <div class="screen-bg">
          <div class="bg-grid" />
          <div class="bg-aurora bg-aurora--1" />
          <div class="bg-aurora bg-aurora--2" />
          <div class="bg-scanline" />

          <div class="screen-body" v-loading="loading" element-loading-background="rgba(2,8,20,0.78)">
            <!-- 头部 -->
            <header class="title-wrap">
              <div class="title-filters">
                <el-select v-model="region" class="filter-select" size="small" @change="onFilterChange">
                  <el-option v-for="r in regions" :key="r" :label="r" :value="r" />
                </el-select>
                <el-date-picker
                  v-model="statDate"
                  type="date"
                  value-format="YYYY-MM-DD"
                  size="small"
                  class="filter-date"
                  placeholder="统计日期"
                  @change="onFilterChange"
                />
                <el-button class="filter-btn" size="small" @click="onFilterChange">刷新</el-button>
                <el-button class="filter-btn" size="small" @click="goBack">返回</el-button>
              </div>

              <div class="title-center">
                <span class="title-wing title-wing--left" />
                <div class="title-block">
                  <div class="title-main">卡尔男士 · 全国连锁门店运营大屏</div>
                  <div class="title-sub">KARL MEN'S · NATIONAL CHAIN OPERATIONS CENTER</div>
                </div>
                <span class="title-wing title-wing--right" />
              </div>

              <div class="title-timer">
                <div class="timer-clock">{{ timeText }}</div>
                <div class="timer-meta">
                  <span>{{ dateText }} {{ weekText }}</span>
                  <span class="timer-live"><i class="timer-live-dot" />数据实时更新中</span>
                </div>
              </div>
            </header>

            <!-- 三栏内容 -->
            <div class="contents">
              <!-- 左侧 -->
              <div class="content-left">
                <div class="panel-block panel-block--kpi">
                  <ItemWrap title="核心指标" subtitle="CORE METRICS">
                    <div class="kpi-grid">
                      <div class="kpi-item">
                        <div class="kpi-label">{{ revenueLabel }}</div>
                        <div class="kpi-value kpi-value--money">
                          <CountUp :value="summary?.totalRevenue || 0" prefix="¥" />
                        </div>
                        <div class="kpi-progress">
                          <i class="kpi-progress__bar" :style="{ width: revenueProgress + '%' }" />
                        </div>
                        <div class="kpi-sub">目标 ¥{{ formatMoney(summary?.revenueTarget) }}</div>
                      </div>

                      <div class="kpi-item">
                        <div class="kpi-label">营收达成率</div>
                        <div class="kpi-value" :class="revenueRateClass">
                          <CountUp :value="summary?.revenueRate || 0" :decimals="1" suffix="%" />
                        </div>
                        <div class="kpi-progress">
                          <i
                            class="kpi-progress__bar"
                            :class="{ 'kpi-progress__bar--ok': (summary?.revenueRate || 0) >= 100 }"
                            :style="{ width: Math.min(summary?.revenueRate || 0, 100) + '%' }"
                          />
                        </div>
                        <div class="kpi-sub">达标 {{ summary?.revenueQualifiedStores }}/{{ summary?.totalStores }} 家门店</div>
                      </div>

                      <div class="kpi-item">
                        <div class="kpi-label">短视频平均完成率</div>
                        <div class="kpi-value" :class="videoRateClass">
                          <CountUp :value="summary?.videoCompletionRate || 0" :decimals="1" suffix="%" />
                        </div>
                        <div class="kpi-progress">
                          <i
                            class="kpi-progress__bar kpi-progress__bar--gold"
                            :style="{ width: Math.min(summary?.videoCompletionRate || 0, 100) + '%' }"
                          />
                        </div>
                        <div class="kpi-sub">标准：每店每日 {{ summary?.videoTargetPerStore }} 条</div>
                      </div>

                      <div class="kpi-item">
                        <div class="kpi-label">未达标门店</div>
                        <div class="kpi-value kpi-value--warn">
                          <CountUp :value="summary?.bothUnqualifiedCount || 0" suffix=" 家" />
                        </div>
                        <div class="kpi-progress">
                          <i class="kpi-progress__bar kpi-progress__bar--danger" :style="{ width: unqualifiedProgress + '%' }" />
                        </div>
                        <div class="kpi-sub">营收 {{ summary?.revenueUnqualifiedCount }} · 视频 {{ summary?.videoUnqualifiedCount }}</div>
                      </div>
                    </div>
                  </ItemWrap>
                </div>

                <div class="panel-block">
                  <ItemWrap title="实时营收走势" subtitle="REVENUE FLOW" live>
                    <ScreenChart :options="trendOptions" />
                  </ItemWrap>
                </div>

                <div class="panel-block">
                  <ItemWrap title="区域业绩对比" subtitle="REGION RANKING">
                    <ScreenChart :options="regionBarOptions" />
                  </ItemWrap>
                </div>
              </div>

              <!-- 中间 -->
              <div class="content-center">
                <div class="panel-block panel-block--map">
                  <ItemWrap title="全国门店分布" subtitle="STORE NETWORK" live>
                    <ScreenChart :options="mapOptions" />
                  </ItemWrap>
                </div>

                <div class="panel-block panel-block--sm">
                  <ItemWrap title="门店达标明细" subtitle="STORE DETAILS">
                    <div class="store-list">
                      <div class="store-row store-row--head">
                        <span>门店</span>
                        <span>城市</span>
                        <span>区域</span>
                        <span>当日营收</span>
                        <span>达成</span>
                        <span>短视频</span>
                        <span>状态</span>
                      </div>
                      <AutoScroll class="store-list__body" :speed="18">
                        <div v-for="row in data?.storeList || []" :key="row.id" class="store-row">
                          <span class="store-row__name">{{ shortName(row.name) }}</span>
                          <span>{{ row.city }}</span>
                          <span>{{ row.region }}</span>
                          <span class="store-row__money"><CountUp :value="row.revenue" prefix="¥" /></span>
                          <span :class="row.revenueQualified ? 'ok' : 'bad'">{{ row.revenueRate }}%</span>
                          <span :class="row.videoQualified ? 'ok' : 'bad'">{{ row.videoPublished }}/{{ row.videoTarget }}</span>
                          <span>
                            <i class="status-badge" :class="row.revenueQualified && row.videoQualified ? 'status-badge--ok' : 'status-badge--bad'">
                              {{ row.revenueQualified && row.videoQualified ? '双达标' : '未达标' }}
                            </i>
                          </span>
                        </div>
                      </AutoScroll>
                    </div>
                  </ItemWrap>
                </div>
              </div>

              <!-- 右侧 -->
              <div class="content-right">
                <div class="panel-block panel-block--gauge">
                  <ItemWrap title="达标率概览" subtitle="TARGET PROGRESS">
                    <div class="gauge-wrap">
                      <ScreenChart :options="gaugeOptions" />
                      <div class="gauge-stats">
                        <span class="gauge-chip">营收达标 <b>{{ summary?.revenueQualifiedStores || 0 }}</b> 家</span>
                        <span class="gauge-chip gauge-chip--gold">视频达标 <b>{{ summary?.videoQualifiedStores || 0 }}</b> 家</span>
                      </div>
                    </div>
                  </ItemWrap>
                </div>

                <div class="panel-block panel-block--feed">
                  <ItemWrap title="实时成交播报" subtitle="LIVE ORDERS" live>
                    <TransitionGroup name="feed" tag="div" class="feed-list">
                      <div v-for="tx in liveFeed" :key="tx.id" class="feed-row">
                        <span class="feed-time">{{ tx.time }}</span>
                        <div class="feed-main">
                          <div class="feed-store">{{ shortName(tx.storeName) }}</div>
                          <div class="feed-service">{{ tx.city }} · {{ tx.service }}</div>
                        </div>
                        <span class="feed-amount">+¥{{ formatMoney(tx.amount) }}</span>
                      </div>
                    </TransitionGroup>
                  </ItemWrap>
                </div>

                <div class="panel-block panel-block--warn">
                  <ItemWrap title="预警专区 · 未达标门店" subtitle="ALERT ZONE">
                    <div class="warn-wrap">
                      <div class="boss-reminder" :class="{ 'boss-reminder--done': reminderSentAt }">
                        <div class="boss-reminder__copy">
                          <div class="boss-reminder__label">{{ reminderSentAt ? '提醒已同步' : '老板提醒' }}</div>
                          <div class="boss-reminder__main">{{ reminderSummaryText }}</div>
                        </div>
                        <button class="boss-reminder__btn" type="button" :disabled="!reminderTargetCount" @click="handleBossReminder">
                          {{ reminderSentAt ? '再次提醒' : '一键提醒' }}
                        </button>
                      </div>

                      <AutoScroll v-if="data?.warningStores?.length" class="warn-scroll" :speed="16">
                        <div v-for="(item, i) in data?.warningStores || []" :key="item.id" class="warn-row">
                          <span class="warn-index">{{ i + 1 }}</span>
                          <div class="warn-content">
                            <div class="warn-name">{{ item.name }}</div>
                            <div class="warn-meta">{{ item.city }} · {{ item.region }} · 店长 {{ item.manager }}</div>
                            <div class="warn-tags">
                              <span v-if="!item.revenueQualified" class="warn-tag warn-tag--danger">营收 {{ item.revenueRate }}%</span>
                              <span v-if="!item.videoQualified" class="warn-tag warn-tag--warn">短视频缺 {{ item.videoGap }} 条</span>
                              <span v-if="item.videoQualified" class="warn-tag warn-tag--ok">短视频已达标</span>
                              <span v-if="reminderSentAt" class="warn-tag warn-tag--remind">已提醒</span>
                            </div>
                          </div>
                        </div>
                      </AutoScroll>
                      <div v-else-if="!loading" class="warn-empty">暂无未达标门店</div>
                    </div>
                  </ItemWrap>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { EChartsOption } from 'echarts'
import china from '@/assets/map/json/china.json'
import echarts from '@/plugins/echarts'
import * as ScreenApi from '@/api/social/screen'
import type { ScreenDashboardVO } from '@/api/social/screen'
import { formatDate } from '@/utils/formatTime'
import ItemWrap from './components/ItemWrap.vue'
import ScreenChart from './components/ScreenChart.vue'
import CountUp from './components/CountUp.vue'
import AutoScroll from './components/AutoScroll.vue'
import { useScreenScale } from './composables/useScreenScale'
import { axisStyle, SCREEN_COLORS, SCREEN_NUM_FONT, tooltipAxis } from './styles/chartTheme'

defineOptions({ name: 'ScreenHeadquarters' })

echarts?.registerMap('china', china as any)

/** 实时轮询间隔（与 Mock 引擎节奏一致） */
const LIVE_POLL_MS = 3000
/** 总部坐标（上海） */
const HQ_POINT: [number, number] = [121.45, 31.22]
const WEEKS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

const router = useRouter()
const { scaleStyle } = useScreenScale()
const loading = ref(false)
const region = ref('全国')
const statDate = ref(formatDate(new Date(), 'YYYY-MM-DD'))
const data = ref<ScreenDashboardVO>()
const timeText = ref('')
const dateText = ref('')
const weekText = ref('')
const reminderSentAt = ref('')
const regions = ['全国', '华东', '华南', '华北', '华中', '西南', '西北']

let timer: ReturnType<typeof setInterval> | null = null
let refreshTimer: ReturnType<typeof setInterval> | null = null

const summary = computed(() => data.value?.summary)

const revenueLabel = computed(() =>
  region.value === '全国' ? '当日全国总营收' : `当日${region.value}总营收`
)

const revenueProgress = computed(() => Math.min(summary.value?.revenueRate || 0, 100))

const unqualifiedProgress = computed(() => {
  const total = summary.value?.totalStores || 0
  if (!total) return 0
  return Math.min(((summary.value?.bothUnqualifiedCount || 0) * 100) / total, 100)
})

const revenueRateClass = computed(() => {
  const rate = summary.value?.revenueRate || 0
  return rate >= 100 ? 'kpi-value--ok' : rate >= 80 ? '' : 'kpi-value--warn'
})

const videoRateClass = computed(() => {
  const rate = summary.value?.videoCompletionRate || 0
  return rate >= 100 ? 'kpi-value--ok' : rate >= 80 ? '' : 'kpi-value--warn'
})

const liveFeed = computed(() => (data.value?.liveTransactions || []).slice(0, 12))

const reminderTargetCount = computed(() => data.value?.warningStores?.length || 0)

const reminderSummaryText = computed(() => {
  if (!reminderTargetCount.value) return '当前没有需要提醒的门店'
  if (reminderSentAt.value) return `已提醒 ${reminderTargetCount.value} 家未达标门店 · ${reminderSentAt.value}`
  return `${reminderTargetCount.value} 家未达标门店待跟进`
})

const shortName = (name?: string) => (name || '').replace('卡尔男士·', '')

const formatMoney = (n?: number) => {
  if (!n) return '0'
  return n.toLocaleString('zh-CN')
}

// ==================== 图表配置 ====================

const leftAxisStyle = {
  ...axisStyle,
  axisLabel: {
    ...axisStyle.axisLabel,
    margin: 6,
    fontSize: 10,
    hideOverlap: true
  },
  axisTick: { show: false }
}

/** 实时营收走势：每 3 秒一个成交采样点 */
const trendOptions = computed<EChartsOption>(() => {
  const trend = data.value?.trend || []
  return {
    backgroundColor: 'transparent',
    tooltip: {
      ...tooltipAxis,
      formatter: (params: any) => {
        const p = Array.isArray(params) ? params[0] : params
        return `${p.axisValue}<br/>实时成交：<b style="color:${SCREEN_COLORS.cyan}">¥${formatMoney(p.value)}</b>`
      }
    },
    grid: { left: 8, right: 52, top: 22, bottom: 6, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trend.map((p) => p.time),
      ...leftAxisStyle,
      axisLabel: { ...leftAxisStyle.axisLabel, interval: Math.max(Math.floor(trend.length / 4), 1) }
    },
    yAxis: {
      type: 'value',
      splitNumber: 3,
      ...leftAxisStyle,
      axisLabel: { ...leftAxisStyle.axisLabel, formatter: (v: number) => (v >= 1000 ? `${(v / 1000).toFixed(1)}k` : `${v}`) }
    },
    series: [
      {
        name: '实时成交',
        type: 'line',
        smooth: 0.42,
        symbol: 'none',
        data: trend.map((p) => p.value),
        lineStyle: {
          width: 2,
          color: SCREEN_COLORS.cyan,
          shadowColor: 'rgba(0,229,255,0.55)',
          shadowBlur: 12
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(0,229,255,0.32)' },
              { offset: 1, color: 'rgba(0,229,255,0.02)' }
            ]
          }
        },
        endLabel: {
          show: true,
          formatter: (p: any) => `¥${p.value}`,
          color: SCREEN_COLORS.cyan,
          fontSize: 10,
          fontFamily: SCREEN_NUM_FONT,
          distance: 4
        },
        animationDurationUpdate: 600,
        animationEasingUpdate: 'linear'
      }
    ]
  }
})

/** 区域业绩：营收柱 + 短视频完成率折线（双轴） */
const regionBarOptions = computed<EChartsOption>(() => {
  const list = data.value?.regionRanks || []
  return {
    backgroundColor: 'transparent',
    tooltip: {
      ...tooltipAxis,
      formatter: (params: any) => {
        const arr = Array.isArray(params) ? params : [params]
        const name = arr[0]?.axisValue || ''
        const lines = arr.map((p: any) => {
          if (p.seriesName === '营收') return `${p.marker}营收：¥${formatMoney(p.value)}`
          return `${p.marker}短视频完成率：${p.value}%`
        })
        return [name, ...lines].join('<br/>')
      }
    },
    legend: {
      top: 0,
      right: 4,
      itemWidth: 10,
      itemHeight: 6,
      textStyle: { color: SCREEN_COLORS.textMuted, fontSize: 10 }
    },
    grid: { left: 8, right: 8, top: 26, bottom: 4, containLabel: true },
    xAxis: {
      type: 'category',
      data: list.map((i) => i.region),
      ...leftAxisStyle,
      axisLabel: { ...leftAxisStyle.axisLabel, interval: 0 }
    },
    yAxis: [
      {
        type: 'value',
        splitNumber: 4,
        ...leftAxisStyle,
        axisLabel: { ...leftAxisStyle.axisLabel, formatter: (v: number) => `${(v / 10000).toFixed(0)}万` }
      },
      {
        type: 'value',
        min: 0,
        max: 120,
        splitLine: { show: false },
        axisLabel: { ...leftAxisStyle.axisLabel, formatter: '{value}%' },
        axisLine: leftAxisStyle.axisLine
      }
    ],
    series: [
      {
        name: '营收',
        type: 'bar',
        barMaxWidth: 16,
        data: list.map((i) => i.revenue),
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          shadowColor: 'rgba(0,229,255,0.35)',
          shadowBlur: 6,
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#00e5ff' },
              { offset: 1, color: 'rgba(43,124,255,0.55)' }
            ]
          }
        },
        label: {
          show: true,
          position: 'top',
          fontSize: 9,
          fontFamily: SCREEN_NUM_FONT,
          color: SCREEN_COLORS.cyan,
          formatter: (p: any) => `${(p.value / 10000).toFixed(1)}万`
        },
        animationDurationUpdate: 700
      },
      {
        name: '短视频完成率',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        data: list.map((i) => i.videoCompletionRate),
        lineStyle: { width: 2, color: SCREEN_COLORS.gold, shadowColor: 'rgba(255,200,96,0.5)', shadowBlur: 8 },
        itemStyle: { color: SCREEN_COLORS.gold, borderColor: '#fff', borderWidth: 1 },
        animationDurationUpdate: 700
      }
    ]
  }
})

/** 全国门店分布：散点 + 热单脉冲 + 汇聚总部飞线 */
const mapOptions = computed<EChartsOption>(() => {
  const points = data.value?.mapPoints || []
  const hotPoints = points.filter((p) => p.hot)
  const alertPoints = points.filter((p) => (!p.videoQualified || !p.revenueQualified) && !p.hot)
  return {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(4, 18, 46, 0.92)',
      borderColor: 'rgba(43,124,255,0.65)',
      textStyle: { color: SCREEN_COLORS.text, fontSize: 12 },
      formatter: (params: any) => {
        const p = points.find((x) => x.name === params.name)
        if (!p) return params.name
        const hotTag = p.hot ? `<span style="color:${SCREEN_COLORS.gold}">● 刚刚成交</span><br/>` : ''
        return `${p.name}<br/>${hotTag}城市：${p.city}<br/>今日营收：¥${formatMoney(p.value)}<br/>短视频：${p.videoQualified ? '达标' : '未达标'}`
      }
    },
    geo: {
      map: 'china',
      roam: true,
      zoom: 1.25,
      itemStyle: {
        areaColor: '#081a40',
        borderColor: 'rgba(64,140,255,0.85)',
        borderWidth: 1,
        shadowColor: 'rgba(23,80,190,0.55)',
        shadowBlur: 16,
        shadowOffsetY: 8
      },
      emphasis: {
        itemStyle: { areaColor: '#12336e' },
        label: { color: '#fff' }
      },
      label: { show: false }
    },
    series: [
      {
        name: '门店',
        type: 'scatter',
        coordinateSystem: 'geo',
        zlevel: 2,
        data: points.map((p) => ({
          name: p.name,
          value: [p.lng, p.lat, p.value],
          itemStyle: {
            color: p.hot
              ? SCREEN_COLORS.gold
              : !p.videoQualified || !p.revenueQualified
                ? SCREEN_COLORS.danger
                : SCREEN_COLORS.ok,
            shadowBlur: 6,
            shadowColor: 'rgba(0,229,255,0.5)'
          },
          symbolSize: p.hot ? 13 : !p.videoQualified ? 11 : 8
        }))
      },
      {
        name: '刚刚成交',
        type: 'effectScatter',
        coordinateSystem: 'geo',
        zlevel: 3,
        data: hotPoints.map((p) => ({ name: p.name, value: [p.lng, p.lat, p.value] })),
        symbolSize: 12,
        showEffectOn: 'render',
        rippleEffect: { brushType: 'stroke', scale: 4.2, period: 3 },
        itemStyle: { color: SCREEN_COLORS.gold, shadowBlur: 12, shadowColor: SCREEN_COLORS.gold }
      },
      {
        name: '预警门店',
        type: 'effectScatter',
        coordinateSystem: 'geo',
        zlevel: 3,
        data: alertPoints.map((p) => ({ name: p.name, value: [p.lng, p.lat, p.value] })),
        symbolSize: 10,
        showEffectOn: 'render',
        rippleEffect: { brushType: 'stroke', scale: 3.2, period: 4 },
        itemStyle: { color: SCREEN_COLORS.danger, shadowBlur: 8, shadowColor: SCREEN_COLORS.danger }
      },
      {
        name: '总部',
        type: 'effectScatter',
        coordinateSystem: 'geo',
        zlevel: 3,
        data: [{ name: '卡尔男士总部', value: [...HQ_POINT, 0] }],
        symbol: 'pin',
        symbolSize: 26,
        rippleEffect: { brushType: 'stroke', scale: 3.4, period: 4.5 },
        label: {
          show: true,
          formatter: '总部',
          position: 'bottom',
          color: SCREEN_COLORS.gold,
          fontSize: 10,
          distance: 2
        },
        itemStyle: { color: SCREEN_COLORS.gold, shadowBlur: 14, shadowColor: 'rgba(255,200,96,0.8)' },
        tooltip: { formatter: '卡尔男士 · 全国运营总部' }
      },
      {
        name: '数据回传',
        type: 'lines',
        coordinateSystem: 'geo',
        zlevel: 2,
        effect: {
          show: true,
          period: 5,
          trailLength: 0.18,
          symbol: 'circle',
          symbolSize: 3,
          color: 'rgba(150,225,255,0.95)'
        },
        lineStyle: {
          color: SCREEN_COLORS.cyan,
          width: 1,
          opacity: 0.14,
          curveness: 0.28
        },
        data: points.map((p) => ({ coords: [[p.lng, p.lat], HQ_POINT] }))
      }
    ]
  }
})

/** 达标率概览：双环形进度 */
const buildRing = (
  value: number,
  name: string,
  center: [string, string],
  colors: [string, string]
): any => ({
  type: 'gauge',
  radius: '86%',
  center,
  startAngle: 90,
  endAngle: -270,
  min: 0,
  max: Math.max(120, Math.ceil(value / 20) * 20),
  pointer: { show: false },
  anchor: { show: false },
  progress: {
    show: true,
    width: 9,
    roundCap: true,
    itemStyle: {
      shadowColor: colors[0],
      shadowBlur: 10,
      color: {
        type: 'linear',
        x: 0,
        y: 0,
        x2: 1,
        y2: 1,
        colorStops: [
          { offset: 0, color: colors[0] },
          { offset: 1, color: colors[1] }
        ]
      }
    }
  },
  axisLine: { lineStyle: { width: 9, color: [[1, 'rgba(43,124,255,0.14)']] } },
  axisTick: { show: false },
  splitLine: { show: false },
  axisLabel: { show: false },
  title: { fontSize: 11, color: SCREEN_COLORS.textMuted, offsetCenter: [0, '30%'] },
  detail: {
    valueAnimation: true,
    formatter: (v: number) => `${Number(v).toFixed(1)}%`,
    color: '#fff',
    fontSize: 19,
    fontWeight: 700,
    fontFamily: SCREEN_NUM_FONT,
    offsetCenter: [0, '-10%']
  },
  data: [{ value, name }],
  animationDurationUpdate: 900,
  animationEasingUpdate: 'cubicOut'
})

const gaugeOptions = computed<EChartsOption>(() => {
  const revenueRate = summary.value?.revenueRate || 0
  const videoRate = summary.value?.videoCompletionRate || 0
  return {
    backgroundColor: 'transparent',
    series: [
      buildRing(revenueRate, '营收达成率', ['27%', '52%'], ['#00e5ff', '#2b7cff']),
      buildRing(videoRate, '视频完成率', ['73%', '52%'], ['#ffc860', '#ff8d4d'])
    ]
  }
})

// ==================== 数据加载与实时刷新 ====================

const loadData = async (showLoading = false) => {
  if (showLoading) loading.value = true
  try {
    data.value = await ScreenApi.getDashboard({ region: region.value, date: statDate.value })
  } catch (e) {
    console.warn('[Screen] 加载失败', e)
  } finally {
    if (showLoading) loading.value = false
  }
}

const onFilterChange = () => loadData(true)

const goBack = () => {
  if (window.opener) {
    window.close()
    return
  }
  router.push('/')
}

const handleBossReminder = () => {
  if (!reminderTargetCount.value) return
  reminderSentAt.value = formatDate(new Date(), 'HH:mm:ss')
}

const tick = () => {
  const now = new Date()
  timeText.value = formatDate(now, 'HH:mm:ss')
  dateText.value = formatDate(now, 'YYYY-MM-DD')
  weekText.value = WEEKS[now.getDay()]
}

onMounted(() => {
  document.documentElement.classList.add('kaer-screen-page')
  document.body.classList.add('kaer-screen-page')
  tick()
  timer = setInterval(tick, 1000)
  loadData(true)
  refreshTimer = setInterval(() => {
    if (!document.hidden) loadData()
  }, LIVE_POLL_MS)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (refreshTimer) clearInterval(refreshTimer)
  document.documentElement.classList.remove('kaer-screen-page')
  document.body.classList.remove('kaer-screen-page')
})
</script>

<style lang="scss">
html.kaer-screen-page,
body.kaer-screen-page {
  width: 100%;
  height: 100%;
  margin: 0;
  overflow: hidden;
}

body.kaer-screen-page #app {
  width: 100%;
  height: 100%;
  overflow: hidden;
}
</style>

<style lang="scss" scoped>
@import './styles/home.scss';
</style>
