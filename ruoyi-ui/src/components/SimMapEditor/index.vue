<template>
  <div class="sim-map-editor">
    <div class="sim-map-toolbar">
      <div class="toolbar-copy">
        <div class="toolbar-title">{{ readonly ? '航线预览' : '航线绘制区' }}</div>
        <div class="toolbar-desc">
          {{ readonly ? '用于回显巡防走向与当前执行进度' : toolbarDesc }}
        </div>
      </div>
      <div class="toolbar-side">
        <span class="mode-chip" :class="renderMode === 'amap' ? 'is-real' : 'is-sim'">{{ renderMode === 'amap' ? '高德地图' : '仿真模式' }}</span>
        <div v-if="!readonly" class="toolbar-actions">
          <el-button size="mini" plain @click="handleUndo" :disabled="!points.length">删除末点</el-button>
          <el-button size="mini" plain @click="handleClear" :disabled="!points.length">清空重绘</el-button>
        </div>
      </div>
    </div>

    <div v-if="renderMode === 'amap'" ref="amapStage" class="amap-stage" :style="{ height }">
      <div v-if="amapLoading" class="map-empty map-overlay">
        <i class="el-icon-loading"></i>
        <span>高德地图加载中...</span>
      </div>
      <div v-else-if="!points.length" class="map-empty map-overlay">
        <i class="el-icon-position"></i>
        <span>{{ readonly ? '当前没有可回显的航线点位' : '点击地图任意位置开始绘制航线' }}</span>
      </div>
    </div>

    <div
      v-else
      ref="stage"
      class="sim-map-stage"
      :class="{ 'is-readonly': readonly, 'is-dragging': draggingIndex !== null }"
      :style="{ height }"
      @click="handleStageClick"
    >
      <div class="map-grid"></div>
      <svg class="map-svg" viewBox="0 0 100 100" preserveAspectRatio="none">
        <polyline v-if="simPoints.length" :points="linePoints" />
      </svg>

      <div
        v-for="(point, index) in simPoints"
        :key="`${point.x}-${point.y}-${index}`"
        class="map-point"
        :class="{ 'is-active': index === activePointIndex, 'is-readonly': readonly }"
        :style="pointStyle(point)"
        @mousedown.stop.prevent="startDrag(index, $event)"
        @click.stop="setActivePoint(index)"
      >
        <span>{{ index + 1 }}</span>
      </div>

      <div v-if="markerPosition" class="map-marker" :style="pointStyle(markerPosition)">
        <i class="el-icon-position"></i>
      </div>

      <div class="map-hud">
        <span>{{ simPoints.length }} 个点位</span>
        <span v-if="progress !== null && progress !== undefined">进度 {{ progress }}%</span>
      </div>

      <div v-if="!simPoints.length" class="map-empty">
        <i class="el-icon-position"></i>
        <span>{{ readonly ? '当前没有可回显的航线点位' : '点击任意区域开始绘制航线' }}</span>
      </div>
    </div>

    <div v-if="modeNotice" class="map-mode-notice">
      <i class="el-icon-info"></i>
      <span>{{ modeNotice }}</span>
    </div>

    <div v-if="points.length" class="point-panel">
      <div class="point-panel-head">
        <div class="point-panel-title">{{ readonly ? '航线点位' : '点位编辑面板' }}</div>
        <div class="point-panel-desc">
          {{ renderMode === 'amap' ? '支持经纬度微调、顺序调整和拖拽编辑' : '支持仿真坐标微调、顺序调整和任意删点' }}
        </div>
      </div>
      <div
        v-for="(point, index) in points"
        :key="`row-${index}`"
        class="point-row"
        :class="{ 'is-active': index === activePointIndex }"
        @click="setActivePoint(index)"
      >
        <div class="point-row-main">
          <span class="point-badge">{{ point.label || `P${index + 1}` }}</span>
          <span class="point-coord">{{ formatPoint(point) }}</span>
        </div>
        <div v-if="!readonly" class="point-row-edit">
          <div class="point-axis">
            <span class="point-axis-label">{{ isGeo(point) ? '经度' : 'X' }}</span>
            <el-input-number
              size="mini"
              controls-position="right"
              :value="pointPrimaryValue(point)"
              :min="pointPrimaryRange(point).min"
              :max="pointPrimaryRange(point).max"
              :step="pointPrimaryStep(point)"
              @change="updatePointValue(index, pointPrimaryField(point), $event)"
            />
          </div>
          <div class="point-axis">
            <span class="point-axis-label">{{ isGeo(point) ? '纬度' : 'Y' }}</span>
            <el-input-number
              size="mini"
              controls-position="right"
              :value="pointSecondaryValue(point)"
              :min="pointSecondaryRange(point).min"
              :max="pointSecondaryRange(point).max"
              :step="pointSecondaryStep(point)"
              @change="updatePointValue(index, pointSecondaryField(point), $event)"
            />
          </div>
          <el-button size="mini" icon="el-icon-top" circle :disabled="index === 0" @click.stop="movePoint(index, -1)" />
          <el-button size="mini" icon="el-icon-bottom" circle :disabled="index === points.length - 1" @click.stop="movePoint(index, 1)" />
          <el-button size="mini" icon="el-icon-delete" circle @click.stop="removePoint(index)" />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getAmapConfig, hasAmapConfig, loadAmap } from '@/utils/amap'
