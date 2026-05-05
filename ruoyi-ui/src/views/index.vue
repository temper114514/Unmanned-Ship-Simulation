<template>
  <div class="app-container patrol-page patrol-home" v-loading="loading">
    <section class="hero">
      <div class="hero-copy">
        <span class="eyebrow">UNMANNED SURFACE VESSEL SIMULATION</span>
        <h1>无人船虚拟仿真系统</h1>
        <p>
          以“设备管理、航线规划、任务模拟、结果归档”为主线，构建完整的教学演示闭环。
          首页聚焦关键指标、任务态势与最近结果，方便课堂展示和答辩讲解。
        </p>
        <div class="hero-actions">
          <el-button
            v-for="item in quickLinks"
            :key="item.path"
            :type="item.type"
            :plain="item.type !== 'primary'"
            @click="$router.push(item.path)"
          >
            {{ item.label }}
          </el-button>
        </div>
      </div>
      <div class="hero-metrics">
        <div class="metric-card metric-card-main">
          <span class="metric-label">当前可用设备</span>
          <div class="metric-value">{{ overview.availableDeviceCount }}</div>
          <span class="metric-desc">可直接用于创建巡防任务的正常设备数量</span>
        </div>
        <div class="metric-grid">
          <div v-for="card in summaryCards" :key="card.key" class="metric-card">
            <span class="metric-label">{{ card.label }}</span>
            <div class="metric-value">{{ card.value }}</div>
            <span class="metric-desc">{{ card.desc }}</span>
          </div>
        </div>
      </div>
    </section>

    <section class="insight-strip">
      <div v-for="item in insightCards" :key="item.key" class="insight-card" :class="`is-${item.key}`">
        <span class="insight-label">{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <p>{{ item.desc }}</p>
      </div>
    </section>

    <el-row :gutter="18" class="overview-row">
      <el-col :xs="24" :md="12">
        <div class="panel-card">
          <div class="panel-head">
            <div>
              <div class="panel-title">任务状态分布</div>
              <div class="panel-subtitle">模拟任务从待执行到归档的完整流程</div>
            </div>
          </div>
          <div v-for="item in taskStatusRows" :key="item.value" class="status-line">
            <div class="status-meta">
              <span class="status-name">{{ item.label }}</span>
              <span class="status-count">{{ item.count }}</span>
            </div>
            <el-progress :percentage="item.percent" :stroke-width="12" :color="statusColor(item.type)" />
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="panel-card">
          <div class="panel-head">
            <div>
              <div class="panel-title">设备运行态势</div>
              <div class="panel-subtitle">展示无人船当前可执行与维护状态</div>
            </div>
          </div>
          <div v-for="item in deviceStatusRows" :key="item.value" class="status-line">
            <div class="status-meta">
              <span class="status-name">{{ item.label }}</span>
              <span class="status-count">{{ item.count }}</span>
            </div>
            <el-progress :percentage="item.percent" :stroke-width="12" :color="statusColor(item.type)" />
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="18" class="overview-row">
      <el-col :xs="24" :lg="12">
        <div class="panel-card">
          <div class="panel-head">
            <div>
              <div class="panel-title">最近巡防任务</div>
              <div class="panel-subtitle">快速查看任务状态变化与执行进度</div>
            </div>
            <el-button size="mini" plain icon="el-icon-arrow-right" @click="$router.push('/patrol/task')">查看全部</el-button>
          </div>
          <el-table :data="overview.recentTasks || []" size="small">
            <el-table-column label="任务名称" prop="taskName" min-width="150" />
            <el-table-column label="设备" prop="deviceName" min-width="120" />
            <el-table-column label="状态" width="110">
              <template slot-scope="scope">
                <el-tag size="mini" :type="taskStatusMeta(scope.row.status).type">{{ taskStatusMeta(scope.row.status).label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="进度" width="160">
              <template slot-scope="scope">
                <el-progress :percentage="scope.row.progress || 0" :stroke-width="10" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="panel-card">
          <div class="panel-head">
            <div>
              <div class="panel-title">最近巡防结果</div>
              <div class="panel-subtitle">任务完成后自动生成的归档记录</div>
            </div>
            <el-button size="mini" plain icon="el-icon-arrow-right" @click="$router.push('/patrol/result')">查看全部</el-button>
          </div>
          <el-table :data="overview.recentResults || []" size="small">
            <el-table-column label="结果编号" prop="resultNo" min-width="160" />
            <el-table-column label="任务名称" prop="taskName" min-width="150" />
            <el-table-column label="执行人" prop="executorName" width="110" />
            <el-table-column label="完成时间" width="170">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.finishTime) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getOverview } from '@/api/patrol/overview'
import { DEVICE_STATUS_OPTIONS, TASK_STATUS_OPTIONS, findStatusMeta } from '@/utils/patrol'

export default {
  name: 'Index',
  data() {
    return {
      loading: false,
      overview: {
        deviceCount: 0,
        routeCount: 0,
        taskCount: 0,
        resultCount: 0,
        availableDeviceCount: 0,
        taskStatus: {},
        deviceStatus: {},
        recentTasks: [],
        recentResults: []
      }
    }
  },
  computed: {
    quickLinks() {
      return [
        { label: '设备管理', path: '/patrol/device', type: 'primary' },
        { label: '航线管理', path: '/patrol/route', type: 'success' },
        { label: '任务管理', path: '/patrol/task', type: 'warning' },
        { label: '结果管理', path: '/patrol/result', type: 'info' }
      ]
    },
    summaryCards() {
      return [
        { key: 'deviceCount', label: '设备总数', value: this.overview.deviceCount, desc: '覆盖所有在册无人船设备' },
        { key: 'routeCount', label: '航线总数', value: this.overview.routeCount, desc: '支持复用的巡防航线模板' },
        { key: 'taskCount', label: '任务总数', value: this.overview.taskCount, desc: '包含待执行、执行中与已完成任务' },
        { key: 'resultCount', label: '结果总数', value: this.overview.resultCount, desc: '已自动归档的巡防结果记录' }
      ]
    },
    insightCards() {
      return [
        {
          key: 'health',
          label: '综合健康度',
          value: `${this.healthScore}%`,
          desc: `可用率 ${this.deviceAvailableRate}% / 完成率 ${this.taskCompletedRate}%`
        },
        {
          key: 'running',
          label: '执行中任务',
          value: this.activeTaskCount,
          desc: this.activeTaskCount ? '建议优先关注执行进度和剩余时长' : '当前没有正在执行的巡防任务'
        },
        {
          key: 'archive',
          label: '最新归档',
          value: this.latestResultTime,
          desc: '最近一次巡防结果完成时间'
        }
      ]
    },
    activeTaskCount() {
      return Number((this.overview.taskStatus || {}).running || 0)
    },
    taskCompletedRate() {
      return this.calcPercent((this.overview.taskStatus || {}).completed, this.overview.taskCount)
    },
    deviceAvailableRate() {
      return this.calcPercent(this.overview.availableDeviceCount, this.overview.deviceCount)
    },
    healthScore() {
      if (!this.overview.deviceCount && !this.overview.taskCount) {
        return 0
      }
      return Math.round(this.deviceAvailableRate * 0.6 + this.taskCompletedRate * 0.4)
    },
    latestResultTime() {
      const latest = (this.overview.recentResults || [])[0]
      return latest && latest.finishTime ? this.parseTime(latest.finishTime, '{m}-{d} {h}:{i}') : '-'
    },
    taskStatusRows() {
      return TASK_STATUS_OPTIONS.map(item => ({
        ...item,
        count: Number((this.overview.taskStatus || {})[item.value] || 0),
        percent: this.calcPercent((this.overview.taskStatus || {})[item.value], this.overview.taskCount)
      }))
    },
    deviceStatusRows() {
      return DEVICE_STATUS_OPTIONS.map(item => ({
        ...item,
        count: Number((this.overview.deviceStatus || {})[item.value] || 0),
        percent: this.calcPercent((this.overview.deviceStatus || {})[item.value], this.overview.deviceCount)
      }))
    }
  },
  created() {
    this.loadOverview()
  },
  methods: {
    loadOverview() {
      this.loading = true
      getOverview().then(response => {
        this.overview = response.data || this.overview
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    calcPercent(count, total) {
      if (!total) {
        return 0
      }
      return Math.round((Number(count || 0) / total) * 100)
    },
    statusColor(type) {
      const colorMap = {
        success: '#2fa46f',
        warning: '#d68b00',
        danger: '#d9534f',
        info: '#6b7b8c',
        '': '#0b5394'
      }
      return colorMap[type]
    },
    taskStatusMeta(status) {
      return findStatusMeta(TASK_STATUS_OPTIONS, status)
    }
  }
}
</script>

<style scoped lang="scss">
.patrol-home {
  background:
    radial-gradient(circle at top right, rgba(18, 122, 184, 0.08), transparent 26%),
    radial-gradient(circle at left bottom, rgba(0, 168, 150, 0.08), transparent 24%);
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(420px, 0.85fr);
  gap: 20px;
  padding: 24px;
  border-radius: 8px;
  background: linear-gradient(135deg, #0d3b66, #0b5394 45%, #118ab2 100%);
  color: #fff;
}

.eyebrow {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  letter-spacing: 1.2px;
  font-size: 12px;
}

.hero h1 {
  margin: 18px 0 12px;
  font-size: 34px;
  line-height: 1.2;
}

.hero p {
  margin: 0;
  max-width: 640px;
  color: rgba(255, 255, 255, 0.86);
  line-height: 1.8;
}

.hero-actions {
  margin-top: 24px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.hero-metrics {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.metric-card {
  padding: 18px 20px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(10px);
}

.metric-card-main {
  background: rgba(255, 255, 255, 0.18);
}

.metric-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.78);
}

.metric-value {
  margin-top: 8px;
  font-size: 34px;
  font-weight: 700;
}

.metric-desc {
  display: block;
  margin-top: 8px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.6;
}

.overview-row {
  margin-top: 18px;
}

.insight-strip {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 16px;
}

.insight-card {
  padding: 16px 18px;
  border: 1px solid rgba(15, 35, 55, 0.08);
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 12px 28px rgba(15, 35, 55, 0.05);
}

.insight-card.is-health {
  border-top: 3px solid #0b8f8a;
}

.insight-card.is-running {
  border-top: 3px solid #d68b00;
}

.insight-card.is-archive {
  border-top: 3px solid #7b61ff;
}

.insight-label {
  display: block;
  color: #687b8f;
  font-size: 12px;
}

.insight-card strong {
  display: block;
  margin-top: 8px;
  color: #17324d;
  font-size: 26px;
  line-height: 1;
}

.insight-card p {
  margin: 8px 0 0;
  color: #6a7b8c;
  line-height: 1.6;
}

.panel-card {
  padding: 18px 20px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 18px 40px rgba(15, 35, 55, 0.06);
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #16324f;
}

.panel-subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: #6a7b8c;
}

.status-line + .status-line {
  margin-top: 16px;
}

.status-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #16324f;
}

.status-name {
  font-weight: 600;
}

.status-count {
  color: #6a7b8c;
}

@media (max-width: 1200px) {
  .hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .insight-strip {
    grid-template-columns: 1fr;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }

  .hero {
    padding: 18px;
  }

  .hero h1 {
    font-size: 28px;
  }
}
</style>
