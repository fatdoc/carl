<template>
  <div class="item-wrap">
    <span class="item-wrap__corner item-wrap__corner--tl" />
    <span class="item-wrap__corner item-wrap__corner--tr" />
    <span class="item-wrap__corner item-wrap__corner--bl" />
    <span class="item-wrap__corner item-wrap__corner--br" />

    <div v-if="title" class="item-wrap__title">
      <span class="item-wrap__badge">
        <i class="item-wrap__badge-core" />
      </span>
      <span class="item-wrap__text">{{ title }}</span>
      <span v-if="subtitle" class="item-wrap__sub">{{ subtitle }}</span>
      <span class="item-wrap__line" />
      <span v-if="live" class="item-wrap__live">
        <i class="item-wrap__live-dot" />
        LIVE
      </span>
      <slot name="extra" />
    </div>

    <div class="item-wrap__body" :class="{ 'item-wrap__body--no-title': !title }">
      <slot />
    </div>
  </div>
</template>

<script lang="ts" setup>
defineOptions({ name: 'ScreenItemWrap' })

defineProps<{
  title?: string
  /** 英文副标题，增强科技感 */
  subtitle?: string
  /** 显示 LIVE 实时角标 */
  live?: boolean
}>()
</script>

<style scoped lang="scss">
$item-title-height: 40px;
$cyan: #00e5ff;
$primary: #2b7cff;

.item-wrap {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
  background:
    linear-gradient(160deg, rgb(28 74 168 / 20%) 0%, rgb(6 18 48 / 55%) 42%, rgb(4 12 34 / 62%) 100%);
  border: 1px solid rgb(58 128 235 / 30%);
  border-radius: 6px;
  box-shadow:
    inset 0 0 32px rgb(31 96 224 / 10%),
    inset 0 1px 0 rgb(120 190 255 / 14%),
    0 8px 26px rgb(0 4 16 / 45%);
  backdrop-filter: blur(3px);
}

/* 四角高亮包角 */
.item-wrap__corner {
  position: absolute;
  z-index: 3;
  width: 14px;
  height: 14px;
  pointer-events: none;
  border: 2px solid $cyan;
  filter: drop-shadow(0 0 4px rgb(0 229 255 / 65%));

  &--tl {
    top: -1px;
    left: -1px;
    border-right: 0;
    border-bottom: 0;
    border-top-left-radius: 6px;
  }

  &--tr {
    top: -1px;
    right: -1px;
    border-bottom: 0;
    border-left: 0;
    border-top-right-radius: 6px;
  }

  &--bl {
    bottom: -1px;
    left: -1px;
    border-top: 0;
    border-right: 0;
    border-bottom-left-radius: 6px;
  }

  &--br {
    right: -1px;
    bottom: -1px;
    border-top: 0;
    border-left: 0;
    border-bottom-right-radius: 6px;
  }
}

.item-wrap__title {
  position: relative;
  display: flex;
  flex-shrink: 0;
  gap: 10px;
  align-items: center;
  height: $item-title-height;
  padding: 0 14px;
  overflow: hidden;
  background: linear-gradient(90deg, rgb(43 124 255 / 22%) 0%, rgb(43 124 255 / 6%) 55%, transparent 100%);
  border-bottom: 1px solid rgb(58 128 235 / 25%);

  /* 标题栏流动扫光 */
  &::after {
    position: absolute;
    top: 0;
    left: -30%;
    width: 30%;
    height: 100%;
    content: '';
    background: linear-gradient(100deg, transparent 0%, rgb(120 220 255 / 14%) 50%, transparent 100%);
    animation: item-sheen 5.2s ease-in-out infinite;
  }
}

@keyframes item-sheen {
  0% {
    left: -32%;
  }

  58% {
    left: 105%;
  }

  100% {
    left: 105%;
  }
}

.item-wrap__badge {
  position: relative;
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  width: 14px;
  height: 14px;
  border: 1px solid rgb(0 229 255 / 55%);
  border-radius: 3px;
  transform: rotate(45deg);
}

.item-wrap__badge-core {
  width: 6px;
  height: 6px;
  background: linear-gradient(135deg, $cyan, $primary);
  border-radius: 1px;
  box-shadow: 0 0 8px rgb(0 229 255 / 90%);
  animation: badge-breath 2.6s ease-in-out infinite;
}

@keyframes badge-breath {
  0%,
  100% {
    opacity: 1;
    transform: scale(1);
  }

  50% {
    opacity: 0.55;
    transform: scale(0.72);
  }
}

.item-wrap__text {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  white-space: nowrap;
  background: linear-gradient(180deg, #fff 20%, #9fd8ff 62%, #55a8ff 100%);
  background-clip: text;
  -webkit-text-fill-color: transparent;
  filter: drop-shadow(0 0 10px rgb(43 124 255 / 35%));
}

.item-wrap__sub {
  overflow: hidden;
  font-size: 10px;
  letter-spacing: 1.6px;
  color: rgb(125 162 201 / 75%);
  text-overflow: ellipsis;
  text-transform: uppercase;
  white-space: nowrap;
}

.item-wrap__line {
  position: relative;
  flex: 1;
  height: 1px;
  min-width: 12px;
  background: linear-gradient(90deg, rgb(0 229 255 / 45%), rgb(43 124 255 / 8%));

  &::after {
    position: absolute;
    top: -2px;
    right: 0;
    width: 5px;
    height: 5px;
    content: '';
    background: $cyan;
    border-radius: 50%;
    box-shadow: 0 0 6px rgb(0 229 255 / 90%);
    animation: badge-breath 2.6s ease-in-out infinite;
  }
}

.item-wrap__live {
  display: inline-flex;
  flex-shrink: 0;
  gap: 5px;
  align-items: center;
  padding: 1px 8px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.5px;
  color: #7cffd4;
  background: rgb(47 227 166 / 10%);
  border: 1px solid rgb(47 227 166 / 40%);
  border-radius: 10px;
}

.item-wrap__live-dot {
  width: 6px;
  height: 6px;
  background: #2fe3a6;
  border-radius: 50%;
  box-shadow: 0 0 6px rgb(47 227 166 / 90%);
  animation: live-blink 1.1s ease-in-out infinite;
}

@keyframes live-blink {
  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.25;
  }
}

.item-wrap__body {
  position: relative;
  z-index: 1;
  flex: 1;
  min-height: 0;
  padding: 8px 14px 12px;

  &--no-title {
    padding-top: 12px;
  }
}
</style>