import { getPointLabel, isGeoPoint, normalizeRoutePoints } from '@/utils/patrol'

const LEGACY_LNG_SPAN = 0.18
const LEGACY_LAT_SPAN = 0.12

export default {
  name: 'SimMapEditor',
  props: {
    value: {
      type: [Array, String],
      default: () => []
    },
    readonly: {
      type: Boolean,
      default: false
    },
    height: {
      type: String,
      default: '360px'
    },
    progress: {
      type: Number,
      default: null
    }
  },
  data() {
    return {
      AMap: null,
      amapReady: false,
      amapLoading: false,
      amapLoadError: '',
      map: null,
      mapCenter: getAmapConfig().center,
      polyline: null,
      markerList: [],
      progressMarker: null,
      activePointIndex: -1,
      draggingIndex: null,
      stageRect: null,
      suppressStageClick: false
    }
  },
  computed: {
    points() {
      return normalizeRoutePoints(this.value)
    },
    simPoints() {
      return this.points.map((point, index) => {
        if (this.isGeo(point)) {
          return Object.assign({}, this.geoToLegacyPoint(point), { label: getPointLabel(point, index) })
        }
        return point
      })
    },
    linePoints() {
      return this.simPoints.map(point => `${point.x},${point.y}`).join(' ')
    },
    renderMode() {
      return this.amapReady ? 'amap' : 'sim'
    },
    toolbarDesc() {
      if (this.renderMode === 'amap') {
        return '已接入高德地图，可点击地图添加点位、拖拽标记调整航线走向'
      }
      return '未配置高德 Key 时使用仿真编辑器，点击画布添加点位并手动调整'
    },
    modeNotice() {
      if (this.amapLoadError) {
        return `${this.amapLoadError}，当前已切换为仿真模式。`
      }
      if (!hasAmapConfig()) {
        return '尚未配置高德地图 Key，当前使用仿真模式；配置后会自动切换为真实地图。'
      }
      return ''
    },
    markerPosition() {
      if (this.progress === null || this.progress === undefined || !this.simPoints.length) {
        return null
      }
      if (this.simPoints.length === 1) {
        return this.simPoints[0]
      }
      const totalLength = this.simPoints.slice(1).reduce((sum, point, index) => {
        const prev = this.simPoints[index]
        return sum + this.distance(prev, point)
      }, 0)
      if (!totalLength) {
        return this.simPoints[0]
      }
      let target = totalLength * (Math.min(Math.max(this.progress, 0), 100) / 100)
      for (let index = 1; index < this.simPoints.length; index++) {
        const start = this.simPoints[index - 1]
        const end = this.simPoints[index]
        const segment = this.distance(start, end)
        if (target <= segment) {
          const ratio = segment === 0 ? 0 : target / segment
          return {
            x: start.x + (end.x - start.x) * ratio,
            y: start.y + (end.y - start.y) * ratio
          }
        }
        target -= segment
      }
      return this.simPoints[this.simPoints.length - 1]
    }
  },
  watch: {
    points: {
      handler(points) {
        if (!points.length) {
          this.activePointIndex = -1
        } else if (this.activePointIndex < 0 || this.activePointIndex >= points.length) {
          this.activePointIndex = points.length - 1
        }
        if (this.renderMode === 'amap') {
          this.$nextTick(() => {
            this.renderAmapOverlays(true)
          })
        }
      },
      immediate: true
    },
    progress() {
      if (this.renderMode === 'amap') {
        this.renderAmapOverlays(false)
      }
    }
  },
  mounted() {
    this.enableAmap()
  },
  beforeDestroy() {
    this.stopDrag()
    if (this.map) {
      this.map.off('click', this.handleAmapClick)
      this.map.destroy()
      this.map = null
    }
  },
  methods: {
    isGeo(point) {
      return isGeoPoint(point)
    },
    enableAmap() {
      if (!hasAmapConfig()) {
        return
      }
      this.amapLoading = true
      loadAmap().then(AMap => {
        this.AMap = AMap
        this.amapReady = true
        this.amapLoadError = ''
        this.$nextTick(() => {
          this.initAmap()
        })
      }).catch(error => {
        this.amapLoadError = error && error.message ? error.message : '高德地图初始化失败'
        this.amapReady = false
      }).finally(() => {
        this.amapLoading = false
      })
    },
    initAmap() {
      if (!this.AMap || !this.$refs.amapStage) {
        return
      }
      if (!this.map) {
        this.map = new this.AMap.Map(this.$refs.amapStage, {
          zoom: this.points.length ? 12 : 11,
          center: this.getMapCenter(),
          resizeEnable: true
        })
        this.map.addControl(new this.AMap.Scale())
        this.map.addControl(new this.AMap.ToolBar())
        this.map.on('click', this.handleAmapClick)
      }
      this.map.resize()
      this.renderAmapOverlays(true)
    },
    renderAmapOverlays(fitView) {
      if (!this.map || !this.AMap) {
        return
      }
      const overlays = []
      if (this.polyline) {
        overlays.push(this.polyline)
      }
      if (this.markerList.length) {
        overlays.push(...this.markerList)
      }
      if (this.progressMarker) {
        overlays.push(this.progressMarker)
      }
      if (overlays.length) {
        this.map.remove(overlays)
      }
      this.polyline = null
      this.markerList = []
      this.progressMarker = null

      const geoPoints = this.getGeoPoints()
      if (!geoPoints.length) {
        this.map.setCenter(this.mapCenter)
        return
      }

      const path = geoPoints.map(point => [point.lng, point.lat])
      this.polyline = new this.AMap.Polyline({
        path,
        strokeColor: '#ffd166',
        strokeWeight: 6,
        strokeOpacity: 0.95,
        lineJoin: 'round',
        lineCap: 'round'
      })
      this.markerList = geoPoints.map((point, index) => {
        const marker = new this.AMap.Marker({
          position: [point.lng, point.lat],
          draggable: !this.readonly,
          offset: new this.AMap.Pixel(-16, -16),
          content: this.buildPointMarkerContent(index)
        })
        marker.on('click', () => {
          this.setActivePoint(index)
        })
        if (!this.readonly) {
          marker.on('dragend', event => {
            this.updateGeoPointFromMap(index, event)
          })
        }
        return marker
      })

      const overlaysToAdd = [this.polyline].concat(this.markerList)
      const progressPosition = this.getProgressLngLat(geoPoints)
      if (progressPosition) {
        this.progressMarker = new this.AMap.Marker({
          position: progressPosition,
          offset: new this.AMap.Pixel(-18, -18),
          content: this.buildProgressMarkerContent()
        })
        overlaysToAdd.push(this.progressMarker)
      }
      this.map.add(overlaysToAdd)

      if (fitView) {
        if (path.length === 1) {
          this.map.setCenter(path[0])
          this.map.setZoom(14)
        } else {
          this.map.setFitView(overlaysToAdd)
        }
      }
    },
    handleAmapClick(event) {
      if (this.readonly || !event || !event.lnglat) {
        return
      }
      const lng = typeof event.lnglat.getLng === 'function' ? event.lnglat.getLng() : event.lnglat.lng
      const lat = typeof event.lnglat.getLat === 'function' ? event.lnglat.getLat() : event.lnglat.lat
      const points = this.getGeoPoints()
      points.push({
        lng: this.roundGeo(lng),
        lat: this.roundGeo(lat),
        label: getPointLabel({}, points.length)
      })
      this.emitPoints(points, points.length - 1)
    },
    updateGeoPointFromMap(index, event) {
      if (!event || !event.lnglat) {
        return
      }
      const lng = typeof event.lnglat.getLng === 'function' ? event.lnglat.getLng() : event.lnglat.lng
      const lat = typeof event.lnglat.getLat === 'function' ? event.lnglat.getLat() : event.lnglat.lat
      const points = this.getGeoPoints()
      points[index] = Object.assign({}, points[index], {
        lng: this.roundGeo(lng),
        lat: this.roundGeo(lat)
      })
      this.emitPoints(points, index)
    },
    getMapCenter() {
      const points = this.getGeoPoints()
      if (points.length) {
        return [points[0].lng, points[0].lat]
      }
      return this.mapCenter
    },
    getGeoPoints() {
      return this.points.map((point, index) => {
        if (this.isGeo(point)) {
          return {
            lng: this.roundGeo(point.lng),
            lat: this.roundGeo(point.lat),
            label: getPointLabel(point, index)
          }
        }
        return this.legacyToGeoPoint(point, index)
      })
    },
    legacyToGeoPoint(point, index) {
      return {
        lng: this.roundGeo(this.mapCenter[0] - LEGACY_LNG_SPAN / 2 + (Number(point.x) / 100) * LEGACY_LNG_SPAN),
        lat: this.roundGeo(this.mapCenter[1] + LEGACY_LAT_SPAN / 2 - (Number(point.y) / 100) * LEGACY_LAT_SPAN),
        label: getPointLabel(point, index)
      }
    },
    geoToLegacyPoint(point) {
      const x = ((Number(point.lng) - (this.mapCenter[0] - LEGACY_LNG_SPAN / 2)) / LEGACY_LNG_SPAN) * 100
      const y = (((this.mapCenter[1] + LEGACY_LAT_SPAN / 2) - Number(point.lat)) / LEGACY_LAT_SPAN) * 100
      return {
        x: this.clampPercent(x),
        y: this.clampPercent(y)
      }
    },
    getProgressLngLat(points) {
      if (this.progress === null || this.progress === undefined || !points.length) {
        return null
      }
      if (points.length === 1) {
        return [points[0].lng, points[0].lat]
      }
      const totalLength = points.slice(1).reduce((sum, point, index) => {
        return sum + this.distanceGeo(points[index], point)
      }, 0)
      if (!totalLength) {
        return [points[0].lng, points[0].lat]
      }
      let target = totalLength * (Math.min(Math.max(this.progress, 0), 100) / 100)
      for (let index = 1; index < points.length; index++) {
        const start = points[index - 1]
        const end = points[index]
        const segment = this.distanceGeo(start, end)
        if (target <= segment) {
          const ratio = segment === 0 ? 0 : target / segment
          return [
            start.lng + (end.lng - start.lng) * ratio,
            start.lat + (end.lat - start.lat) * ratio
          ]
        }
        target -= segment
      }
      const last = points[points.length - 1]
      return [last.lng, last.lat]
    },
    buildPointMarkerContent(index) {
      const activeClass = index === this.activePointIndex ? ' is-active' : ''
      return `<div class="amap-route-point${activeClass}">${index + 1}</div>`
    },
    buildProgressMarkerContent() {
      return '<div class="amap-progress-marker"><i class="el-icon-position"></i></div>'
    },
    handleStageClick(event) {
      if (this.readonly) {
        return
      }
      if (this.suppressStageClick) {
        this.suppressStageClick = false
        return
      }
      const rect = event.currentTarget.getBoundingClientRect()
      const x = this.clampPercent(((event.clientX - rect.left) / rect.width) * 100)
      const y = this.clampPercent(((event.clientY - rect.top) / rect.height) * 100)
      const points = this.points.slice()
      if (points.length && this.isGeo(points[0])) {
        points.push({
          lng: this.legacyToGeoPoint({ x, y }, points.length).lng,
          lat: this.legacyToGeoPoint({ x, y }, points.length).lat,
          label: getPointLabel({}, points.length)
        })
      } else {
        points.push({
          x,
          y,
          label: getPointLabel({}, points.length)
        })
      }
      this.emitPoints(points, points.length - 1)
    },
    handleUndo() {
      if (!this.points.length) {
        return
      }
      this.emitPoints(this.points.slice(0, -1))
    },
    handleClear() {
      this.emitPoints([])
    },
    setActivePoint(index) {
      this.activePointIndex = index
      if (this.renderMode === 'amap') {
        this.renderAmapOverlays(false)
      }
    },
    startDrag(index, event) {
      if (this.readonly || event.button !== 0) {
        return
      }
      this.activePointIndex = index
      this.draggingIndex = index
      this.stageRect = this.$refs.stage.getBoundingClientRect()
      window.addEventListener('mousemove', this.handleDragMove)
      window.addEventListener('mouseup', this.stopDrag)
    },
    handleDragMove(event) {
      if (this.draggingIndex === null || !this.stageRect) {
        return
      }
      this.suppressStageClick = true
      const x = this.clampPercent(((event.clientX - this.stageRect.left) / this.stageRect.width) * 100)
      const y = this.clampPercent(((event.clientY - this.stageRect.top) / this.stageRect.height) * 100)
      this.updateStagePoint(this.draggingIndex, x, y)
    },
    stopDrag() {
      this.draggingIndex = null
      this.stageRect = null
      window.removeEventListener('mousemove', this.handleDragMove)
      window.removeEventListener('mouseup', this.stopDrag)
    },
    updateStagePoint(index, x, y) {
      const points = this.points.slice()
      if (points[index] && this.isGeo(points[index])) {
        const geoPoint = this.legacyToGeoPoint({ x, y }, index)
        points[index] = Object.assign({}, points[index], {
          lng: geoPoint.lng,
          lat: geoPoint.lat
        })
      } else {
        points[index] = Object.assign({}, points[index], {
          x,
          y
        })
      }
      this.emitPoints(points, index)
    },
    removePoint(index) {
      const points = this.points.slice()
      points.splice(index, 1)
      this.emitPoints(points, Math.min(index, points.length - 1))
    },
    movePoint(index, offset) {
      const targetIndex = index + offset
      if (targetIndex < 0 || targetIndex >= this.points.length) {
        return
      }
      const points = this.points.slice()
      const point = points[index]
      points.splice(index, 1)
      points.splice(targetIndex, 0, point)
      this.emitPoints(points, targetIndex)
    },
    updatePointValue(index, field, value) {
      if (value === null || value === undefined || Number.isNaN(Number(value))) {
        return
      }
      const points = this.points.slice()
      const point = Object.assign({}, points[index])
      if (field === 'lng' || field === 'lat') {
        point[field] = this.roundGeo(value)
      } else {
        point[field] = this.clampPercent(value)
      }
      points[index] = point
      this.emitPoints(points, index)
    },
    emitPoints(points, nextActiveIndex) {
      const normalized = normalizeRoutePoints(points)
      this.activePointIndex = normalized.length ? Math.max(0, Math.min(nextActiveIndex == null ? this.activePointIndex : nextActiveIndex, normalized.length - 1)) : -1
      this.$emit('input', normalized)
      this.$emit('change', normalized)
    },
    pointStyle(point) {
      return {
        left: `${point.x}%`,
        top: `${point.y}%`
      }
    },
    pointPrimaryField(point) {
      return this.isGeo(point) ? 'lng' : 'x'
    },
    pointSecondaryField(point) {
      return this.isGeo(point) ? 'lat' : 'y'
    },
    pointPrimaryValue(point) {
      return this.isGeo(point) ? Number(point.lng) : Number(point.x)
    },
    pointSecondaryValue(point) {
      return this.isGeo(point) ? Number(point.lat) : Number(point.y)
    },
    pointPrimaryRange(point) {
      return this.isGeo(point) ? { min: -180, max: 180 } : { min: 0, max: 100 }
    },
    pointSecondaryRange(point) {
      return this.isGeo(point) ? { min: -90, max: 90 } : { min: 0, max: 100 }
    },
    pointPrimaryStep(point) {
      return this.isGeo(point) ? 0.0001 : 0.5
    },
    pointSecondaryStep(point) {
      return this.isGeo(point) ? 0.0001 : 0.5
    },
    formatPoint(point) {
      if (this.isGeo(point)) {
        return `${Number(point.lng).toFixed(6)}, ${Number(point.lat).toFixed(6)}`
      }
      return `${Number(point.x).toFixed(1)}, ${Number(point.y).toFixed(1)}`
    },
    clampPercent(value) {
      const safeValue = Math.max(6, Math.min(94, Number(value)))
      return Math.round(safeValue * 10) / 10
    },
    roundGeo(value) {
      return Number(Number(value).toFixed(6))
    },
    distance(start, end) {
      const dx = end.x - start.x
      const dy = end.y - start.y
      return Math.sqrt(dx * dx + dy * dy)
    },
    distanceGeo(start, end) {
      const dx = end.lng - start.lng
      const dy = end.lat - start.lat
      return Math.sqrt(dx * dx + dy * dy)
    }
  }
}
</script>

