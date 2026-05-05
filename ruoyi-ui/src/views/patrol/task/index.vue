<template>
  <div class="app-container patrol-page">
    <div class="patrol-page-head">
      <div>
        <span class="patrol-page-kicker">任务调度</span>
        <h2>巡防任务管理</h2>
        <p>从任务创建、启动、执行模拟到完成归档，集中查看每条巡防任务的状态和执行进度。</p>
      </div>
      <div class="patrol-head-metrics">
        <div class="patrol-mini-stat">
          <span>任务总数</span>
          <strong>{{ total }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>当前页执行中</span>
          <strong>{{ countTaskByStatus('running') }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>平均进度</span>
          <strong>{{ avgTaskProgress }}%</strong>
        </div>
      </div>
    </div>

    <div v-show="showSearch" class="patrol-filter-card">
      <el-form ref="queryForm" :model="queryParams" :inline="true" size="small" label-width="84px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="执行人" prop="executorName">
          <el-input v-model="queryParams.executorName" placeholder="请输入执行人" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="任务状态" prop="status">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option v-for="item in taskStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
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

    <div class="patrol-status-tabs">
      <button
        v-for="item in statusFilterOptions"
        :key="item.key"
        type="button"
        class="patrol-status-chip"
        :class="{ 'is-active': item.value ? item.value === queryParams.status : !queryParams.status }"
        @click="setTaskStatusFilter(item.value)"
      >
        <span>{{ item.label }}</span>
        <strong>{{ item.count }}</strong>
      </button>
    </div>

    <div class="patrol-toolbar">
      <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['system:task:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="deleteDisabled" @click="handleDelete()" v-hasPermi="['system:task:remove']">删除</el-button>
      </el-col>
      </el-row>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </div>

    <div class="patrol-list-card">
      <el-table v-loading="loading" :data="taskList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="任务编号" prop="taskNo" min-width="150" show-overflow-tooltip />
        <el-table-column label="任务名称" prop="taskName" min-width="180" show-overflow-tooltip>
          <template slot-scope="scope">
            <el-button type="text" class="task-name-link" @click="handleDetail(scope.row)" v-hasPermi="['system:task:query']">
              {{ scope.row.taskName }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="执行人" prop="executorName" width="110" />
        <el-table-column label="无人船设备" prop="deviceName" min-width="140" />
        <el-table-column label="巡防航线" prop="routeName" min-width="160" />
        <el-table-column label="任务状态" align="center" width="110">
          <template slot-scope="scope">
            <el-tag size="small" :type="taskStatusMeta(scope.row.status).type">{{ taskStatusMeta(scope.row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="执行进度" align="center" min-width="170">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.progress || 0" :stroke-width="10" :show-text="true" />
          </template>
        </el-table-column>
        <el-table-column label="计划开始" align="center" width="170">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.plannedStartTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="440" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)" v-hasPermi="['system:task:query']">详情</el-button>
            <el-button v-if="canEdit(scope.row)" size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:task:edit']">编辑</el-button>
            <el-button v-if="canStart(scope.row)" size="mini" type="text" icon="el-icon-video-play" @click="handleStart(scope.row)" v-hasPermi="['system:task:edit']">开始任务</el-button>
            <el-button v-if="canAdjustProgress(scope.row)" size="mini" type="text" icon="el-icon-data-line" @click="handleProgress(scope.row)" v-hasPermi="['system:task:edit']">执行模拟</el-button>
            <el-button v-if="canComplete(scope.row)" size="mini" type="text" icon="el-icon-circle-check" @click="handleComplete(scope.row)" v-hasPermi="['system:task:edit']">模拟完成</el-button>
            <el-button v-if="canCancel(scope.row)" size="mini" type="text" icon="el-icon-close" @click="handleCancel(scope.row)" v-hasPermi="['system:task:edit']">取消任务</el-button>
            <el-button v-if="canDelete(scope.row)" size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['system:task:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="1100px" append-to-body top="5vh">
      <el-row :gutter="18">
        <el-col :span="10">
          <el-form ref="form" :model="form" :rules="rules" label-width="96px">
            <el-form-item label="任务名称" prop="taskName">
              <el-input v-model="form.taskName" placeholder="请输入任务名称" />
            </el-form-item>
            <el-form-item label="执行人" prop="executorName">
              <el-input v-model="form.executorName" placeholder="请输入执行人" />
            </el-form-item>
            <el-form-item label="开始时间" prop="plannedStartTime">
              <el-date-picker
                v-model="form.plannedStartTime"
                type="datetime"
                value-format="yyyy-MM-dd HH:mm:ss"
                placeholder="请选择开始时间"
                :picker-options="startTimePickerOptions"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="无人船设备" prop="deviceId">
              <el-select v-model="form.deviceId" placeholder="请选择设备" style="width: 100%" :disabled="form.taskId !== null" :loading="optionLoading" filterable>
                <el-option
                  v-for="item in deviceOptions"
                  :key="item.deviceId"
                  :label="formatDeviceOption(item)"
                  :value="item.deviceId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="巡防航线" prop="routeId">
              <el-select v-model="form.routeId" placeholder="请选择航线" style="width: 100%" :disabled="form.taskId !== null" :loading="optionLoading" filterable>
                <el-option
                  v-for="item in routeOptions"
                  :key="item.routeId"
                  :label="formatRouteOption(item)"
                  :value="item.routeId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="任务描述" prop="taskDescription">
              <el-input v-model="form.taskDescription" type="textarea" :rows="4" placeholder="请输入任务描述" />
            </el-form-item>
            <el-form-item label="备注信息" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="14">
          <sim-map-editor :value="selectedRoute.routePointsJson" :readonly="true" height="420px" />
          <div class="route-tips">
            <div class="tip-card">
              <span class="tip-label">航线名称</span>
              <span class="tip-value">{{ selectedRoute.routeName || '请选择巡防航线' }}</span>
            </div>
            <div class="tip-card">
              <span class="tip-label">预计时长</span>
              <span class="tip-value">{{ selectedRoute.estimatedDuration || 0 }} 分钟</span>
            </div>
            <div class="tip-card">
              <span class="tip-label">点位数量</span>
              <span class="tip-value">{{ selectedRoute.pointCount || 0 }} 个</span>
            </div>
          </div>
        </el-col>
      </el-row>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancelForm">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="任务执行模拟" :visible.sync="progressOpen" width="920px" append-to-body @closed="stopProgressSimulation">
      <el-row :gutter="18">
        <el-col :span="15">
          <sim-map-editor :value="progressTask.routePointsJson" :readonly="true" :progress="progressForm.progress" height="360px" />
        </el-col>
        <el-col :span="9">
          <div class="progress-panel">
            <div class="progress-title">{{ progressTask.taskName }}</div>
            <div class="progress-desc">执行人：{{ progressTask.executorName || '-' }}</div>
            <div class="progress-desc">预计时长：{{ formatDuration(progressTask.estimatedDuration) }}</div>
            <div class="progress-desc">已完成：{{ progressForm.progress }}%</div>
            <div class="progress-desc">预计剩余：{{ calcRemaining(progressTask.estimatedDuration, progressForm.progress) }} 分钟</div>
            <el-progress class="progress-meter" :percentage="progressForm.progress" :stroke-width="12" />
            <el-slider v-model="progressForm.progress" :min="0" :max="99" show-input @input="handleManualProgressInput"></el-slider>
            <div class="progress-presets">
              <el-button v-for="item in progressPresets" :key="item" size="mini" plain @click="setProgressPreset(item)">{{ item }}%</el-button>
            </div>
            <div class="progress-actions">
              <el-button icon="el-icon-video-play" :disabled="progressAutoPlaying || progressForm.progress >= 99" @click="startProgressSimulation">自动模拟</el-button>
              <el-button icon="el-icon-video-pause" :disabled="!progressAutoPlaying" @click="stopProgressSimulation">暂停</el-button>
              <el-button type="primary" icon="el-icon-check" @click="submitProgress">同步进度</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-dialog>

    <el-dialog title="任务详情" :visible.sync="detailOpen" width="1180px" append-to-body top="5vh">
      <el-row :gutter="18">
        <el-col :span="15">
          <sim-map-editor :value="detailData.routePointsJson" :readonly="true" :progress="detailProgress" height="400px" />
        </el-col>
        <el-col :span="9">
          <div class="task-detail-panel">
            <div class="detail-title">任务基础信息</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="任务编号">{{ detailData.taskNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="任务名称">{{ detailData.taskName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="执行人">{{ detailData.executorName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="任务状态">
                <el-tag size="small" :type="taskStatusMeta(detailData.status).type">{{ taskStatusMeta(detailData.status).label }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="执行进度">{{ detailData.progress || 0 }}%</el-descriptions-item>
              <el-descriptions-item label="剩余时长">{{ formatDuration(detailData.remainingDuration) }}</el-descriptions-item>
              <el-descriptions-item label="计划开始">{{ parseTime(detailData.plannedStartTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="实际开始">{{ parseTime(detailData.actualStartTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="完成时间">{{ parseTime(detailData.finishTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="任务描述">{{ detailData.taskDescription || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注信息">{{ detailData.remark || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="detail-title detail-section-title">绑定设备</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="设备名称">{{ detailData.deviceName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="设备编号">{{ detailData.deviceCode || '-' }}</el-descriptions-item>
              <el-descriptions-item label="设备型号">{{ detailData.deviceModel || '-' }}</el-descriptions-item>
            </el-descriptions>

            <div class="detail-title detail-section-title">绑定航线</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="航线名称">{{ detailData.routeName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="预计时长">{{ formatDuration(detailData.estimatedDuration) }}</el-descriptions-item>
              <el-descriptions-item label="航行高度">{{ formatNavigationHeight(detailData.navigationHeight) }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-col>
      </el-row>

      <div class="detail-block">
        <div class="detail-title">状态变更记录</div>
        <el-table :data="taskLogs" size="small">
          <el-table-column label="操作时间" width="170">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.actionTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作名称" prop="actionName" width="120" />
          <el-table-column label="操作人" prop="operatorName" width="120" />
          <el-table-column label="状态流转" min-width="180">
            <template slot-scope="scope">
              <span>{{ taskStatusMeta(scope.row.fromStatus).label }} → {{ taskStatusMeta(scope.row.toStatus).label }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="actionRemark" min-width="220" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import SimMapEditor from '@/components/SimMapEditor'
import { listAvailableDevice } from '@/api/patrol/device'
import { listRouteOptions } from '@/api/patrol/route'
import { addTask, cancelTask, completeTask, delTask, getTask, listTask, startTask, updateTask, updateTaskProgress } from '@/api/patrol/task'
import { TASK_STATUS_OPTIONS, findStatusMeta } from '@/utils/patrol'

export default {
  name: 'PatrolTask',
  components: { SimMapEditor },
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      taskList: [],
      ids: [],
      selectedTasks: [],
      multiple: true,
      open: false,
      detailOpen: false,
      progressOpen: false,
      title: '',
      dateRange: [],
      taskStatusOptions: TASK_STATUS_OPTIONS,
      progressPresets: [25, 50, 75, 99],
      deviceOptions: [],
      routeOptions: [],
      optionLoading: false,
      startTimePickerOptions: {
        disabledDate(time) {
          const today = new Date()
          today.setHours(0, 0, 0, 0)
          return time.getTime() < today.getTime()
        }
      },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        taskName: undefined,
        executorName: undefined,
        deviceName: undefined,
        status: undefined
      },
      form: {},
      detailData: {},
      taskLogs: [],
      progressTask: {},
      progressForm: {
        taskId: null,
        progress: 0
      },
      progressTimer: null,
      progressAutoPlaying: false,
      rules: {
        taskName: [
          { required: true, message: '任务名称不能为空', trigger: 'blur' },
          { max: 100, message: '任务名称长度不能超过100个字符', trigger: 'blur' }
        ],
        executorName: [{ max: 64, message: '执行人长度不能超过64个字符', trigger: 'blur' }],
        plannedStartTime: [
          { required: true, message: '任务开始时间不能为空', trigger: 'change' },
          { validator: this.validatePlannedStartTime, trigger: 'change' }
        ],
        deviceId: [{ required: true, message: '请选择设备', trigger: 'change' }],
        routeId: [{ required: true, message: '请选择航线', trigger: 'change' }],
        taskDescription: [{ max: 1000, message: '任务描述长度不能超过1000个字符', trigger: 'blur' }],
        remark: [{ max: 500, message: '备注信息长度不能超过500个字符', trigger: 'blur' }]
      }
    }
  },
  computed: {
    deleteDisabled() {
      return !this.selectedTasks.length || this.selectedTasks.some(item => !this.canDelete(item))
    },
    statusFilterOptions() {
      return [
        { key: 'all', value: undefined, label: '全部', count: this.total },
        ...TASK_STATUS_OPTIONS.map(item => ({
          key: item.value,
          value: item.value,
          label: item.label,
          count: this.countTaskByStatus(item.value)
        }))
      ]
    },
    avgTaskProgress() {
      if (!this.taskList.length) {
        return 0
      }
      const totalProgress = this.taskList.reduce((sum, item) => sum + Number(item.progress || 0), 0)
      return Math.round(totalProgress / this.taskList.length)
    },
    selectedRoute() {
      return this.routeOptions.find(item => item.routeId === this.form.routeId) || {}
    },
    detailProgress() {
      if (this.detailData.status === 'completed') {
        return 100
      }
      return this.detailData.progress || 0
    }
  },
  watch: {
    progressOpen(value) {
      if (!value) {
        this.stopProgressSimulation()
      }
    }
  },
  created() {
    this.getList()
    this.loadTaskFormOptions()
  },
  beforeDestroy() {
    this.stopProgressSimulation()
  },
  methods: {
    getList() {
      this.loading = true
      listTask(this.addDateRange({ ...this.queryParams }, this.dateRange, 'PlannedStartTime')).then(response => {
        this.taskList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    loadTaskFormOptions(currentTask) {
      this.optionLoading = true
      return Promise.all([
        listAvailableDevice().then(response => {
          this.deviceOptions = response.data || []
        }),
        listRouteOptions().then(response => {
          this.routeOptions = response.data || []
        })
      ]).then(() => {
        this.ensureCurrentTaskOptions(currentTask)
      }).finally(() => {
        this.optionLoading = false
      })
    },
    ensureCurrentTaskOptions(currentTask) {
      if (!currentTask) {
        return
      }
      if (currentTask.deviceId && !this.deviceOptions.some(item => item.deviceId === currentTask.deviceId)) {
        this.deviceOptions.unshift({
          deviceId: currentTask.deviceId,
          deviceCode: currentTask.deviceCode,
          deviceName: currentTask.deviceName,
          deviceModel: currentTask.deviceModel,
          status: 'normal'
        })
      }
      if (currentTask.routeId && !this.routeOptions.some(item => item.routeId === currentTask.routeId)) {
        this.routeOptions.unshift({
          routeId: currentTask.routeId,
          routeName: currentTask.routeName,
          routePointsJson: currentTask.routePointsJson,
          estimatedDuration: currentTask.estimatedDuration,
          navigationHeight: currentTask.navigationHeight
        })
      }
    },
    resetFormData() {
      this.form = {
        taskId: null,
        taskName: '',
        executorName: '',
        deviceId: null,
        routeId: null,
        plannedStartTime: '',
        taskDescription: '',
        remark: ''
      }
      this.resetForm('form')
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
    setTaskStatusFilter(status) {
      this.queryParams.status = status
      this.handleQuery()
    },
    countTaskByStatus(status) {
      return this.taskList.filter(item => item.status === status).length
    },
    handleSelectionChange(selection) {
      this.selectedTasks = selection
      this.ids = selection.map(item => item.taskId)
      this.multiple = !selection.length
    },
    handleAdd() {
      this.resetFormData()
      this.loadTaskFormOptions()
      this.open = true
      this.title = '新增巡防任务'
    },
    handleUpdate(row) {
      getTask(row.taskId).then(response => {
        this.form = {
          ...response.data,
          plannedStartTime: response.data.plannedStartTime
        }
        this.loadTaskFormOptions(response.data).then(() => {
          this.open = true
          this.title = '编辑巡防任务'
        })
      })
    },
    cancelForm() {
      this.open = false
      this.resetFormData()
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        const request = this.form.taskId ? updateTask(this.form) : addTask(this.form)
        request.then(() => {
          this.$modal.msgSuccess(this.form.taskId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
          this.loadTaskFormOptions()
        })
      })
    },
    validatePlannedStartTime(rule, value, callback) {
      if (!value) {
        callback(new Error('任务开始时间不能为空'))
        return
      }
      const time = new Date(String(value).replace(/-/g, '/')).getTime()
      if (!Number.isFinite(time)) {
        callback(new Error('任务开始时间格式不正确'))
        return
      }
      if (time < Date.now()) {
        callback(new Error('任务开始时间不能早于当前时间'))
        return
      }
      callback()
    },
    formatDeviceOption(item) {
      const code = item.deviceCode ? `（${item.deviceCode}）` : ''
      const model = item.deviceModel ? ` / ${item.deviceModel}` : ''
      return `${item.deviceName || '-'}${code}${model}`
    },
    formatRouteOption(item) {
      const duration = item.estimatedDuration ? ` / ${item.estimatedDuration}分钟` : ''
      return `${item.routeName || '-'}${duration}`
    },
    handleStart(row) {
      this.$modal.confirm(`确认开始任务“${row.taskName}”吗？开始后设备状态将切换为“任务中”。`).then(() => startTask(row.taskId)).then(() => {
        this.$modal.msgSuccess('任务已开始，设备状态已切换为任务中')
        this.getList()
        this.loadTaskFormOptions()
      }).catch(() => {})
    },
    handleProgress(row) {
      this.stopProgressSimulation()
      this.progressTask = row
      this.progressForm = {
        taskId: row.taskId,
        progress: this.normalizeProgress(Math.max(row.progress || 0, this.calcElapsedProgress(row)))
      }
      this.progressOpen = true
      this.$nextTick(() => {
        this.startProgressSimulation()
      })
    },
    submitProgress() {
      this.stopProgressSimulation()
      updateTaskProgress(this.progressForm.taskId, { progress: this.progressForm.progress }).then(() => {
        this.$modal.msgSuccess('模拟进度已同步')
        this.progressOpen = false
        this.getList()
      })
    },
    startProgressSimulation() {
      if (this.progressTimer || this.progressForm.progress >= 99) {
        return
      }
      this.progressAutoPlaying = true
      this.progressTimer = setInterval(() => {
        const nextProgress = this.normalizeProgress(this.progressForm.progress + this.calcSimulationStep())
        this.progressForm.progress = Math.min(nextProgress, 99)
        if (this.progressForm.progress >= 99) {
          this.stopProgressSimulation()
        }
      }, 1000)
    },
    stopProgressSimulation() {
      if (this.progressTimer) {
        clearInterval(this.progressTimer)
        this.progressTimer = null
      }
      this.progressAutoPlaying = false
    },
    handleManualProgressInput() {
      this.stopProgressSimulation()
    },
    setProgressPreset(progress) {
      this.stopProgressSimulation()
      this.progressForm.progress = this.normalizeProgress(progress)
    },
    handleComplete(row) {
      this.$modal.confirm(`确认模拟完成任务“${row.taskName}”吗？确认后系统将自动生成一条巡防结果记录。`).then(() => completeTask(row.taskId)).then(() => {
        this.$modal.msgSuccess('任务已模拟完成，设备状态已恢复正常并自动生成巡防结果')
        this.getList()
        this.loadTaskFormOptions()
      }).catch(() => {})
    },
    handleCancel(row) {
      this.$modal.confirm(`确认取消任务“${row.taskName}”吗？取消后不会生成巡防结果。`).then(() => cancelTask(row.taskId)).then(() => {
        this.$modal.msgSuccess('任务已取消，设备状态已恢复正常')
        this.getList()
        this.loadTaskFormOptions()
      }).catch(() => {})
    },
    handleDelete(row) {
      if (!row && this.selectedTasks.some(item => !this.canDelete(item))) {
        this.$modal.msgError('仅已完成或已取消任务允许删除')
        return
      }
      const taskIds = row ? row.taskId : this.ids
      this.$modal.confirm(`是否确认删除任务编号为“${Array.isArray(taskIds) ? taskIds.join(',') : taskIds}”的数据项？`).then(() => {
        return delTask(taskIds)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
      }).catch(() => {})
    },
    handleDetail(row) {
      getTask(row.taskId).then(response => {
        this.detailData = response.data || {}
        this.taskLogs = response.logs || []
        this.detailOpen = true
      })
    },
    canEdit(row) {
      return row.status === 'pending'
    },
    canStart(row) {
      return row.status === 'pending'
    },
    canAdjustProgress(row) {
      return row.status === 'running'
    },
    canComplete(row) {
      return row.status === 'running'
    },
    canCancel(row) {
      return row.status === 'pending' || row.status === 'running'
    },
    canDelete(row) {
      return row.status === 'completed' || row.status === 'cancelled'
    },
    calcRemaining(duration, progress) {
      if (!duration) {
        return 0
      }
      return Math.max(duration - Math.round(duration * (progress / 100)), 0)
    },
    calcElapsedProgress(task) {
      if (!task || task.status !== 'running' || !task.actualStartTime || !task.estimatedDuration) {
        return task && task.progress ? task.progress : 0
      }
      const startedAt = this.parseDateTime(task.actualStartTime)
      if (!startedAt) {
        return task.progress || 0
      }
      const elapsedMinutes = Math.max((Date.now() - startedAt) / 60000, 0)
      return Math.min(Math.floor((elapsedMinutes / Number(task.estimatedDuration)) * 100), 99)
    },
    calcSimulationStep() {
      const duration = Number(this.progressTask.estimatedDuration) || 1
      return Math.max(1, Math.ceil(100 / Math.max(duration * 3, 1)))
    },
    normalizeProgress(value) {
      if (!Number.isFinite(Number(value))) {
        return 0
      }
      return Math.max(0, Math.min(Math.round(Number(value)), 99))
    },
    parseDateTime(value) {
      if (!value) {
        return 0
      }
      const normalized = typeof value === 'string' ? value.replace(/-/g, '/') : value
      const time = new Date(normalized).getTime()
      return Number.isFinite(time) ? time : 0
    },
    formatDuration(value) {
      if (value === undefined || value === null || value === '') {
        return '-'
      }
      return `${value} 分钟`
    },
    formatNavigationHeight(value) {
      if (value === undefined || value === null || value === '') {
        return '-'
      }
      return `${value} 米`
    },
    taskStatusMeta(status) {
      return findStatusMeta(TASK_STATUS_OPTIONS, status)
    }
  }
}
</script>

<style scoped lang="scss">
.route-tips {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 14px;
}

.tip-card {
  padding: 14px 16px;
  border-radius: 18px;
  background: linear-gradient(180deg, #f8fbff, #eef4fb);
}

.tip-label {
  display: block;
  font-size: 12px;
  color: #6c7a89;
}

.tip-value {
  display: block;
  margin-top: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #17324d;
}

.progress-panel {
  padding: 18px;
  border-radius: 18px;
  background: linear-gradient(180deg, #f7fbff, #eef4fb);
}

.progress-title {
  font-size: 18px;
  font-weight: 700;
  color: #17324d;
}

.progress-desc {
  margin-top: 8px;
  color: #5f6c7b;
}

.progress-meter {
  margin: 16px 0 10px;
}

.progress-presets {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-top: 10px;
}

.progress-presets .el-button {
  margin-left: 0;
}

.progress-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 12px;
}

.progress-actions .el-button {
  flex: 1;
  min-width: 96px;
  margin-left: 0;
}

.task-name-link {
  padding: 0;
  white-space: normal;
  text-align: left;
}

.task-detail-panel {
  max-height: 430px;
  overflow-y: auto;
  padding-right: 4px;
}

.detail-block {
  margin-top: 18px;
}

.detail-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: #23374d;
}

.detail-section-title {
  margin-top: 16px;
}
</style>
