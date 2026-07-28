<template>
  <span class="count-up">{{ display }}</span>
</template>

<script lang="ts" setup>
defineOptions({ name: 'ScreenCountUp' })

const props = withDefaults(
  defineProps<{
    value: number
    /** 小数位 */
    decimals?: number
    /** 千分位分隔 */
    separator?: boolean
    prefix?: string
    suffix?: string
    /** 滚动时长 ms */
    duration?: number
  }>(),
  {
    decimals: 0,
    separator: true,
    prefix: '',
    suffix: '',
    duration: 1200
  }
)

const current = ref(props.value)
let frame: number | null = null

const format = (v: number) => {
  const fixed = v.toFixed(props.decimals)
  if (!props.separator) return `${props.prefix}${fixed}${props.suffix}`
  const [int, dec] = fixed.split('.')
  const withSep = int.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  return `${props.prefix}${withSep}${dec ? '.' + dec : ''}${props.suffix}`
}

const display = computed(() => format(current.value))

const animateTo = (target: number) => {
  if (frame) cancelAnimationFrame(frame)
  const from = current.value
  const delta = target - from
  if (Math.abs(delta) < Math.pow(10, -props.decimals) / 2) {
    current.value = target
    return
  }
  const start = performance.now()
  const step = (now: number) => {
    const p = Math.min((now - start) / props.duration, 1)
    // easeOutCubic：数字滚动先快后慢，更有“跳表”质感
    const eased = 1 - Math.pow(1 - p, 3)
    current.value = from + delta * eased
    if (p < 1) {
      frame = requestAnimationFrame(step)
    } else {
      current.value = target
      frame = null
    }
  }
  frame = requestAnimationFrame(step)
}

watch(
  () => props.value,
  (v) => animateTo(v)
)

onBeforeUnmount(() => {
  if (frame) cancelAnimationFrame(frame)
})
</script>

<style scoped lang="scss">
.count-up {
  font-variant-numeric: tabular-nums;
  font-feature-settings: 'tnum';
}
</style>