<style scoped lang="scss">
.sim-map-editor {
  border: 1px solid rgba(15, 35, 55, 0.08);
  border-radius: 20px;
  background: #fff;
  overflow: hidden;
}

.sim-map-toolbar {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
  padding: 16px 18px;
  border-bottom: 1px solid rgba(15, 35, 55, 0.08);
  background: linear-gradient(90deg, rgba(11, 83, 148, 0.06), rgba(22, 160, 133, 0.06));
}

.toolbar-title {
  font-size: 15px;
  font-weight: 700;
  color: #16324f;
}

.toolbar-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #5b6b7a;
}

.toolbar-side {
  display: flex;
  gap: 12px;
  align-items: center;
}

.mode-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 78px;
  padding: 6px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.mode-chip.is-real {
  background: rgba(11, 83, 148, 0.14);
  color: #0b5394;
}

.mode-chip.is-sim {
  background: rgba(230, 162, 60, 0.16);
  color: #9a5b00;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
}

.amap-stage,
.sim-map-stage {
  position: relative;
  overflow: hidden;
}

.amap-stage {
  background: #d9ecfa;
}

.sim-map-stage {
  background:
    radial-gradient(circle at 15% 15%, rgba(255, 255, 255, 0.45), transparent 18%),
    radial-gradient(circle at 75% 20%, rgba(255, 255, 255, 0.22), transparent 22%),
    linear-gradient(180deg, #8dd7ff 0%, #4aa8df 38%, #1d6d9f 100%);
  cursor: crosshair;
}

.sim-map-stage.is-readonly {
  cursor: default;
}

.sim-map-stage.is-dragging {
  cursor: grabbing;
}

.sim-map-stage::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 30% 75%, rgba(255, 255, 255, 0.15), transparent 16%),
    radial-gradient(circle at 70% 68%, rgba(255, 255, 255, 0.12), transparent 18%);
  pointer-events: none;
}

