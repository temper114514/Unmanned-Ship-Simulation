<template>
  <div class="app-container patrol-page">
    <div class="patrol-page-head">
      <div>
        <span class="patrol-page-kicker">结果归档</span>
        <h2>巡防结果管理</h2>
        <p>查看任务完成后的巡防结果、航线回放、文字记录和 YOLO 识别结果，方便课堂演示和后续复盘。</p>
      </div>
      <div class="patrol-head-metrics">
        <div class="patrol-mini-stat">
          <span>结果总数</span>
          <strong>{{ total }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>当前页识别</span>
          <strong>{{ aiReadyCount }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>平均时长</span>
          <strong>{{ avgPatrolDuration }}</strong>
        </div>
      </div>
    </div>

    <div v-show="showSearch" class="patrol-filter-card">
      <el-form ref="queryForm" :model="queryParams" :inline="true" size="small" label-width="84px">
        <el-form-item label="结果编号" prop="resultNo">
          <el-input v-model="queryParams.resultNo" placeholder="请输入结果编号" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="执行人" prop="executorName">
          <el-input v-model="queryParams.executorName" placeholder="请输入执行人" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="完成时间">
          <el-date-picker
            v-model="dateRange"
            style="width: 240px"
            value-format="yyyy-MM-dd HH:mm:ss"
            type="daterange"
            range-separator="-"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            :default-time="['00:00:00', '23:59:59']"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="patrol-toolbar">
      <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:result:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['system:result:export']">导出</el-button>
      </el-col>
      </el-row>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </div>

    <div class="patrol-list-card">
      <el-table v-loading="loading" :data="resultList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="结果编号" prop="resultNo" min-width="170" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-button type="text" class="result-link" @click="handleDetail(scope.row, false)" v-hasPermi="['system:result:query']">
              {{ scope.row.resultNo }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="任务名称" prop="taskName" min-width="180" show-overflow-tooltip />
        <el-table-column label="无人船设备" prop="deviceName" min-width="140" show-overflow-tooltip />
        <el-table-column label="巡防航线" prop="routeName" min-width="160" show-overflow-tooltip />
        <el-table-column label="巡防时长" prop="patrolDuration" align="center" width="110">
          <template slot-scope="scope">
            <span>{{ scope.row.patrolDuration }} 分钟</span>
          </template>
        </el-table-column>
        <el-table-column label="完成时间" align="center" width="170">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.finishTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="执行人" prop="executorName" align="center" width="110" />
        <el-table-column label="巡防概述" prop="patrolSummary" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" align="center" width="280" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row, false)" v-hasPermi="['system:result:query']">详情</el-button>
            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleDetail(scope.row, true)" v-hasPermi="['system:result:edit']">编辑</el-button>
            <el-button size="mini" type="text" icon="el-icon-picture-outline" @click="handleOpenAiScan(scope.row)" v-hasPermi="['system:result:edit']">AI识别</el-button>
            <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['system:result:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="detailTitle" :visible.sync="detailOpen" width="1180px" append-to-body top="5vh">
      <el-row :gutter="18">
        <el-col :span="15">
          <sim-map-editor :value="detailData.routePointsJson" :readonly="true" height="360px" />
            <div class="ai-panel">
              <div class="panel-header">
                <div>
                  <div class="panel-title">YOLO识别结果</div>
                  <div class="panel-desc">未选择图片时将按任务/航线从本地图片库随机抽取一张进行识别。</div>
                </div>
                <div class="panel-actions" v-if="detailData.resultId" v-hasPermi="['system:result:edit']">
                  <el-upload
                    action="#"
                    accept="image/*"
                    :auto-upload="false"
                    :show-file-list="false"
                    :on-change="handleAiFileChange"
                  >
                    <el-button size="mini" plain icon="el-icon-upload2">选择图片</el-button>
                  </el-upload>
                  <el-button size="mini" type="primary" plain icon="el-icon-aim" :loading="aiScanning" @click="handleAiScan(detailData)">YOLO识别</el-button>
                </div>
              </div>
              <div class="ai-stage">
                <img class="ai-scene-image" :src="aiSceneImage" alt="巡防结果场景图" />
                <div class="ai-scene-meta">
                  <span>{{ detailData.deviceName || '无人船设备' }}</span>
                  <span>{{ detailData.routeName || '巡防航线' }}</span>
                </div>
                <div v-if="aiBoxes.length" class="ai-scene">
                  <div
                    v-for="(box, index) in aiBoxes"
                  :key="index"
                  class="ai-box"
                  :style="aiBoxStyle(box)"
                >
                  <span>{{ box.label }} {{ Math.round((box.score || 0) * 100) }}%</span>
                </div>
              </div>
              <div v-else class="ai-empty">
                <i class="el-icon-picture-outline"></i>
                <span>当前暂无 AI 识别结果，点击“YOLO识别”将从本地图片库抽取图片识别。</span>
              </div>
            </div>
            <div v-if="aiBoxes.length" class="ai-result-list">
              <div v-for="(box, index) in aiBoxes" :key="`result-${index}`" class="ai-result-item">
                <span class="ai-dot" :style="{ backgroundColor: box.color || '#67c23a' }"></span>
                <span class="ai-result-label">{{ box.label || '目标' }}</span>
                <span class="ai-result-score">{{ Math.round((box.score || 0) * 100) }}%</span>
              </div>
            </div>
          </div>
        </el-col>

        <el-col :span="9">
          <div class="result-detail-panel">
            <div class="detail-title">结果信息</div>
            <el-descriptions :column="1" border class="meta-box">
              <el-descriptions-item label="结果编号">{{ detailData.resultNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="完成时间">{{ parseTime(detailData.finishTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="巡防时长">{{ formatDuration(detailData.patrolDuration) }}</el-descriptions-item>
              <el-descriptions-item label="执行人">{{ detailData.executorName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="最后修改">{{ parseTime(detailData.updateTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="修改人">{{ detailData.updateBy || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="detail-title detail-section-title">关联任务</div>
            <el-descriptions :column="1" border class="meta-box">
              <el-descriptions-item label="任务名称">{{ detailData.taskName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="任务ID">{{ detailData.taskId || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="detail-title detail-section-title">关联设备</div>
            <el-descriptions :column="1" border class="meta-box">
              <el-descriptions-item label="设备名称">{{ detailData.deviceName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="设备编号">{{ detailData.deviceCode || '-' }}</el-descriptions-item>
              <el-descriptions-item label="设备型号">{{ detailData.deviceModel || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="detail-title detail-section-title">关联航线</div>
            <el-descriptions :column="1" border class="meta-box">
              <el-descriptions-item label="航线名称">{{ detailData.routeName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="航线ID">{{ detailData.routeId || '-' }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <el-form ref="detailForm" :model="detailData" :rules="rules" label-width="90px" class="edit-form">
            <el-form-item label="巡防概述" prop="patrolSummary">
              <el-input v-model="detailData.patrolSummary" type="textarea" :rows="4" :disabled="!editMode" maxlength="1000" show-word-limit placeholder="请输入巡防概述" />
            </el-form-item>
            <el-form-item label="发现情况" prop="findings">
              <el-input v-model="detailData.findings" type="textarea" :rows="4" :disabled="!editMode" maxlength="2000" show-word-limit placeholder="请输入发现情况" />
            </el-form-item>
            <el-form-item label="处理情况" prop="actionsTaken">
              <el-input v-model="detailData.actionsTaken" type="textarea" :rows="4" :disabled="!editMode" maxlength="2000" show-word-limit placeholder="请输入处理情况" />
            </el-form-item>
            <el-form-item label="备注信息" prop="remark">
              <el-input v-model="detailData.remark" type="textarea" :rows="3" :disabled="!editMode" maxlength="500" show-word-limit placeholder="请输入备注信息" />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
      <div slot="footer" class="dialog-footer">
        <el-button v-if="editMode" type="primary" @click="submitDetail">保 存</el-button>
        <el-button @click="detailOpen = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import SimMapEditor from '@/components/SimMapEditor'
import { aiScanResult, delResult, getResult, listResult, updateResult } from '@/api/patrol/result'
import { safeJsonParse } from '@/utils/patrol'

export default {
  name: 'PatrolResult',
  components: { SimMapEditor },
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      resultList: [],
      ids: [],
      selectedResults: [],
      multiple: true,
      dateRange: [],
      detailOpen: false,
      editMode: false,
      detailTitle: '结果详情',
      detailData: {},
      aiImageFile: null,
      aiImagePreviewUrl: '',
      aiScanning: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        resultNo: undefined,
        taskName: undefined,
        deviceName: undefined,
        executorName: undefined
      },
      rules: {
        patrolSummary: [{ required: true, message: '巡防概述不能为空', trigger: 'blur' }]
      }
    }
  },
  computed: {
    aiReadyCount() {
      return this.resultList.filter(item => this.isLocalYoloResult(item)).length
    },
    avgPatrolDuration() {
      if (!this.resultList.length) {
        return 0
      }
      const totalDuration = this.resultList.reduce((sum, item) => sum + Number(item.patrolDuration || 0), 0)
      return Math.round(totalDuration / this.resultList.length)
    },
    aiData() {
      return safeJsonParse(this.detailData.aiRecognitionJson, {})
    },
    aiBoxes() {
      if (this.aiImageFile) {
        return []
      }
      return this.aiData.boxes || []
    },
    aiSceneImage() {
      if (this.aiImagePreviewUrl) {
        return this.aiImagePreviewUrl
      }
      if (this.aiData.imageUrl) {
        return this.normalizeResourceUrl(this.aiData.imageUrl)
      }
      const fallbackBoxes = this.aiBoxes.length ? this.aiBoxes : [{ label: '正常水面', color: '#67c23a', score: 0.98 }]
      const title = this.escapeSvgText(this.detailData.taskName || '无人船巡防结果图像')
      const device = this.escapeSvgText(this.detailData.deviceName || '无人船设备')
      const route = this.escapeSvgText(this.detailData.routeName || '巡防航线')
      const summary = this.escapeSvgText((this.detailData.findings || this.detailData.patrolSummary || '本次巡防任务正常完成，无异常情况').slice(0, 30))
      const badges = this.buildSceneBadges(fallbackBoxes)
      const svg = `
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 960 540">
          <defs>
            <linearGradient id="sky" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stop-color="#dff4ff" />
              <stop offset="100%" stop-color="#8ccdf4" />
            </linearGradient>
            <linearGradient id="sea" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stop-color="#5eaedb" />
              <stop offset="55%" stop-color="#2b7fb1" />
              <stop offset="100%" stop-color="#1a547e" />
            </linearGradient>
            <linearGradient id="panel" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="rgba(10,35,58,0.82)" />
              <stop offset="100%" stop-color="rgba(11,83,148,0.72)" />
            </linearGradient>
          </defs>
          <rect width="960" height="540" fill="url(#sky)" />
          <circle cx="790" cy="96" r="34" fill="rgba(255,255,255,0.58)" />
          <path d="M0 190 C160 160 300 176 480 188 C660 200 792 182 960 168 L960 540 L0 540 Z" fill="url(#sea)" />
          <path d="M0 246 C130 224 252 252 366 244 C496 236 644 212 790 228 C868 236 918 240 960 232" fill="none" stroke="rgba(255,255,255,0.24)" stroke-width="4" />
          <path d="M0 292 C140 276 266 316 402 300 C536 284 680 260 812 288 C874 300 920 304 960 296" fill="none" stroke="rgba(255,255,255,0.14)" stroke-width="3" />
          <path d="M606 314 L694 314 L718 336 L594 336 Z" fill="#16324f" />
          <rect x="628" y="272" width="48" height="42" rx="8" fill="#f7fbff" />
          <rect x="638" y="250" width="10" height="22" rx="4" fill="#ffd166" />
          <path d="M590 336 C632 360 686 360 722 336" fill="none" stroke="rgba(255,255,255,0.65)" stroke-width="4" stroke-linecap="round" />
          <rect x="34" y="34" width="362" height="134" rx="28" fill="url(#panel)" />
          <text x="56" y="78" fill="#ffffff" font-size="28" font-weight="700">${title}</text>
          <text x="56" y="112" fill="rgba(255,255,255,0.88)" font-size="18">设备：${device}</text>
          <text x="56" y="140" fill="rgba(255,255,255,0.74)" font-size="16">航线：${route}</text>
          <text x="56" y="164" fill="rgba(255,255,255,0.72)" font-size="14">概述：${summary}</text>
          ${badges}
        </svg>
      `
      return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`
    }
  },
  created() {
    this.getList()
  },
  beforeDestroy() {
    this.clearAiImagePreview()
  },
  methods: {
    getList() {
      this.loading = true
      listResult(this.addDateRange({ ...this.queryParams }, this.dateRange, 'FinishTime')).then(response => {
        this.resultList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.dateRange = []
      this.resetForm('queryForm')
      this.handleQuery()
    },
    handleSelectionChange(selection) {
      this.selectedResults = selection
      this.ids = selection.map(item => item.resultId)
      this.multiple = !selection.length
    },
    handleDelete(row) {
      const resultIds = row ? [row.resultId] : this.ids
      if (!resultIds.length) {
        this.$modal.msgError('请选择要删除的巡防结果')
        return
      }
      const resultNos = (row ? [row.resultNo || row.resultId] : this.selectedResults.map(item => item.resultNo || item.resultId)).join('、')
      this.$modal.confirm(`确认删除巡防结果“${resultNos}”吗？删除后不可恢复。`).then(() => {
        return delResult(row ? row.resultId : this.ids)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    },
    handleExport() {
      this.download('system/result/export', {
        ...this.addDateRange({ ...this.queryParams }, this.dateRange, 'FinishTime')
      }, `patrol_result_${new Date().getTime()}.xlsx`)
    },
    handleDetail(row, editMode, scanAfterOpen = false) {
      getResult(row.resultId).then(response => {
        this.clearAiImagePreview()
        this.detailData = response.data || {}
        this.editMode = editMode
        this.detailTitle = editMode ? '编辑巡防结果' : '巡防结果详情'
        this.detailOpen = true
        if (scanAfterOpen && this.needsYoloScan(this.detailData)) {
          this.$nextTick(() => this.handleAiScan(this.detailData))
        }
      })
    },
    handleOpenAiScan(row) {
      this.handleDetail(row, false, true)
    },
    submitDetail() {
      this.$refs.detailForm.validate(valid => {
        if (!valid) {
          return
        }
        updateResult(this.buildResultMaintenancePayload()).then(() => {
          this.$modal.msgSuccess('保存成功')
          this.getList()
          this.handleDetail(this.detailData, true)
        })
      })
    },
    buildResultMaintenancePayload() {
      return {
        resultId: this.detailData.resultId,
        patrolSummary: this.detailData.patrolSummary,
        findings: this.detailData.findings,
        actionsTaken: this.detailData.actionsTaken,
        remark: this.detailData.remark
      }
    },
    handleAiFileChange(file) {
      this.clearAiImagePreview()
      this.aiImageFile = file.raw
      this.aiImagePreviewUrl = URL.createObjectURL(file.raw)
    },
    handleAiScan(row) {
      if (!row || !row.resultId) {
        return
      }
      this.aiScanning = true
      aiScanResult(row.resultId, this.aiImageFile).then(response => {
        const resultData = response.data || {}
        if (!this.isLocalYoloResult(resultData)) {
          this.$modal.msgError('后端未返回YOLO识别结果，请确认RuoYi后端已重启并加载最新代码')
          return
        }
        this.$modal.msgSuccess('YOLO识别结果已更新')
        if (this.detailOpen && this.detailData.resultId === row.resultId) {
          this.detailData = resultData
          this.aiImageFile = null
        }
        this.getList()
      }).finally(() => {
        this.aiScanning = false
      })
    },
    isLocalYoloResult(resultData) {
      const aiData = safeJsonParse(resultData.aiRecognitionJson, {})
      return aiData.source === 'local-yolo' && Object.prototype.hasOwnProperty.call(aiData, 'model')
    },
    needsYoloScan(resultData) {
      return !this.isLocalYoloResult(resultData || {})
    },
    clearAiImagePreview() {
      if (this.aiImagePreviewUrl) {
        URL.revokeObjectURL(this.aiImagePreviewUrl)
      }
      this.aiImagePreviewUrl = ''
      this.aiImageFile = null
    },
    formatDuration(value) {
      if (value === undefined || value === null || value === '') {
        return '-'
      }
      return `${value} 分钟`
    },
    normalizeResourceUrl(url) {
      if (!url || /^https?:\/\//i.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
        return url
      }
      return `${process.env.VUE_APP_BASE_API}${url}`
    },
    aiBoxStyle(box) {
      return {
        left: `${box.x}%`,
        top: `${box.y}%`,
        width: `${box.width}%`,
        height: `${box.height}%`,
        borderColor: box.color || '#f56c6c',
        color: box.color || '#f56c6c'
      }
    },
    escapeSvgText(value) {
      return String(value || '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;')
    },
    buildSceneBadges(boxes) {
      return boxes.slice(0, 3).map((box, index) => {
        const x = 40 + index * 154
        const label = this.escapeSvgText(box.label || '目标')
        const score = this.escapeSvgText(`${Math.round((box.score || 0) * 100)}%`)
        const color = box.color || '#67c23a'
        return `
          <g transform="translate(${x}, 452)">
            <rect width="138" height="54" rx="18" fill="rgba(255,255,255,0.9)" />
            <rect x="12" y="14" width="12" height="12" rx="6" fill="${color}" />
            <text x="34" y="26" fill="#16324f" font-size="15" font-weight="700">${label}</text>
            <text x="34" y="44" fill="#5f7287" font-size="13">置信度 ${score}</text>
          </g>
        `
      }).join('')
    }
  }
}
</script>

<style scoped lang="scss">
.meta-box {
  margin-bottom: 10px;
}

.result-link {
  padding: 0;
  white-space: normal;
  text-align: left;
}

.result-detail-panel {
  max-height: 360px;
  overflow-y: auto;
  padding-right: 4px;
}

.detail-title {
  margin-bottom: 8px;
  font-size: 15px;
  font-weight: 700;
  color: #23374d;
}

.detail-section-title {
  margin-top: 14px;
}

.edit-form {
  padding: 16px;
  border-radius: 8px;
  background: linear-gradient(180deg, #f7fbff, #eef4fb);
}

.ai-panel {
  margin-top: 16px;
  padding: 16px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid rgba(15, 35, 55, 0.08);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
}

.panel-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.panel-actions .el-button {
  margin-left: 0;
}

.panel-title {
  font-size: 16px;
  font-weight: 700;
  color: #17324d;
}

.panel-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #65768a;
}

.ai-stage {
  margin-top: 16px;
  height: 260px;
  border-radius: 20px;
  overflow: hidden;
  position: relative;
  background: linear-gradient(180deg, #9dd6ff 0%, #4b9fd0 38%, #1d608d 100%);
}

.ai-result-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.ai-result-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 120px;
  padding: 7px 10px;
  border: 1px solid rgba(15, 35, 55, 0.08);
  border-radius: 8px;
  background: #f7fbff;
}

.ai-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex: 0 0 auto;
}

.ai-result-label {
  color: #23374d;
  font-weight: 700;
}

.ai-result-score {
  margin-left: auto;
  color: #5f7287;
  font-size: 12px;
}

.ai-scene-image {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ai-stage::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 68% 70%, rgba(255, 255, 255, 0.12), transparent 18%),
    radial-gradient(circle at 32% 72%, rgba(255, 255, 255, 0.1), transparent 14%);
  pointer-events: none;
}

.ai-scene-meta {
  position: absolute;
  left: 14px;
  bottom: 12px;
  z-index: 1;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.ai-scene-meta span {
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(7, 30, 49, 0.58);
  color: #fff;
  font-size: 12px;
}

.ai-scene {
  position: absolute;
  inset: 0;
  z-index: 2;
}

.ai-box {
  position: absolute;
  border: 2px solid;
  border-radius: 10px;
  transform: translate(0, 0);
  box-shadow: 0 0 0 999px rgba(0, 0, 0, 0.02);
}

.ai-box span {
  position: absolute;
  top: -28px;
  left: 0;
  padding: 5px 8px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.94);
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.ai-empty {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.9);
  z-index: 3;
  background: linear-gradient(180deg, rgba(7, 30, 49, 0.04), rgba(7, 30, 49, 0.16));
}

.ai-empty i {
  font-size: 28px;
}
</style>
