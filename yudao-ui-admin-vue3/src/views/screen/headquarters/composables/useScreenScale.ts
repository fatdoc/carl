import { ref, type CSSProperties } from 'vue'

/** 大屏铺满当前浏览器内容区，内部面板由 flex 布局自适配。 */
export function useScreenScale() {
  const scaleStyle = ref<CSSProperties>({
    position: 'absolute',
    inset: 0,
    width: '100%',
    height: '100%'
  })

  return { scaleStyle }
}
