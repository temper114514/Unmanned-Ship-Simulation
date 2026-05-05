<template>
  <div class="app-container patrol-page">
    <div class="patrol-page-head">
      <div>
        <span class="patrol-page-kicker">航线模板</span>
        <h2>巡防航线管理</h2>
        <p>维护可复用的巡防路线、点位数量和预计时长，为任务创建和仿真回放提供统一模板。</p>
      </div>
      <div class="patrol-head-metrics">
        <div class="patrol-mini-stat">
          <span>航线总数</span>
          <strong>{{ total }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>当前页点位</span>
          <strong>{{ routePointTotal }}</strong>
        </div>
        <div class="patrol-mini-stat">
          <span>平均时长</span>
          <strong>{{ avgRouteDuration }}</strong>
        </div>
      </div>
    </div>

    <div v-show="showSearch" class="patrol-filter-card">
      <el-form ref="queryForm" :model="queryParams" :inline="true" size="small" label-width="84px">
        <el-form-item label="航线名称" prop="routeName">
          <el-input v-model="queryParams.routeName" placeholder="请输入航线名称" clearable @keyup.enter.native="handleQuery" />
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
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['system:route:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate()" v-hasPermi="['system:route:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete()" v-hasPermi="['system:route:remove']">删除</el-button>
      </el-col>
      </el-row>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </div>

    <div class="patrol-list-card">
      <el-table v-loading="loading" :data="routeList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="航线名称" prop="routeName" min-width="180">
          <template slot-scope="scope">
            <el-button type="text" class="route-name-link" @click="handleDetail(scope.row)" v-hasPermi="['system:route:query']">
              {{ scope.row.routeName }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="预计时长(分钟)" prop="estimatedDuration" align="center" width="130" />
        <el-table-column label="航行高度(米)" prop="navigationHeight" align="center" width="130" />
        <el-table-column label="点位数" prop="pointCount" align="center" width="100" />
        <el-table-column label="更新时间" prop="updateTime" align="center" width="170">
          <template slot-scope="scope">
            <span>{{ parseTime(scope.row.updateTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="240" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-view" @click="handleDetail(scope.row)" v-hasPermi="['system:route:query']">详情</el-button>
            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:route:edit']">修改</el-button>
            <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['system:route:remove']">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="1180px" append-to-body top="5vh">
      <div class="route-editor">
        <div class="route-map">
          <sim-map-editor v-model="form.routePoints" height="470px" />
        </div>
        <div class="route-form">
          <el-form ref="form" :model="form" :rules="rules" label-width="104px">
            <el-form-item label="航线名称" prop="routeName">
              <el-input v-model="form.routeName" placeholder="请输入航线名称" />
            </el-form-item>
            <el-form-item label="预计巡防时长" prop="estimatedDuration">
              <div class="number-field">
                <el-input-number v-model="form.estimatedDuration" :min="1" :max="999" controls-position="right" />
                <span class="number-unit">分钟</span>
              </div>
            </el-form-item>
            <el-form-item label="航行高度" prop="navigationHeight">
              <div class="number-field">
                <el-input-number v-model="form.navigationHeight" :min="0" :max="9999.99" :precision="2" :step="0.5" controls-position="right" />
                <span class="number-unit">米</span>
              </div>
            </el-form-item>
            <el-form-item label="点位数量">
              <el-input :value="form.routePoints.length" disabled />
            </el-form-item>
            <el-form-item label="航线备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="7" placeholder="请输入航线说明、巡检场景或演示要点" />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">保 存</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="航线详情" :visible.sync="detailOpen" width="1180px" append-to-body top="5vh">
      <div v-loading="detailLoading">
        <el-row :gutter="18">
          <el-col :span="15">
            <sim-map-editor :value="detailData.routePointsJson" :readonly="true" height="420px" />
          </el-col>
          <el-col :span="9">
            <div class="detail-title">基础信息</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="航线编号">{{ detailData.routeId || '-' }}</el-descriptions-item>
              <el-descriptions-item label="航线名称">{{ detailData.routeName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="预计时长">{{ formatDuration(detailData.estimatedDuration) }}</el-descriptions-item>
              <el-descriptions-item label="航行高度">{{ formatNavigationHeight(detailData.navigationHeight) }}</el-descriptions-item>
              <el-descriptions-item label="点位数量">{{ detailData.pointCount || 0 }}</el-descriptions-item>
              <el-descriptions-item label="创建人">{{ detailData.createBy || '-' }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ parseTime(detailData.createTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ parseTime(detailData.updateTime) || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注信息">{{ detailData.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>

        <div class="detail-block">
          <div class="detail-title">关联历史任务</div>
          <el-table v-loading="taskLoading" :data="taskHistory" size="small">
            <el-table-column label="任务编号" prop="taskNo" width="150" show-overflow-tooltip />
            <el-table-column label="任务名称" prop="taskName" min-width="170" show-overflow-tooltip />
            <el-table-column label="无人船设备" prop="deviceName" min-width="130" show-overflow-tooltip />
            <el-table-column label="执行人" prop="executorName" width="110" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template slot-scope="scope">
                <el-tag size="mini" :type="taskStatusMeta(scope.row.status).type">{{ taskStatusMeta(scope.row.status).label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="进度" width="120">
              <template slot-scope="scope">
                <span>{{ scope.row.progress || 0 }}%</span>
              </template>
            </el-table-column>
            <el-table-column label="计划开始" width="160">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.plannedStartTime) || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="完成时间" width="160">
              <template slot-scope="scope">
                <span>{{ parseTime(scope.row.finishTime) || '-' }}</span>
              </template>
            </el-table-column>
          </el-table>
          <pagination
            v-show="taskTotal > 0"
            :total="taskTotal"
            :page.sync="taskQuery.pageNum"
            :limit.sync="taskQuery.pageSize"
            layout="total, prev, pager, next"
            :auto-scroll="false"
            @pagination="getTaskHistory"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import SimMapEditor from '@/components/SimMapEditor'
import { addRoute, delRoute, getRoute, listRoute, updateRoute } from '@/api/patrol/route'
import { listTask } from '@/api/patrol/task'
import { TASK_STATUS_OPTIONS, buildRoutePointsPayload, findStatusMeta, normalizeRoutePoints } from '@/utils/patrol'

function createDefaultForm() {
  return {
    routeId: null,
    routeName: '',
    estimatedDuration: 30,
    navigationHeight: 2.5,
    remark: '',
    routePoints: []
  }
}

export default {
  name: 'PatrolRoute',
  components: { SimMapEditor },
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      routeList: [],
      ids: [],
      single: true,
      multiple: true,
      open: false,
      detailOpen: false,
      detailLoading: false,
      taskLoading: false,
      title: '',
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        routeName: undefined
      },
      form: createDefaultForm(),
      detailData: {
        routePointsJson: []
      },
      taskHistory: [],
      taskTotal: 0,
      taskQuery: {
        pageNum: 1,
        pageSize: 5,
        routeId: undefined
      },
      rules: {
        routeName: [
          { required: true, message: '航线名称不能为空', trigger: 'blur' },
          { max: 100, message: '航线名称长度不能超过100个字符', trigger: 'blur' }
        ],
        estimatedDuration: [
          { required: true, message: '预计巡防时长不能为空', trigger: 'change' },
          { validator: this.validateEstimatedDuration, trigger: 'change' }
        ],
        navigationHeight: [{ validator: this.validateNavigationHeight, trigger: 'change' }],
        remark: [{ max: 500, message: '备注信息长度不能超过500个字符', trigger: 'blur' }]
      }
    }
  },
  computed: {
    routePointTotal() {
      return this.routeList.reduce((sum, item) => sum + Number(item.pointCount || 0), 0)
    },
    avgRouteDuration() {
      if (!this.routeList.length) {
        return 0
      }
      const totalDuration = this.routeList.reduce((sum, item) => sum + Number(item.estimatedDuration || 0), 0)
      return Math.round(totalDuration / this.routeList.length)
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listRoute(this.queryParams).then(response => {
        this.routeList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    reset() {
      this.form = createDefaultForm()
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
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.routeId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增巡防航线'
    },
    handleUpdate(row) {
      const routeId = row ? row.routeId : this.ids[0]
      getRoute(routeId).then(response => {
        this.form = {
          ...response.data,
          routePoints: normalizeRoutePoints(response.data.routePointsJson)
        }
        this.open = true
        this.title = '修改巡防航线'
      })
    },
    handleDelete(row) {
      const routeIds = row ? row.routeId : this.ids
      this.$modal.confirm(`是否确认删除航线编号为“${Array.isArray(routeIds) ? routeIds.join(',') : routeIds}”的数据项？`).then(() => {
        return delRoute(routeIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        if (!this.form.routePoints.length || this.form.routePoints.length < 2) {
          this.$modal.msgError('请至少绘制两个航线点位')
          return
        }
        const payload = {
          ...this.form,
          routePointsJson: buildRoutePointsPayload(this.form.routePoints)
        }
        delete payload.routePoints
        const request = payload.routeId ? updateRoute(payload) : addRoute(payload)
        request.then(() => {
          this.$modal.msgSuccess(payload.routeId ? '修改成功' : '新增成功')
          this.open = false
          this.getList()
        })
      })
    },
    validateEstimatedDuration(rule, value, callback) {
      if (value === undefined || value === null || value === '') {
        callback(new Error('预计巡防时长不能为空'))
        return
      }
      if (Number(value) < 1 || Number(value) > 999) {
        callback(new Error('预计巡防时长需在1到999分钟之间'))
        return
      }
      callback()
    },
    validateNavigationHeight(rule, value, callback) {
      if (value === undefined || value === null || value === '') {
        callback()
        return
      }
      if (Number(value) < 0 || Number(value) > 9999.99) {
        callback(new Error('航行高度需在0到9999.99米之间'))
        return
      }
      callback()
    },
    formatNavigationHeight(value) {
      if (value === undefined || value === null || value === '') {
        return '-'
      }
      return `${value} 米`
    },
    formatDuration(value) {
      if (value === undefined || value === null || value === '') {
        return '-'
      }
      return `${value} 分钟`
    },
    handleDetail(row) {
      this.detailOpen = true
      this.detailLoading = true
      this.detailData = {
        routePointsJson: []
      }
      this.taskHistory = []
      this.taskTotal = 0
      this.taskQuery = {
        pageNum: 1,
        pageSize: 5,
        routeId: row.routeId
      }
      getRoute(row.routeId).then(response => {
        this.detailData = response.data
        this.detailLoading = false
      }).catch(() => {
        this.detailLoading = false
      })
      this.getTaskHistory()
    },
    getTaskHistory() {
      if (!this.taskQuery.routeId) {
        return
      }
      this.taskLoading = true
      listTask({
        pageNum: this.taskQuery.pageNum,
        pageSize: this.taskQuery.pageSize,
        routeId: this.taskQuery.routeId
      }).then(response => {
        this.taskHistory = response.rows || []
        this.taskTotal = response.total || 0
        this.taskLoading = false
      }).catch(() => {
        this.taskLoading = false
      })
    },
    taskStatusMeta(status) {
      return findStatusMeta(TASK_STATUS_OPTIONS, status)
    }
  }
}
</script>

<style scoped lang="scss">
.route-editor {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(320px, 1fr);
  gap: 18px;
}

.route-form {
  padding: 18px;
  border-radius: 8px;
  background: linear-gradient(180deg, #f7fbff, #eef4fb);
}

.number-field {
  display: flex;
  align-items: center;
  gap: 10px;
}

.number-field .el-input-number {
  flex: 1;
  width: 100%;
}

.number-unit {
  flex: 0 0 38px;
  color: #606266;
}

.route-name-link {
  padding: 0;
  white-space: normal;
  text-align: left;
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

@media (max-width: 1100px) {
  .route-editor {
    grid-template-columns: 1fr;
  }
}
</style>
