import { ref } from 'vue'

const THEME_KEY = 'app-theme'      // 'auto' | 'light' | 'dark'
const themeMode = ref(localStorage.getItem(THEME_KEY) || 'auto')
const isDark = ref(false)

function isNightTime(): boolean {
  const hour = new Date().getHours()
  return hour >= 18 || hour < 6
}

function computeDark(): boolean {
  if (themeMode.value === 'dark') return true
  if (themeMode.value === 'light') return false
  // auto mode: check time
  return isNightTime()
}

function applyTheme() {
  const html = document.documentElement
  if (isDark.value) {
    html.classList.add('dark')
  } else {
    html.classList.remove('dark')
  }
}

function setTheme(mode: 'auto' | 'light' | 'dark') {
  themeMode.value = mode
  localStorage.setItem(THEME_KEY, mode)
  isDark.value = computeDark()
  applyTheme()
}

function currentLabel(): string {
  if (themeMode.value === 'auto') return isNightTime() ? '夜间' : '日间'
  return isDark.value ? '暗色' : '亮色'
}

function currentIcon(): string {
  return isDark.value ? 'Moon' : 'Sunny'
}

// Init
isDark.value = computeDark()
applyTheme()

// Check every minute for time change
setInterval(() => {
  if (themeMode.value === 'auto') {
    const nowDark = isNightTime()
    if (nowDark !== isDark.value) {
      isDark.value = nowDark
      applyTheme()
    }
  }
}, 60000)

export function useTheme() {
  return { isDark, themeMode, setTheme, currentLabel, currentIcon }
}
