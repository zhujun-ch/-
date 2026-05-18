<template>
  <div class="dashboard-content">
    <section class="page-title">
      <div>
        <p class="eyebrow">环卫作业中心</p>
        <h2>{{ pageTitle }}</h2>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增工人</el-button>
    </section>

    <section class="overview-grid">
      <div class="metric-card">
        <span class="metric-icon blue"><i class="el-icon-user"></i></span>
        <div>
          <p class="metric-value">{{ statsData.total }}</p>
          <p class="metric-label">环卫工人总数</p>
        </div>
      </div>
      <div class="metric-card">
        <span class="metric-icon green"><i class="el-icon-check"></i></span>
        <div>
          <p class="metric-value">{{ statsData.working }}</p>
          <p class="metric-label">在职人数</p>
        </div>
      </div>
      <div class="metric-card">
        <span class="metric-icon amber"><i class="el-icon-time"></i></span>
        <div>
          <p class="metric-value">{{ statsData.onLeave }}</p>
          <p class="metric-label">请假中/假期中</p>
        </div>
      </div>
      <div class="metric-card">
        <span class="metric-icon red"><i class="el-icon-warning-outline"></i></span>
        <div>
          <p class="metric-value">{{ statsData.offDuty }}</p>
          <p class="metric-label">离职/停用</p>
        </div>
      </div>
    </section>

    <section v-if="currentView === 'stats'" class="analytics-grid">
      <div class="panel">
        <div class="panel-header">
          <h3>在职状态</h3>
          <span class="chart-badge"><i class="el-icon-pie-chart"></i> Apache ECharts</span>
        </div>
        <div ref="statusChart" class="chart-canvas"></div>
        <div class="split-row">
          <span>在职 {{ statsData.working }}</span>
          <span>假期中 {{ statsData.onLeave }}</span>
          <span>离职 {{ statsData.offDuty }}</span>
        </div>
      </div>
      <div class="panel">
        <div class="panel-header">
          <h3>性别结构</h3>
          <span class="chart-badge"><i class="el-icon-data-analysis"></i> Apache ECharts</span>
        </div>
        <div ref="genderChart" class="chart-canvas"></div>
        <div class="ratio-list compact">
          <div>
            <span>男</span>
            <strong>{{ genderStats.male }}</strong>
          </div>
          <div>
            <span>女</span>
            <strong>{{ genderStats.female }}</strong>
          </div>
        </div>
      </div>
    </section>

    <section v-else-if="currentView === 'schedule'" class="schedule-workbench">
      <section class="toolbar schedule-toolbar">
        <el-date-picker
          v-model="attendanceDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择考勤日期"
          class="date-filter"
          @change="fetchAttendanceData"
        />
        <el-input
          v-model="attendanceKeyword"
          placeholder="查询具体考勤人员"
          prefix-icon="el-icon-search"
          clearable
          class="search-input"
          @input="fetchAttendanceData"
        />
        <el-select v-model="attendanceStatus" placeholder="全部考勤状态" clearable class="status-filter" @change="fetchAttendanceData">
          <el-option label="正常" value="NORMAL" />
          <el-option label="迟到" value="LATE" />
          <el-option label="缺勤" value="ABSENT" />
        </el-select>
        <el-button icon="el-icon-refresh" @click="refreshSchedule">刷新</el-button>
      </section>

      <section class="attendance-summary">
        <div class="summary-card">
          <span>应考勤</span>
          <strong>{{ attendanceStats.workerTotal }}</strong>
        </div>
        <div class="summary-card success">
          <span>已考勤</span>
          <strong>{{ attendanceStats.checkedIn }}</strong>
        </div>
        <div class="summary-card warning">
          <span>未考勤</span>
          <strong>{{ attendanceStats.notCheckedIn }}</strong>
        </div>
        <div class="summary-card">
          <span>出勤率</span>
          <strong>{{ attendanceStats.attendanceRate }}%</strong>
        </div>
      </section>

      <section class="data-table">
        <div class="panel-header">
          <h3>查询结果</h3>
          <span>{{ queryAttendanceRecords.length }} 人</span>
        </div>
        <el-table
          :data="queryAttendanceRecords"
          stripe
          v-loading="attendanceLoading"
          style="width: 100%"
          :header-cell-style="{ background: '#f7f9fc', color: '#334155' }"
        >
          <el-table-column prop="workerName" label="姓名" width="110" />
          <el-table-column prop="phone" label="联系电话" width="140" />
          <el-table-column prop="toiletName" label="保洁公厕" min-width="150" show-overflow-tooltip />
          <el-table-column prop="workDate" label="日期" width="120" />
          <el-table-column prop="checkInTime" label="考勤时间" width="180">
            <template slot-scope="scope">{{ scope.row.checkInTime || '-' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template slot-scope="scope">
              <el-tag :type="attendanceStatusMeta(scope.row.status).type" size="small">
                {{ scope.row.statusText || attendanceStatusMeta(scope.row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="note" label="备注" min-width="160" show-overflow-tooltip />
          <el-table-column v-if="isAdminRole" label="操作" width="100" fixed="right">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="openAttendanceEdit(scope.row)">修改</el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <section class="schedule-grid">
        <div class="panel">
          <div class="panel-header">
            <h3>快速考勤</h3>
            <span>{{ isAdminRole ? attendanceDate : '仅管理员可操作' }}</span>
          </div>
          <el-table
            :data="scheduleWorkers"
            stripe
            v-loading="loading"
            style="width: 100%"
            :header-cell-style="{ background: '#f7f9fc', color: '#334155' }"
          >
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="toiletName" label="保洁公厕" min-width="150" show-overflow-tooltip />
            <el-table-column prop="cleaningTime" label="清洁时间" width="125" />
            <el-table-column v-if="isAdminRole" label="操作" width="250">
              <template slot-scope="scope">
                <el-button
                  type="text"
                  size="small"
                  :loading="attendanceActionLoading === `normal-${scope.row.id}`"
                  @click="quickCheckIn(scope.row, 'NORMAL')"
                >正常</el-button>
                <el-button
                  type="text"
                  size="small"
                  :loading="attendanceActionLoading === `late-${scope.row.id}`"
                  @click="quickCheckIn(scope.row, 'LATE')"
                >迟到</el-button>
                <el-button
                  type="text"
                  size="small"
                  :loading="attendanceActionLoading === `absent-${scope.row.id}`"
                  @click="quickCheckIn(scope.row, 'ABSENT')"
                >缺勤</el-button>
              </template>
            </el-table-column>
            <template slot="empty">
              <el-empty description="暂无未考勤人员" :image-size="70" />
            </template>
          </el-table>
        </div>

        <div class="panel">
          <div class="panel-header">
            <h3>公厕保洁排布</h3>
            <span>{{ assignedToiletCount }} 个公厕</span>
          </div>
          <div class="schedule-list">
            <div v-for="worker in schedulePreview" :key="worker.id || worker.name">
              <strong>{{ worker.name || '-' }}</strong>
              <span>{{ worker.toiletName || '未分配公厕' }}</span>
              <em>{{ worker.cleaningTime || '未设置时间' }}</em>
            </div>
            <el-empty v-if="schedulePreview.length === 0" description="暂无保洁排布" :image-size="70" />
          </div>
        </div>
      </section>
    </section>

    <template v-else>
      <section class="toolbar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索姓名、电话、地址"
          prefix-icon="el-icon-search"
          clearable
          class="search-input"
          @input="handleSearch"
        />
        <el-select v-model="filterStatus" placeholder="全部状态" clearable class="status-filter" @change="handleFilter">
          <el-option label="在职" :value="1" />
          <el-option label="假期中" :value="2" />
          <el-option label="离职" :value="0" />
        </el-select>
        <el-button icon="el-icon-refresh" @click="fetchWorkers">刷新</el-button>
      </section>

      <section class="data-table">
        <el-table
          :data="pagedWorkers"
          stripe
          style="width: 100%"
          v-loading="loading"
          :header-cell-style="{ background: '#f7f9fc', color: '#334155' }"
        >
          <el-table-column label="序号" width="70">
            <template slot-scope="scope">
              {{ (pagination.current - 1) * pagination.pageSize + scope.$index + 1 }}
            </template>
          </el-table-column>
          <el-table-column prop="id" label="工号" width="80" />
          <el-table-column prop="name" label="姓名" width="110" />
          <el-table-column prop="age" label="年龄" width="80" />
          <el-table-column prop="gender" label="性别" width="80" />
          <el-table-column prop="phone" label="联系电话" width="140" />
          <el-table-column prop="idCard" label="身份证号" width="190" />
          <el-table-column prop="address" label="负责区域/地址" min-width="190" show-overflow-tooltip />
          <el-table-column prop="toiletName" label="保洁公厕" min-width="150" show-overflow-tooltip />
          <el-table-column prop="cleaningTime" label="清洁时间" width="125" />
          <el-table-column label="今日考勤" width="110">
            <template slot-scope="scope">
              <el-tag :type="scope.row.attendanceToday === 1 ? 'success' : 'warning'" size="small">
                {{ scope.row.attendanceToday === 1 ? '已考勤' : '未考勤' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="entryDate" label="入职日期" width="120">
            <template slot-scope="scope">{{ formatDate(scope.row.entryDate) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="statusMeta(scope.row.status).type" size="small">
                {{ statusMeta(scope.row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="170">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
              <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="text" size="small" class="danger-link" @click="handleDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :current-page.sync="pagination.current"
          :page-size.sync="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredWorkers.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </section>
    </template>

    <el-dialog title="环卫工人详情" :visible.sync="detailDialogVisible" width="640px">
      <el-descriptions :column="2" border v-if="currentWorker">
        <el-descriptions-item label="工号">{{ currentWorker.id }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentWorker.name }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ currentWorker.age }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentWorker.gender }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentWorker.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号" :span="2">{{ currentWorker.idCard }}</el-descriptions-item>
        <el-descriptions-item label="负责区域/地址" :span="2">{{ currentWorker.address }}</el-descriptions-item>
        <el-descriptions-item label="保洁公厕">{{ currentWorker.toiletName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="清洁时间">{{ currentWorker.cleaningTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="今日考勤">
          <el-tag :type="currentWorker.attendanceToday === 1 ? 'success' : 'warning'">
            {{ currentWorker.attendanceToday === 1 ? '已考勤' : '未考勤' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ formatDate(currentWorker.entryDate) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusMeta(currentWorker.status).type">
            {{ statusMeta(currentWorker.status).label }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog title="修改考勤" :visible.sync="attendanceEditDialogVisible" width="420px" @close="resetAttendanceEdit">
      <el-form :model="attendanceEditForm" label-width="90px">
        <el-form-item label="姓名">
          <span>{{ attendanceEditForm.workerName || '-' }}</span>
        </el-form-item>
        <el-form-item label="日期">
          <span>{{ attendanceEditForm.workDate || '-' }}</span>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="attendanceEditForm.status" class="full-input">
            <el-option label="正常" value="NORMAL" />
            <el-option label="迟到" value="LATE" />
            <el-option label="缺勤" value="ABSENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="attendanceEditForm.note" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="attendanceEditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="attendanceEditLoading" @click="submitAttendanceEdit">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog :title="isEdit ? '编辑环卫工人' : '新增环卫工人'" :visible.sync="formDialogVisible" width="560px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="form.age" :min="18" :max="70" class="full-input" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" placeholder="请选择性别" class="full-input">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="负责区域/地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入负责区域或住址" />
        </el-form-item>
        <el-form-item label="保洁公厕" prop="toiletName">
          <el-input v-model="form.toiletName" placeholder="请输入对应保洁公厕" />
        </el-form-item>
        <el-form-item label="清洁时间" prop="cleaningTime">
          <el-input v-model="form.cleaningTime" placeholder="例如 06:30-08:30" />
        </el-form-item>
        <el-form-item label="今日考勤" prop="attendanceToday">
          <el-switch v-model="form.attendanceToday" :active-value="1" :inactive-value="0" active-text="已考勤" inactive-text="未考勤" />
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="form.entryDate" type="date" value-format="yyyy-MM-dd" placeholder="请选择入职日期" class="full-input" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" class="full-input">
            <el-option label="在职" :value="1" />
            <el-option label="假期中" :value="2" />
          <el-option label="离职" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from 'echarts'

const todayString = () => {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

const emptyForm = () => ({
  id: null,
  name: '',
  age: 25,
  gender: '男',
  phone: '',
  idCard: '',
  address: '',
  toiletName: '',
  cleaningTime: '',
  attendanceToday: 0,
  entryDate: '',
  status: 1
})

export default {
  name: 'SanitationDashboard',
  data() {
    return {
      statusChart: null,
      genderChart: null,
      chartRenderTimer: null,
      currentView: 'list',
      searchKeyword: '',
      filterStatus: '',
      loading: false,
      workers: [],
      attendanceDate: todayString(),
      attendanceKeyword: '',
      attendanceStatus: '',
      attendanceLoading: false,
      attendanceActionLoading: '',
      attendanceRecords: [],
      queryAttendanceRecords: [],
      currentUserRole: '',
      attendanceEditDialogVisible: false,
      attendanceEditLoading: false,
      attendanceEditForm: {
        workerId: null,
        workerName: '',
        workDate: '',
        status: 'NORMAL',
        note: ''
      },
      attendanceStats: {
        workerTotal: 0,
        checkedIn: 0,
        notCheckedIn: 0,
        late: 0,
        absent: 0,
        normal: 0,
        attendanceRate: 0
      },
      statsData: {
        total: 0,
        working: 0,
        offDuty: 0,
        onLeave: 0,
        newThisMonth: 0,
        attendedToday: 0,
        notAttendedToday: 0
      },
      pagination: {
        current: 1,
        pageSize: 10
      },
      detailDialogVisible: false,
      currentWorker: null,
      formDialogVisible: false,
      isEdit: false,
      submitLoading: false,
      form: emptyForm(),
      rules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
        address: [{ required: true, message: '请输入负责区域或住址', trigger: 'blur' }],
        toiletName: [{ required: true, message: '请输入对应保洁公厕', trigger: 'blur' }],
        cleaningTime: [{ required: true, message: '请输入清洁时间', trigger: 'blur' }],
        entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      }
    }
  },
  computed: {
    pageTitle() {
      if (this.currentView === 'stats') return '数据统计'
      if (this.currentView === 'schedule') return '排班考勤'
      return '人员台账'
    },
    filteredWorkers() {
      const keyword = this.searchKeyword.trim().toLowerCase()
      return this.workers.filter(worker => {
        const matchKeyword = !keyword || [worker.name, worker.phone, worker.address, worker.toiletName].some(value =>
          String(value || '').toLowerCase().includes(keyword)
        )
        const matchStatus = this.filterStatus === '' || this.filterStatus === null || worker.status === this.filterStatus
        return matchKeyword && matchStatus
      })
    },
    pagedWorkers() {
      const start = (this.pagination.current - 1) * this.pagination.pageSize
      return this.filteredWorkers.slice(start, start + this.pagination.pageSize)
    },
    workingRate() {
      if (!this.statsData.total) return 0
      return Math.round((this.statsData.working / this.statsData.total) * 100)
    },
    attendanceRate() {
      if (!this.statsData.total) return 0
      return Math.round((this.statsData.attendedToday / this.statsData.total) * 100)
    },
    genderStats() {
      return {
        male: this.workers.filter(worker => worker.gender === '男').length,
        female: this.workers.filter(worker => worker.gender === '女').length
      }
    },
    assignedToiletCount() {
      return new Set(this.workers.map(worker => worker.toiletName).filter(Boolean)).size
    },
    schedulePreview() {
      return this.workers
        .filter(worker => worker.status === 1 && (worker.toiletName || worker.cleaningTime))
        .slice(0, 6)
    },
    scheduleWorkers() {
      return this.workers.filter(worker => worker.status === 1 && !this.hasAttendance(worker))
    },
    isAdminRole() {
      return this.currentUserRole === 'ADMIN'
    }
  },
  created() {
    this.initCurrentUser()
    this.updateViewFromRoute()
    this.fetchWorkers()
    if (this.currentView === 'schedule') {
      this.fetchAttendanceData()
    }
  },
  watch: {
    '$route'() {
      this.updateViewFromRoute()
      if (this.currentView === 'schedule') {
        this.fetchAttendanceData()
      }
    },
    workers: {
      handler() {
        if (this.currentView === 'stats') {
          this.scheduleStatsChartRender()
        }
      },
      deep: true
    }
  },
  mounted() {
    window.addEventListener('resize', this.handleChartResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleChartResize)
    if (this.chartRenderTimer) {
      clearTimeout(this.chartRenderTimer)
      this.chartRenderTimer = null
    }
    this.disposeCharts()
  },
  methods: {
    initCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (!userInfo) return
      try {
        const parsed = JSON.parse(userInfo)
        this.currentUserRole = parsed.role || ''
      } catch (error) {
        this.currentUserRole = ''
      }
    },
    updateViewFromRoute() {
      this.currentView = (this.$route.meta && this.$route.meta.view) || 'list'
      if (this.currentView === 'stats') {
        this.scheduleStatsChartRender()
      } else {
        this.disposeCharts()
      }
    },
    async fetchWorkers() {
      this.loading = true
      try {
        const res = await this.$http.get('/api/workers')
        const payload = res.data || res
        this.workers = Array.isArray(payload.list) ? payload.list : Array.isArray(payload) ? payload : []
        this.updateStats()
        if (this.currentView === 'stats') {
          this.scheduleStatsChartRender()
        }
        if (this.currentView === 'schedule') {
          this.fetchAttendanceData()
        }
      } catch (error) {
        this.$message.error(error.response?.data?.message || '获取工人列表失败')
      } finally {
        this.loading = false
      }
    },
    async fetchAttendanceData() {
      if (!this.attendanceDate) {
        this.attendanceDate = todayString()
      }
      this.attendanceLoading = true
      try {
        const params = {
          workDate: this.attendanceDate,
          workerName: this.attendanceKeyword || undefined,
          status: this.attendanceStatus || undefined
        }
        const [statsRes, allListRes, queryListRes] = await Promise.all([
          this.$http.get('/api/attendance/stats', { params: { workDate: this.attendanceDate } }),
          this.$http.get('/api/attendance', { params: { workDate: this.attendanceDate } }),
          this.$http.get('/api/attendance', { params })
        ])
        this.attendanceStats = { ...this.attendanceStats, ...((statsRes && statsRes.data) || statsRes || {}) }
        const allPayload = (allListRes && allListRes.data) || allListRes || {}
        const queryPayload = (queryListRes && queryListRes.data) || queryListRes || {}
        this.attendanceRecords = Array.isArray(allPayload.list) ? allPayload.list : Array.isArray(allPayload) ? allPayload : []
        this.queryAttendanceRecords = Array.isArray(queryPayload.list) ? queryPayload.list : Array.isArray(queryPayload) ? queryPayload : []
      } catch (error) {
        this.$message.error(error.response?.data?.message || '获取考勤数据失败')
      } finally {
        this.attendanceLoading = false
      }
    },
    hasAttendance(worker) {
      return this.attendanceRecords.some(record => record.workerId === worker.id)
    },
    async refreshSchedule() {
      await this.fetchWorkers()
      await this.fetchAttendanceData()
    },
    async quickCheckIn(worker, status) {
      if (!this.isAdminRole) {
        this.$message.warning('仅管理员可操作快速考勤')
        return
      }
      const statusTextMap = {
        NORMAL: '正常',
        LATE: '迟到',
        ABSENT: '缺勤'
      }
      const actionKeyMap = {
        NORMAL: 'normal',
        LATE: 'late',
        ABSENT: 'absent'
      }
      const statusText = statusTextMap[status] || '正常'
      this.attendanceActionLoading = `${actionKeyMap[status] || 'normal'}-${worker.id}`
      try {
        const payload = {
          workerId: worker.id,
          workDate: this.attendanceDate,
          status,
          note: `快速考勤-${statusText}`
        }
        const request = status === 'ABSENT'
          ? this.$http.post('/api/attendance/absent', payload)
          : this.$http.post('/api/attendance/check-in', payload)
        await request
        this.$message.success(`${worker.name} 已${statusText}考勤`)
        await this.refreshSchedule()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '快速考勤失败')
      } finally {
        this.attendanceActionLoading = ''
      }
    },
    async cancelAttendance(worker) {
      this.attendanceActionLoading = `cancel-${worker.id}`
      try {
        await this.$confirm(`确定取消「${worker.name}」${this.attendanceDate} 的考勤吗？`, '取消考勤', {
          confirmButtonText: '取消考勤',
          cancelButtonText: '返回',
          type: 'warning'
        })
        await this.$http.post('/api/attendance/cancel', {
          workerId: worker.id,
          workDate: this.attendanceDate
        })
        this.$message.success(`${worker.name} 已取消考勤`)
        await this.refreshSchedule()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.response?.data?.message || '取消考勤失败')
        }
      } finally {
        this.attendanceActionLoading = ''
      }
    },
    openAttendanceEdit(row) {
      if (!this.isAdminRole) {
        this.$message.warning('仅管理员可修改考勤')
        return
      }
      this.attendanceEditForm = {
        workerId: row.workerId,
        workerName: row.workerName,
        workDate: row.workDate,
        status: row.status || 'NORMAL',
        note: row.note || ''
      }
      this.attendanceEditDialogVisible = true
    },
    resetAttendanceEdit() {
      this.attendanceEditLoading = false
      this.attendanceEditForm = {
        workerId: null,
        workerName: '',
        workDate: '',
        status: 'NORMAL',
        note: ''
      }
    },
    async submitAttendanceEdit() {
      if (!this.isAdminRole) {
        this.$message.warning('仅管理员可修改考勤')
        return
      }
      this.attendanceEditLoading = true
      try {
        await this.$http.post('/api/attendance/status', {
          workerId: this.attendanceEditForm.workerId,
          workDate: this.attendanceEditForm.workDate,
          status: this.attendanceEditForm.status,
          note: this.attendanceEditForm.note
        })
        this.$message.success('考勤状态已更新')
        this.attendanceEditDialogVisible = false
        await this.refreshSchedule()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '修改考勤失败')
      } finally {
        this.attendanceEditLoading = false
      }
    },
    updateStats() {
      const now = new Date()
      this.statsData.total = this.workers.length
      this.statsData.working = this.workers.filter(worker => worker.status === 1).length
      this.statsData.onLeave = this.workers.filter(worker => worker.status === 2).length
      this.statsData.offDuty = this.workers.filter(worker => worker.status === 0).length
      this.statsData.attendedToday = this.workers.filter(worker => worker.attendanceToday === 1).length
      this.statsData.notAttendedToday = this.workers.length - this.statsData.attendedToday
      this.statsData.newThisMonth = this.workers.filter(worker => {
        if (!worker.entryDate) return false
        const entry = new Date(worker.entryDate)
        return entry.getFullYear() === now.getFullYear() && entry.getMonth() === now.getMonth()
      }).length
    },
    scheduleStatsChartRender(retryCount = 6) {
      if (this.chartRenderTimer) {
        clearTimeout(this.chartRenderTimer)
      }
      this.$nextTick(() => {
        this.chartRenderTimer = setTimeout(() => {
          this.renderStatsCharts(retryCount)
        }, 40)
      })
    },
    renderStatsCharts(retryCount = 0) {
      if (this.currentView !== 'stats') return

      const statusContainer = this.$refs.statusChart
      const genderContainer = this.$refs.genderChart
      if (!statusContainer || !genderContainer) return

      const waitingForLayout = [statusContainer, genderContainer].some(container =>
        !container.clientWidth || !container.clientHeight
      )
      if (waitingForLayout) {
        if (retryCount > 0) {
          this.chartRenderTimer = setTimeout(() => this.renderStatsCharts(retryCount - 1), 80)
        }
        return
      }

      this.statusChart = this.statusChart || echarts.init(statusContainer)
      this.genderChart = this.genderChart || echarts.init(genderContainer)
      this.statusChart.resize()
      this.genderChart.resize()

      this.statusChart.setOption({
        color: ['#20b486', '#f59e0b', '#94a3b8'],
        tooltip: { trigger: 'item' },
        series: [{
          type: 'pie',
          radius: ['52%', '72%'],
          center: ['50%', '48%'],
          avoidLabelOverlap: true,
          label: {
            formatter: '{b}\n{c}人',
            color: '#334155',
            fontSize: 12
          },
          labelLine: { length: 12, length2: 10 },
          data: [
            { value: this.statsData.working, name: '在职' },
            { value: this.statsData.onLeave, name: '请假中' },
            { value: this.statsData.offDuty, name: '离职' }
          ]
        }]
      })

      this.genderChart.setOption({
        color: ['#2563eb', '#ef476f'],
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 24, right: 12, top: 12, bottom: 24 },
        xAxis: {
          type: 'category',
          data: ['男', '女'],
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#cbd5e1' } },
          axisLabel: { color: '#475569' }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#e2e8f0' } },
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#64748b' }
        },
        series: [{
          type: 'bar',
          barWidth: 42,
          itemStyle: { borderRadius: [10, 10, 0, 0] },
          label: { show: true, position: 'top', color: '#334155' },
          data: [
            { value: this.genderStats.male },
            { value: this.genderStats.female }
          ]
        }]
      })
    },
    handleChartResize() {
      if (this.currentView === 'stats') {
        this.scheduleStatsChartRender(2)
      }
    },
    disposeCharts() {
      if (this.chartRenderTimer) {
        clearTimeout(this.chartRenderTimer)
        this.chartRenderTimer = null
      }
      if (this.statusChart) {
        this.statusChart.dispose()
        this.statusChart = null
      }
      if (this.genderChart) {
        this.genderChart.dispose()
        this.genderChart = null
      }
    },
    statusMeta(status) {
      if (status === 1) return { label: '在职', type: 'success' }
      if (status === 2) return { label: '假期中', type: 'warning' }
      return { label: '离职', type: 'info' }
    },
    attendanceStatusMeta(status) {
      const map = {
        NORMAL: { label: '正常', type: 'success' },
        LATE: { label: '迟到', type: 'warning' },
        ABSENT: { label: '缺勤', type: 'danger' }
      }
      return map[status] || { label: '未考勤', type: 'info' }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      return new Date(dateStr).toLocaleDateString('zh-CN')
    },
    handleSearch() {
      this.pagination.current = 1
    },
    handleFilter() {
      this.pagination.current = 1
    },
    handleSizeChange(size) {
      this.pagination.pageSize = size
      this.pagination.current = 1
    },
    handleCurrentChange(page) {
      this.pagination.current = page
    },
    handleView(row) {
      this.currentWorker = row
      this.detailDialogVisible = true
    },
    handleAdd() {
      this.isEdit = false
      this.form = emptyForm()
      this.formDialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...emptyForm(), ...row }
      this.formDialogVisible = true
    },
    resetForm() {
      this.$refs.formRef && this.$refs.formRef.resetFields()
      this.form = emptyForm()
    },
    submitForm() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.submitLoading = true
        try {
          if (this.isEdit) {
            await this.$http.put('/api/workers', this.form)
          } else {
            await this.$http.post('/api/workers', this.form)
          }
          this.$message.success(this.isEdit ? '编辑成功' : '新增成功')
          this.formDialogVisible = false
          this.fetchWorkers()
        } catch (error) {
          this.$message.error(error.response?.data?.message || '保存失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    async handleDelete(row) {
      try {
        await this.$confirm(`确定删除环卫工人「${row.name}」吗？`, '删除确认', {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$http.delete(`/api/workers/${row.id}`)
        this.$message.success('删除成功')
        this.fetchWorkers()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.response?.data?.message || '删除失败')
        }
      }
    }
  }
}
</script>

<style scoped>
.dashboard-content {
  min-height: calc(100vh - 60px);
  background: #f5f7fb;
}

.page-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.eyebrow {
  color: #64748b;
  font-size: 13px;
  margin-bottom: 6px;
}

.page-title h2 {
  margin: 0;
  color: #14213d;
  font-size: 24px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.metric-card,
.panel,
.toolbar,
.data-table {
  background: #fff;
  border: 1px solid #e6edf5;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
}

.metric-icon {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 21px;
}

.blue { background: #2563eb; }
.green { background: #20b486; }
.amber { background: #f59e0b; }
.red { background: #ef4444; }

.metric-value {
  margin: 0;
  color: #0f172a;
  font-size: 26px;
  font-weight: 700;
}

.metric-label {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 13px;
}

.toolbar {
  display: flex;
  gap: 12px;
  padding: 14px;
  margin-bottom: 16px;
}

.search-input {
  max-width: 360px;
}

.status-filter {
  width: 160px;
}

.date-filter {
  width: 170px;
}

.data-table {
  padding: 16px;
}

.data-table .el-pagination {
  margin-top: 16px;
  text-align: right;
}

.danger-link {
  color: #ef4444;
}

.analytics-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.schedule-workbench {
  display: grid;
  gap: 16px;
}

.schedule-toolbar {
  flex-wrap: wrap;
  margin-bottom: 0;
}

.attendance-summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.summary-card {
  background: #fff;
  border: 1px solid #e6edf5;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
  padding: 16px;
}

.summary-card span {
  display: block;
  color: #64748b;
  font-size: 13px;
  margin-bottom: 8px;
}

.summary-card strong {
  color: #0f172a;
  font-size: 26px;
}

.summary-card.success strong { color: #20b486; }
.summary-card.warning strong { color: #f59e0b; }
.summary-card.danger strong { color: #ef4444; }

.schedule-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(320px, 0.8fr);
  gap: 16px;
}

.panel {
  padding: 18px;
}

.panel-header,
.split-row,
.ratio-list {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-header {
  margin-bottom: 16px;
}

.panel-header h3 {
  margin: 0;
  color: #14213d;
  font-size: 16px;
}

.panel-header span,
.split-row {
  color: #64748b;
  font-size: 13px;
}

.chart-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #2563eb;
  font-size: 12px;
  font-weight: 600;
}

.chart-canvas {
  width: 100%;
  height: 260px;
}

.split-row {
  margin-top: 14px;
}

.ratio-list {
  gap: 16px;
  margin-top: 14px;
}

.ratio-list div {
  flex: 1;
  padding: 18px;
  border-radius: 8px;
  background: #f8fafc;
  text-align: center;
}

.ratio-list span {
  display: block;
  color: #64748b;
  margin-bottom: 8px;
}

.ratio-list strong {
  color: #0f172a;
  font-size: 28px;
}

.ratio-list.compact div {
  padding: 14px;
}

.ratio-list.compact strong {
  font-size: 24px;
}

.schedule-list {
  display: grid;
  gap: 10px;
}

.schedule-list div {
  display: grid;
  grid-template-columns: 80px 1fr 100px;
  gap: 10px;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f8fafc;
}

.schedule-list strong { color: #0f172a; }
.schedule-list span { color: #334155; }
.schedule-list em { color: #64748b; font-style: normal; text-align: right; }

.full-input {
  width: 100%;
}

@media (max-width: 1100px) {
  .overview-grid,
  .attendance-summary,
  .schedule-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .page-title,
  .toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .overview-grid,
  .analytics-grid,
  .attendance-summary,
  .schedule-grid {
    grid-template-columns: 1fr;
  }

  .search-input,
  .status-filter,
  .date-filter {
    width: 100%;
    max-width: none;
  }
}
</style>
