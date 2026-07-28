<template>
  <div ref="hostRef" class="auto-scroll" @mouseenter="pause" @mouseleave="resume">
    <div ref="innerRef" class="auto-scroll__inner">
      <div ref="copyRef" class="auto-scroll__copy">
        <slot />
      </div>
      <!-- 内容超高时复制一份实现无缝循环（独立容器避免 key 冲突） -->
      <div v-if="looping" class="auto-scroll__copy" aria-hidden="true">
        <slot />
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
defineOptions({ name: 'ScreenAutoScroll' })

const props = withDefaults(
  defineProps<{
    /** 滚动速度 px/s */
    speed?: number
    /** 启动前停留 ms */
    delay?: number
  }>(),
  { speed: 22, delay: 2400 }
)

const hostRef = ref<HTMLElement | null>(null)
const innerRef = ref<HTMLElement | null>(null)
const copyRef = ref<HTMLElement | null>(null)
const looping = ref(false)
let frame: number | null = null
let paused = false
let offset = 0
let lastTs = 0
let cycle = 0
let measureCountdown = 0
let startTimer: ReturnType<typeof setTimeout> | null = null

const measure = () => {
  const host = hostRef.value
  const copy = copyRef.value
  if (!host || !copy) {
    cycle = 0
    return
  }
  const h = copy.offsetHeight
  looping.value = h > host.clientHeight + 4
  cycle = looping.value ? h : 0
}

const tick = (ts: number) => {
  frame = requestAnimationFrame(tick)
  // 每 ~30 帧重测一次高度，避免频繁读取布局
  if (measureCountdown <= 0) {
    measure()
    measureCountdown = 30
  }
  measureCountdown -= 1

  if (!cycle || paused) {
    lastTs = ts
    if (!cycle) {
      offset = 0
      if (innerRef.value) innerRef.value.style.transform = ''
    }
    return
  }
  if (!lastTs) lastTs = ts
  const dt = Math.min(ts - lastTs, 64)
  lastTs = ts
  offset += (props.speed * dt) / 1000
  if (offset >= cycle) offset -= cycle
  if (innerRef.value) {
    innerRef.value.style.transform = `translateY(${-offset}px)`
  }
}

const pause = () => {
  paused = true
}
const resume = () => {
  paused = false
}

onMounted(() => {
  nextTick(() => measure())
  startTimer = setTimeout(() => {
    frame = requestAnimationFrame(tick)
  }, props.delay)
})

onBeforeUnmount(() => {
  if (frame) cancelAnimationFrame(frame)
  if (startTimer) clearTimeout(startTimer)
})
</script>

<style scoped lang="scss">
.auto-scroll {
  height: 100%;
  overflow: hidden;
}

.auto-scroll__inner {
  will-change: transform;
}
</style>
