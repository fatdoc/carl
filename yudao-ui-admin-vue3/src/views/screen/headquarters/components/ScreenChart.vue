<template>
  <div ref="wrapRef" class="screen-chart">
    <div ref="chartRef" class="screen-chart__canvas" />
  </div>
</template>

<script lang="ts" setup>
import type { EChartsOption } from 'echarts'
import echarts from '@/plugins/echarts'
import { debounce } from 'lodash-es'

defineOptions({ name: 'ScreenChart' })

const props = withDefaults(
  defineProps<{
    options: EChartsOption
    /** true=整体替换（结构变化大时用）；false=增量合并，数据变化时平滑过渡动画 */
    replace?: boolean
  }>(),
  { replace: false }
)

const emit = defineEmits<{ (e: 'inited', chart: echarts.ECharts): void }>()

const wrapRef = ref<HTMLElement | null>(null)
const chartRef = ref<HTMLElement | null>(null)
let chart: echarts.ECharts | null = null
let observer: ResizeObserver | null = null
let renderFrame: number | null = null
let renderRetries = 0

const scheduleRender = () => {
  if (renderFrame) {
    cancelAnimationFrame(renderFrame)
  }
  renderFrame = requestAnimationFrame(() => {
    renderFrame = null
    render()
  })
}

const resize = debounce(() => {
  if (!chart) {
    scheduleRender()
    return
  }
  chart.resize()
}, 80)

const render = () => {
  if (!chartRef.value) return
  if (!chartRef.value.clientWidth || !chartRef.value.clientHeight) {
    if (renderRetries < 20) {
      renderRetries += 1
      scheduleRender()
    }
    return
  }
  renderRetries = 0
  let firstInit = false
  if (!chart) {
    chart = echarts.init(chartRef.value)
    firstInit = true
  }
  chart.setOption(props.options, { notMerge: props.replace || firstInit })
  if (firstInit) {
    chart.resize()
    emit('inited', chart)
  }
}

watch(
  () => props.options,
  () => scheduleRender(),
  { deep: true }
)

onMounted(() => {
  nextTick(scheduleRender)
  if (wrapRef.value) {
    observer = new ResizeObserver(() => resize())
    observer.observe(wrapRef.value)
  }
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  if (renderFrame) {
    cancelAnimationFrame(renderFrame)
  }
  observer?.disconnect()
  window.removeEventListener('resize', resize)
  chart?.dispose()
  chart = null
})

defineExpose({
  getChart: () => chart
})
</script>

<style scoped lang="scss">
.screen-chart {
  width: 100%;
  height: 100%;
  min-height: 0;
}

.screen-chart__canvas {
  width: 100%;
  height: 100%;
}
</style>