.map-grid,
.map-svg {
  position: absolute;
  inset: 0;
}

.map-grid {
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.14) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.14) 1px, transparent 1px);
  background-size: 40px 40px;
}

.map-svg polyline {
  fill: none;
  stroke: #ffd166;
  stroke-width: 0.9;
  stroke-linecap: round;
  stroke-linejoin: round;
  filter: drop-shadow(0 0 8px rgba(255, 209, 102, 0.45));
}

.map-point,
.map-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.map-point {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #fff;
  color: #0b5394;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 10px 24px rgba(8, 46, 76, 0.18);
  cursor: grab;
  transition: transform 0.18s ease, box-shadow 0.18s ease, background 0.18s ease, color 0.18s ease;
}

.map-point.is-readonly {
  cursor: default;
}

.map-point.is-active {
  background: #0b5394;
  color: #fff;
  box-shadow: 0 14px 28px rgba(11, 83, 148, 0.3);
  transform: translate(-50%, -50%) scale(1.08);
}

.map-marker {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: #102a43;
  color: #fff;
  box-shadow: 0 12px 28px rgba(16, 42, 67, 0.28);
  transition: left 0.6s ease, top 0.6s ease, box-shadow 0.18s ease;
}

.map-marker i {
  font-size: 18px;
}

.map-hud {
  position: absolute;
  right: 16px;
  top: 16px;
  z-index: 2;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.map-hud span {
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(7, 30, 49, 0.55);
  color: #fff;
  font-size: 12px;
}

.map-empty {
  position: absolute;
  inset: 0;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.88);
  pointer-events: none;
}

