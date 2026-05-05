<template>
  <div class="app-container patrol-page">
    <div class="patrol-page-head">
      <div>
        <span class="patrol-page-kicker">设备台账</span>
        <h2>无人船设备管理</h2>
        <p>集中维护设备编号、型号、续航与状态，支持快速切换维修、离线和任务中等运行状态。</p>
      </div>
      <div class="patrol-head-metrics">
        <div class="patrol-mini-stat">
          <span>设备总数</span>
          <strong>{{ total }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>当前页可用</span>
          <strong>{{ countDeviceByStatus('normal') }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>当前页任务中</span>
          <strong>{{ countDeviceByStatus('tasking') }}</strong>
        </div>
      </div>
    </div>

    <div v-show="showSearch" class="patrol-filter-card">
      <el-form ref="queryForm" :model="queryParams" :inline="true" size="small" label-width="84px">
        <el-form-item label="设备编号" prop="deviceCode">
          <el-input v-model="queryParams.deviceCode" placeholder="请输入设备编号" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="归属人" prop="ownerName">
          <el-input v-model="queryParams.ownerName" placeholder="请输入归属人" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="设备状态" prop="status">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
            <el-option v-for="item in deviceStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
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
        @click="setStatusFilter(item.value)"
      >
        <span>{{ item.label }}</span>
        <strong>{{ item.count }}</strong>
      </button>
    </div>

    <div class="patrol-toolbar">
      <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['system:device:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:device:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:device:remove']">删除</el-button>
      </el-col>
      </el-row>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </div>

    <div class="patrol-list-card">
      <el-table v-loading="loading" :data="deviceList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="设备编号" align="center" prop="deviceCode" min-width="120" />
        <el-table-column label="设备名称" align="center" prop="deviceName" min-width="130" />
        <el-table-column label="型号" align="center" prop="deviceModel" min-width="120" />
        <el-table-column label="续航(h)" align="center" prop="enduranceHours" width="110" />
        <el-table-column label="归属人" align="center" prop="ownerName" min-width="100" />
        <el-table-column label="设备状态" align="center" width="110">
          <template slot-scope="scope">
            <el-tag size="small" :type="deviceStatusMeta(scope.row.status).type">{{ deviceStatusMeta(scope.row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" align="center" prop="updateTime" width="170">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="300">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)" v-hasPermi="['system:device:query']">详情</el-button>
            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:device:edit']">修改</el-button>
            <el-dropdown class="status-dropdown" size="mini" trigger="click" @command="handleStatusCommand" v-hasPermi="['system:device:edit']">
              <el-button size="mini" type="text" icon="el-icon-switch-button">状态</el-button>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item
                  v-for="item in manualStatusOptions"
                  :key="item.value"
                  :command="{ row: scope.row, status: item.value }"
                  :disabled="item.value === scope.row.status"
                >{{ item.label }}</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
            <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['system:device:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="设备编号" prop="deviceCode">
              <el-input v-model="form.deviceCode" placeholder="请输入设备编号" :disabled="form.deviceId !== null" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="deviceName">
              <el-input v-model="form.deviceName" placeholder="请输入设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备型号" prop="deviceModel">
              <el-input v-model="form.deviceModel" placeholder="请输入设备型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="续航时长" prop="enduranceHours">
              <el-input-number v-model="form.enduranceHours" :min="0" :max="9999.99" :precision="2" :step="0.5" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="归属人" prop="ownerName">
              <el-input v-model="form.ownerName" placeholder="请输入归属人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择设备状态" style="width: 100%">
                <el-option v-for="item in formStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="摄像头参数" prop="cameraParams">
              <el-input v-model="form.cameraParams" placeholder="请输入摄像头参数" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注信息" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="设备详情" :visible.sync="detailOpen" width="880px" append-to-body>
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="设备编号">{{ detailData.deviceCode }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ detailData.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="设备型号">{{ detailData.deviceModel || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归属人">{{ detailData.ownerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="续航时长">{{ detailData.enduranceHours || '-' }} 小时</el-descriptions-item>
        <el-descriptions-item label="设备状态">
          <el-tag size="small" :type="deviceStatusMeta(detailData.status).type">{{ deviceStatusMeta(detailData.status).label }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="摄像头参数" :span="2">{{ detailData.cameraParams || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注信息" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-block">
        <div class="detail-title">关联历史任务</div>
        <el-table :data="taskHistory" size="small">
          <el-table-column label="任务名称" prop="taskName" min-width="180" />
          <el-table-column label="执行人" prop="executorName" width="110" />
          <el-table-column label="状态" width="110">
            <template slot-scope="scope">
              <el-tag size="mini" :type="taskStatusMeta(scope.row.status).type">{{ taskStatusMeta(scope.row.status).label }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="计划开始" width="170">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.plannedStartTime) }}</span>
            </template>
          </el-table-column>
        </el-table>
        <pagination
          v-show="taskHistoryTotal > 0"
          :total="taskHistoryTotal"
          :page.sync="taskHistoryQuery.pageNum"
          :limit.sync="taskHistoryQuery.pageSize"
          :page-sizes="[5, 10, 20]"
          layout="total, prev, pager, next"
          @pagination="loadTaskHistory"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { addDevice, changeDeviceStatus, delDevice, getDevice, listDevice, updateDevice } from '@/api/patrol/device'
import { listTask } from '@/api/patrol/task'
import { DEVICE_ENTRY_STATUS_OPTIONS, DEVICE_MANUAL_STATUS_OPTIONS, DEVICE_STATUS_OPTIONS, TASK_STATUS_OPTIONS, findStatusMeta } from '@/utils/patrol'

export default {
  name: 'PatrolDevice',
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      deviceList: [],
      ids: [],
      selectedRows: [],
      single: true,
      multiple: true,
      open: false,
      detailOpen: false,
      title: '',
      deviceStatusOptions: DEVICE_STATUS_OPTIONS,
      manualStatusOptions: DEVICE_MANUAL_STATUS_OPTIONS,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        deviceCode: undefined,
        deviceName: undefined,
        ownerName: undefined,
        status: undefined
      },
      form: {},
      detailData: null,
      taskHistory: [],
      taskHistoryTotal: 0,
      taskHistoryQuery: {
        pageNum: 1,
        pageSize: 5,
        deviceId: undefined
      },
      rules: {
        deviceCode: [
          { required: true, message: '设备编号不能为空', trigger: 'blur' },
          { max: 64, message: '设备编号长度不能超过64个字符', trigger: 'blur' }
        ],
        deviceName: [
          { required: true, message: '设备名称不能为空', trigger: 'blur' },
          { max: 100, message: '设备名称长度不能超过100个字符', trigger: 'blur' }
        ],
        deviceModel: [{ max: 100, message: '设备型号长度不能超过100个字符', trigger: 'blur' }],
        enduranceHours: [{ validator: this.validateEndurance, trigger: 'change' }],
        cameraParams: [{ max: 255, message: '摄像头参数长度不能超过255个字符', trigger: 'blur' }],
        ownerName: [{ max: 64, message: '归属人长度不能超过64个字符', trigger: 'blur' }],
        status: [{ required: true, message: '设备状态不能为空', trigger: 'change' }],
        remark: [{ max: 500, message: '备注信息长度不能超过500个字符', trigger: 'blur' }]
      }
    }
  },
  computed: {
    formStatusOptions() {
      return this.form && this.form.deviceId ? DEVICE_STATUS_OPTIONS : DEVICE_ENTRY_STATUS_OPTIONS
    },
    statusFilterOptions() {
      return [
        { key: 'all', value: undefined, label: '全部', count: this.total },
        ...DEVICE_STATUS_OPTIONS.map(item => ({
          key: item.value,
          value: item.value,
          label: item.label,
          count: this.countDeviceByStatus(item.value)
        }))
      ]
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listDevice(this.queryParams).then(response => {
        this.deviceList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    reset() {
      this.form = {
        deviceId: null,
        deviceCode: '',
        deviceName: '',
        deviceModel: '',
        enduranceHours: null,
        cameraParams: '',
        ownerName: '',
        status: 'normal',
        remark: ''
      }
      this.resetForm('form')
    },
    cancel() {
      this.open = false
      this.reset()
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    setStatusFilter(status) {
      this.queryParams.status = status
      this.handleQuery()
    },
    countDeviceByStatus(status) {
      return this.deviceList.filter(item => item.status === status).length
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.deviceId)
      this.selectedRows = selection
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增无人船设备'
    },
    handleUpdate(row) {
      const deviceId = row ? row.deviceId : this.ids[0]
      getDevice(deviceId).then(response => {
        this.form = response.data
        if (!this.form.status) {
          this.form.status = 'normal'
        }
        this.open = true
        this.title = '修改无人船设备'
      })
    },
    handleDelete(row) {
      const deviceIds = row ? row.deviceId : this.ids
      const deviceCodes = row ? row.deviceCode : this.selectedRows.map(item => item.deviceCode).join('、')
      this.$modal.confirm(`是否确认删除设备编号为“${deviceCodes || deviceIds}”的数据项？`).then(() => {
        return delDevice(deviceIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleStatusCommand(command) {
      this.handleStatusChange(command.row, command.status)
    },
    handleStatusChange(row, status) {
      if (!row || row.status === status) {
        return
      }
      const target = this.deviceStatusMeta(status).label
      this.$modal.confirm(`是否将设备“${row.deviceCode}”状态切换为“${target}”？`).then(() => {
        return changeDeviceStatus(row.deviceId, status)
      }).then(() => {
        this.$modal.msgSuccess('状态切换成功')
        this.getList()
      }).catch(() => {})
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        const request = this.form.deviceId ? updateDevice(this.form) : addDevice(this.form)
        request.then(() => {
          this.$modal.msgSuccess(this.form.deviceId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    validateEndurance(rule, value, callback) {
      if (value === undefined || value === null || value === '') {
        callback()
        return
      }
      if (Number(value) < 0) {
        callback(new Error('续航时长不能小于0'))
        return
      }
      callback()
    },
    handleDetail(row) {
      getDevice(row.deviceId).then(response => {
        this.detailData = response.data
        this.detailOpen = true
      })
      this.taskHistoryQuery = {
        pageNum: 1,
        pageSize: 5,
        deviceId: row.deviceId
      }
      this.loadTaskHistory()
    },
    loadTaskHistory() {
      listTask(this.taskHistoryQuery).then(response => {
        this.taskHistory = response.rows
        this.taskHistoryTotal = response.total
      })
    },
    deviceStatusMeta(status) {
      return findStatusMeta(DEVICE_STATUS_OPTIONS, status)
    },
    taskStatusMeta(status) {
      return findStatusMeta(TASK_STATUS_OPTIONS, status)
    }
  }
}
</script>

<style scoped lang="scss">
.detail-block {
  margin-top: 18px;
}

.detail-title {
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 700;
  color: #23374d;
}

.status-dropdown {
  margin-left: 10px;
}
</style>
