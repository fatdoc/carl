import type { EChartsOption } from 'echarts'

/** 科技蓝大屏图表主题 */
export const SCREEN_COLORS = {
  bg: '#0a1a3c',
  page: '#020814',
  primary: '#2b7cff',
  cyan: '#00e5ff',
  accent: '#23cdd8',
  gold: '#ffc860',
  text: '#dbe6f5',
  textMuted: '#7da2c9',
  ok: '#2fe3a6',
  warn: '#ffb04d',
  danger: '#ff5b6a',
  border: '#1a5cff'
}

/** 数字类展示统一字体（本机系统字体，免外网加载） */
export const SCREEN_NUM_FONT = "'DIN Alternate', 'Bahnschrift', 'Helvetica Neue', Arial, sans-serif"

export const axisStyle = {
  axisLabel: { color: SCREEN_COLORS.textMuted, fontSize: 11 },
  axisLine: { lineStyle: { color: 'rgba(43,124,255,0.35)' } },
  splitLine: { lineStyle: { color: 'rgba(43,124,255,0.14)' } }
}

export const baseGrid = {
  left: 48,
  right: 16,
  top: 36,
  bottom: 28,
  containLabel: true
}

export const tooltipAxis: EChartsOption['tooltip'] = {
  trigger: 'axis',
  backgroundColor: 'rgba(4, 18, 46, 0.92)',
  borderColor: 'rgba(43,124,255,0.65)',
  textStyle: { color: SCREEN_COLORS.text, fontSize: 12 },
  axisPointer: {
    lineStyle: { color: 'rgba(0,229,255,0.45)' },
    shadowStyle: { color: 'rgba(0,229,255,0.06)' }
  }
}