.map-overlay {
  background: linear-gradient(180deg, rgba(7, 30, 49, 0.04), rgba(7, 30, 49, 0.16));
}

.map-overlay i {
  color: #0b5394;
}

.map-empty i {
  font-size: 28px;
}

.map-mode-notice {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 10px 16px;
  font-size: 12px;
  color: #7a5a00;
  background: rgba(230, 162, 60, 0.12);
  border-top: 1px solid rgba(230, 162, 60, 0.18);
}

.point-panel {
  padding: 16px 18px 18px;
  background: linear-gradient(180deg, #fbfdff, #f4f8fc);
}

.point-panel-head {
  margin-bottom: 12px;
}

.point-panel-title {
  font-size: 14px;
  font-weight: 700;
  color: #16324f;
}

.point-panel-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #6b7b8c;
}

.point-row + .point-row {
  margin-top: 10px;
}

.point-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  padding: 10px 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(15, 35, 55, 0.08);
  transition: border-color 0.18s ease, box-shadow 0.18s ease, transform 0.18s ease;
}

.point-row.is-active {
  border-color: rgba(11, 83, 148, 0.28);
  box-shadow: 0 10px 24px rgba(11, 83, 148, 0.08);
  transform: translateY(-1px);
}

.point-row-main {
  display: flex;
  gap: 10px;
  align-items: center;
  min-width: 0;
}

