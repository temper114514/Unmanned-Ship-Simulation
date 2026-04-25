const DEFAULT_AMAP_CENTER = [121.499809, 31.236666]
const DEFAULT_PLUGINS = ['AMap.Scale', 'AMap.ToolBar']

let amapPromise

function stripQuotes(value) {
  return String(value || '').trim().replace(/^['"]|['"]$/g, '')
}

function parseCenter(value) {
  const raw = stripQuotes(value)
  if (!raw) {
    return DEFAULT_AMAP_CENTER.slice()
  }
  const parts = raw.split(',').map(item => Number(item.trim()))
  if (parts.length !== 2 || parts.some(item => Number.isNaN(item))) {
    return DEFAULT_AMAP_CENTER.slice()
  }
  return parts
}

export function getAmapConfig() {
  return {
    key: stripQuotes(process.env.VUE_APP_AMAP_KEY),
    securityJsCode: stripQuotes(process.env.VUE_APP_AMAP_SECURITY_CODE),
    center: parseCenter(process.env.VUE_APP_AMAP_CENTER)
  }
}

export function hasAmapConfig() {
  return !!getAmapConfig().key
}

export function loadAmap(extraPlugins = []) {
  const config = getAmapConfig()
  if (!config.key) {
    return Promise.reject(new Error('未配置高德地图 Key'))
  }
  if (window.AMap) {
    return Promise.resolve(window.AMap)
  }
  if (amapPromise) {
    return amapPromise
  }
  if (config.securityJsCode) {
    window._AMapSecurityConfig = Object.assign({}, window._AMapSecurityConfig, {
      securityJsCode: config.securityJsCode
    })
  }
  const plugins = Array.from(new Set([...DEFAULT_PLUGINS, ...extraPlugins].filter(Boolean)))
  const script = document.createElement('script')
  script.src = `https://webapi.amap.com/maps?v=2.0&key=${encodeURIComponent(config.key)}&plugin=${encodeURIComponent(plugins.join(','))}`
  script.async = true
  amapPromise = new Promise((resolve, reject) => {
    script.onload = () => {
      if (window.AMap) {
        resolve(window.AMap)
        return
      }
      reject(new Error('高德地图脚本加载完成，但 AMap 未初始化'))
    }
    script.onerror = () => {
      reject(new Error('高德地图脚本加载失败'))
    }
  })
  document.head.appendChild(script)
  return amapPromise
}