.point-badge {
  padding: 5px 10px;
  border-radius: 999px;
  background: #e8f2fb;
  color: #0b5394;
  font-size: 12px;
  font-weight: 700;
}

.point-coord {
  color: #4f6478;
  font-size: 12px;
}

.point-row-edit {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.point-axis {
  display: flex;
  gap: 6px;
  align-items: center;
}

.point-axis-label {
  min-width: 28px;
  font-size: 12px;
  color: #5c6f82;
}

.point-row-edit ::v-deep .el-input-number--mini {
  width: 122px;
}

::v-deep .amap-route-point {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #ffffff;
  color: #0b5394;
  font-size: 13px;
  font-weight: 700;
  box-shadow: 0 10px 24px rgba(8, 46, 76, 0.2);
  border: 2px solid rgba(11, 83, 148, 0.12);
}

::v-deep .amap-route-point.is-active {
  background: #0b5394;
  color: #fff;
  border-color: rgba(255, 255, 255, 0.4);
}

::v-deep .amap-progress-marker {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #102a43;
  color: #fff;
  font-size: 18px;
  box-shadow: 0 12px 28px rgba(16, 42, 67, 0.28);
}

@media (max-width: 768px) {
  .sim-map-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-side {
    width: 100%;
    flex-wrap: wrap;
  }

  .toolbar-actions {
    width: 100%;
  }

  .point-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
