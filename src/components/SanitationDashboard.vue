<template>
  <div class="dashboard-container">
    <!-- 顶部导航 -->
    <header class="top-header">
      <div class="header-left">
        <i class="icon iconfont icon-guanliyu"></i>
        <span class="system-title">环卫管理系统</span>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleDropdownCommand" trigger="click">
          <div class="user-info-dropdown">
            <i class="icon iconfont icon-zhanghu"></i>
            <span>{{ username }}</span>
            <i class="el-icon-arrow-down el-icon--right"></i>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">
              <i class="icon iconfont icon-zhanghu"></i> 个人信息
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <i class="icon iconfont icon-mima"></i> 修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <i class="icon iconfont icon-tuichu"></i> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <div class="main-content">
      <!-- 左侧菜单 -->
      <aside class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home">
            <template slot="title">
            <i class="icon iconfont icon-shouye"></i>
            <span>首页</span>
            </template>
          </el-menu-item>
          <el-submenu index="worker">
            <template slot="title">
              <i class="icon iconfont icon-guanliyu"></i>
              <span>员工管理</span>
            </template>
            <el-menu-item index="/home" @click="switchView('list')">员工列表</el-menu-item>
            <el-menu-item index="/home" @click="handleAdd">新增员工</el-menu-item>
            <el-menu-item index="/home" @click="switchView('stats')">员工统计</el-menu-item>
          </el-submenu>
          <el-submenu index="system">
            <template slot="title">
              <i class="icon iconfont icon-shezhi"></i>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/user">用户管理</el-menu-item>
          </el-submenu>
        </el-menu>
      </aside>

      <!-- 内容区域 -->
      <main class="content-area">
        <!-- 统计卡片 -->
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon blue">
              <i class="icon iconfont icon-guanliyu"></i>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statsData.total }}</p>
              <p class="stat-label">总人数</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon green">
              <i class="icon iconfont icon-zhuangtai"></i>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statsData.working }}</p>
              <p class="stat-label">在职</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon orange">
              <i class="icon iconfont icon-weizhi"></i>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statsData.offDuty }}</p>
              <p class="stat-label">离职</p>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon purple">
              <i class="icon iconfont icon-jihuashijian"></i>
            </div>
            <div class="stat-info">
              <p class="stat-value">{{ statsData.newThisMonth }}</p>
              <p class="stat-label">本月新增</p>
            </div>
          </div>
        </div>

        <!-- 搜索和筛选 - 仅列表视图显示 -->
        <div class="toolbar" v-if="currentView === 'list'">
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <i class="icon iconfont icon-jia"></i>
            新增
          </el-button>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索姓名..."
            prefix-icon="el-icon-search"
            class="search-input"
            @input="handleSearch"
          ></el-input>
          <el-select v-model="filterStatus" placeholder="筛选状态" class="status-filter" @change="handleFilter">
            <el-option label="全部" value=""></el-option>
            <el-option label="在职" :value="1"></el-option>
            <el-option label="离职" :value="0"></el-option>
          </el-select>
          <el-button type="primary" @click="fetchWorkers" class="refresh-btn">
            <i class="icon iconfont icon-shuaxin"></i>
            刷新
          </el-button>
        </div>

        <!-- 数据表格 - 仅列表视图显示 -->
        <div class="data-table" v-if="currentView === 'list'">
          <el-table
            :data="filteredWorkers"
            stripe
            border
            style="width: 100%"
            v-loading="loading"
            :header-cell-style="{ background: '#f5f7fa', color: '#333' }"
          >
            <el-table-column prop="id" label="ID" width="80"></el-table-column>
            <el-table-column prop="name" label="姓名" width="100"></el-table-column>
            <el-table-column prop="age" label="年龄" width="80"></el-table-column>
            <el-table-column prop="gender" label="性别" width="80"></el-table-column>
            <el-table-column prop="phone" label="联系电话" width="140"></el-table-column>
            <el-table-column prop="idCard" label="身份证号" width="180"></el-table-column>
            <el-table-column prop="address" label="地址" min-width="200"></el-table-column>
            <el-table-column prop="entryDate" label="入职日期" width="120">
              <template slot-scope="scope">
                {{ formatDate(scope.row.entryDate) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                  {{ scope.row.status === 1 ? '在职' : '离职' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" width="150">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
                <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
                <el-button type="text" size="small" style="color: #F56C6C;" @click="handleDelete(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 总条数 - 仅列表视图显示 -->
        <div class="total-info" v-if="currentView === 'list'">
          <span>共 {{ pagination.total }} 条</span>
        </div>

        <!-- 统计图表视图 -->
        <div class="stats-chart" v-if="currentView === 'stats'">
          <h3>员工统计</h3>
          <div class="chart-container">
            <div class="chart-item">
              <div id="genderChart" style="width: 400px; height: 300px;"></div>
            </div>
            <div class="chart-item">
              <div id="statusChart" style="width: 400px; height: 300px;"></div>
            </div>
          </div>
        </div>
      </main>
    </div>

    <!-- 查看详情弹窗 -->
    <el-dialog title="环卫工人详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border v-if="currentWorker">
        <el-descriptions-item label="姓名">{{ currentWorker.name }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ currentWorker.age }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentWorker.gender }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentWorker.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号" :span="2">{{ currentWorker.idCard }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ currentWorker.address }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ formatDate(currentWorker.entryDate) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentWorker.status === 1 ? 'success' : 'info'">
            {{ currentWorker.status === 1 ? '在职' : '离职' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 编辑环卫工人弹窗 -->
    <el-dialog title="编辑环卫工人" :visible.sync="editDialogVisible" width="500px" @close="resetEditForm">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="editForm.age" :min="18" :max="70" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="editForm.gender" placeholder="请选择性别" style="width: 100%;">
            <el-option label="男" value="男"></el-option>
            <el-option label="女" value="女"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="editForm.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="editForm.address" placeholder="请输入地址"></el-input>
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="editForm.entryDate" type="date" placeholder="选择入职日期" style="width: 100%;" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="editForm.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="在职" :value="1"></el-option>
            <el-option label="离职" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitLoading">确定</el-button>
      </span>
    </el-dialog>

    <!-- 新增环卫工人弹窗 -->
    <el-dialog title="新增环卫工人" :visible.sync="addDialogVisible" width="500px" @close="resetAddForm">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="addForm.age" :min="18" :max="70" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="addForm.gender" placeholder="请选择性别" style="width: 100%;">
            <el-option label="男" value="男"></el-option>
            <el-option label="女" value="女"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addForm.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="addForm.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="addForm.address" placeholder="请输入地址"></el-input>
        </el-form-item>
        <el-form-item label="入职日期" prop="entryDate">
          <el-date-picker v-model="addForm.entryDate" type="date" placeholder="选择入职日期" style="width: 100%;" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="addForm.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="在职" :value="1"></el-option>
            <el-option label="离职" :value="0"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitLoading">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'SanitationDashboard',
  data() {
    return {
      username: '',
      activeMenu: 'workers',
      currentView: 'list', // list | stats
      searchKeyword: '',
      filterStatus: '',
      loading: false,
      workers: [],
      statsData: {
        total: 0,
        working: 0,
        offDuty: 0,
        newThisMonth: 0
      },
      pagination: {
        current: 1,
        pageSize: 10,
        total: 0
      },
      detailDialogVisible: false,
      currentWorker: null,
      // 新增相关
      addDialogVisible: false,
      submitLoading: false,
      addForm: {
        name: '',
        age: 25,
        gender: '男',
        phone: '',
        idCard: '',
        address: '',
        entryDate: '',
        status: 1
      },
      addRules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
        entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      // 编辑相关
      editDialogVisible: false,
      editForm: {
        id: null,
        name: '',
        age: 25,
        gender: '男',
        phone: '',
        idCard: '',
        address: '',
        entryDate: '',
        status: 1
      },
      editRules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
        address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
        entryDate: [{ required: true, message: '请选择入职日期', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      // 图表实例
      genderChart: null,
      statusChart: null
    }
  },
  computed: {
    filteredWorkers() {
      let result = this.workers
      if (this.searchKeyword) {
        const keyword = this.searchKeyword.toLowerCase()
        result = result.filter(w => w.name.toLowerCase().includes(keyword))
      }
      if (this.filterStatus !== '') {
        result = result.filter(w => w.status === this.filterStatus)
      }
      return result
    }
  },
  created() {
    this.initUser()
    this.fetchWorkers()
  },
  watch: {
    currentView(newVal) {
      if (newVal === 'stats') {
        this.$nextTick(() => {
          this.renderCharts()
        })
      }
    }
  },
  methods: {
    handleMenuSelect(index, indexPath) {
      // 如果 index 不是以 / 开头，阻止默认路由跳转
      if (!index.startsWith('/')) {
        this.$router.push(this.$route.path).catch(() => {})
      }
    },
    initUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try {
          const parsed = JSON.parse(userInfo)
          this.username = parsed.username || '管理员'
        } catch (e) {
          this.username = '管理员'
        }
      } else {
        this.username = '管理员'
      }
    },
    async fetchWorkers() {
      this.loading = true
      try {
        console.log('开始请求工人列表...')
        const token = localStorage.getItem('token')
        console.log('当前token:', token)

        const res = await this.$http.get('/api/workers', {
          headers: {
            'Authorization': 'Bearer ' + token
          }
        })
        console.log('获取工人列表响应原始数据:', res)
        console.log('响应类型:', typeof res, Array.isArray(res))

        // 处理新的 R<T> 响应格式
        if (res.data && res.data.list) {
          console.log('是R<T>格式')
          this.workers = res.data.list
          this.pagination.total = res.data.total || res.data.list.length
        } else if (Array.isArray(res.data)) {
          // 兼容旧格式
          this.workers = res.data
          this.pagination.total = res.data.length
        } else if (Array.isArray(res)) {
          // 兼容旧的数组格式
          const dataArray = res[1]
          if (dataArray && dataArray.data) {
            const workersArray = dataArray.data[1]
            if (Array.isArray(workersArray)) {
              this.workers = workersArray
              this.pagination.total = workersArray.length
            }
          }
        }

        console.log('最终workers数据:', this.workers)
        this.updateStats()
      } catch (error) {
        console.error('获取工人列表失败:', error)
        console.error('error.response:', error.response)
        this.$message.error('获取工人列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    updateStats() {
      const now = new Date()
      const currentMonth = now.getMonth()
      const currentYear = now.getFullYear()

      this.statsData.total = this.workers.length
      this.statsData.working = this.workers.filter(w => w.status === 1).length
      this.statsData.offDuty = this.workers.filter(w => w.status !== 1).length
      this.statsData.newThisMonth = this.workers.filter(w => {
        if (!w.entryDate) return false
        const entry = new Date(w.entryDate)
        return entry.getMonth() === currentMonth && entry.getFullYear() === currentYear
      }).length
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    },
    handleSearch() {
      this.pagination.current = 1
    },
    handleFilter() {
      this.pagination.current = 1
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
    },
    handleCurrentChange(val) {
      this.pagination.current = val
    },
    handleView(row) {
      this.currentWorker = row
      this.detailDialogVisible = true
    },
    handleAdd() {
      this.addDialogVisible = true
    },
    switchView(view) {
      this.currentView = view
    },
    renderCharts() {
      // 性别分布图
      const maleCount = this.workers.filter(w => w.gender === '男').length
      const femaleCount = this.workers.filter(w => w.gender === '女').length

      // 使用 Element UI 的图表或简单 canvas 实现
      const genderChartEl = document.getElementById('genderChart')
      const statusChartEl = document.getElementById('statusChart')

      if (genderChartEl) {
        genderChartEl.innerHTML = `
          <div style="text-align:center;font-size:16px;color:#333;margin-bottom:20px;">性别分布</div>
          <div style="display:flex;justify-content:center;align-items:center;height:200px;">
            <div style="text-align:center;margin:0 20px;">
              <div style="font-size:36px;color:#409EFF;font-weight:bold;">${maleCount}</div>
              <div style="color:#666;">男性</div>
            </div>
            <div style="text-align:center;margin:0 20px;">
              <div style="font-size:36px;color:#F56C6C;font-weight:bold;">${femaleCount}</div>
              <div style="color:#666;">女性</div>
            </div>
          </div>
        `
      }

      if (statusChartEl) {
        const workingCount = this.workers.filter(w => w.status === 1).length
        const offDutyCount = this.workers.filter(w => w.status !== 1).length
        statusChartEl.innerHTML = `
          <div style="text-align:center;font-size:16px;color:#333;margin-bottom:20px;">状态分布</div>
          <div style="display:flex;justify-content:center;align-items:center;height:200px;">
            <div style="text-align:center;margin:0 20px;">
              <div style="font-size:36px;color:#67C23A;font-weight:bold;">${workingCount}</div>
              <div style="color:#666;">在职</div>
            </div>
            <div style="text-align:center;margin:0 20px;">
              <div style="font-size:36px;color:#909399;font-weight:bold;">${offDutyCount}</div>
              <div style="color:#666;">离职</div>
            </div>
          </div>
        `
      }
    },
    handleEdit(row) {
      this.editForm = {
        id: row.id,
        name: row.name,
        age: row.age,
        gender: row.gender,
        phone: row.phone,
        idCard: row.idCard,
        address: row.address,
        entryDate: row.entryDate,
        status: row.status
      }
      this.editDialogVisible = true
    },
    resetEditForm() {
      this.$refs.editFormRef.resetFields()
    },
    async submitEdit() {
      this.$refs.editFormRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          const res = await this.$http.put('/api/workers', this.editForm)
          console.log('编辑工人响应:', res)

          this.$message.success('编辑成功')
          this.editDialogVisible = false
          this.fetchWorkers()
        } catch (error) {
          console.error('编辑工人失败:', error)
          this.$message.error('编辑失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    resetAddForm() {
      this.$refs.addFormRef.resetFields()
    },
    async submitAdd() {
      this.$refs.addFormRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          const res = await this.$http.post('/api/workers', this.addForm)
          console.log('新增工人响应:', res)

          this.$message.success('新增成功')
          this.addDialogVisible = false
          this.fetchWorkers()
        } catch (error) {
          console.error('新增工人失败:', error)
          this.$message.error('新增失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    async handleDelete(row) {
      try {
        await this.$confirm(`确定要删除员工"${row.name}"吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const res = await this.$http.delete(`/api/workers/${row.id}`)
        console.log('删除工人响应:', res)

        this.$message.success('删除成功')
        this.fetchWorkers()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除工人失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    handleDropdownCommand(command) {
      switch (command) {
        case 'profile':
          this.$message.info('个人信息功能开发中')
          break
        case 'password':
          this.$message.info('修改密码功能开发中')
          break
        case 'logout':
          this.handleLogout()
          break
      }
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$router.push('/login')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  width: 100%;
  min-height: 100vh;
  background: #f0f2f5;
}

/* 顶部导航 */
.top-header {
  height: 60px;
  background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 2px 12px rgba(0, 131, 176, 0.3);
}

.header-left {
  display: flex;
  align-items: center;
  color: #fff;
}

.header-left .icon {
  font-size: 28px;
  margin-right: 12px;
}

.system-title {
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info-dropdown {
  display: flex;
  align-items: center;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info-dropdown:hover {
  background: rgba(255, 255, 255, 0.2);
}

.user-info-dropdown .icon {
  margin-right: 8px;
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 主内容区 */
.main-content {
  display: flex;
  min-height: calc(100vh - 60px);
}

/* 侧边栏 */
.sidebar {
  width: 220px;
  background: #304156;
  min-height: calc(100vh - 60px);
}

.sidebar-menu {
  border-right: none;
}

.icon {
  margin-right: 8px;
}

/* 内容区域 */
.content-area {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 10px;
}

/* 总条数信息 */
.total-info {
  text-align: center;
  font-size: 14px;
  color: #606266;
  margin-top: 10px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon .icon {
  font-size: 28px;
  color: #fff;
}

.stat-icon.blue { background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%); }
.stat-icon.green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
.stat-icon.orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.stat-icon.purple { background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%); }

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin: 0;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin: 4px 0 0;
}

/* 工具栏 */
.toolbar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.add-btn {
  background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%);
  border: none;
  color: #fff;
}

.add-btn:hover {
  background: linear-gradient(135deg, #0096b4 0%, #006680 100%);
}

.search-input {
  width: 300px;
}

.status-filter {
  width: 150px;
}

.refresh-btn {
  margin-left: auto;
}

/* 数据表格 */
.data-table {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  .sidebar {
    display: none;
  }
  .toolbar {
    flex-wrap: wrap;
  }
  .search-input {
    width: 100%;
  }
}

/* 统计图表视图 */
.stats-chart {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stats-chart h3 {
  margin: 0 0 20px;
  font-size: 18px;
  color: #333;
}

.chart-container {
  display: flex;
  gap: 40px;
  flex-wrap: wrap;
}

.chart-item {
  background: #fafafa;
  border-radius: 8px;
  padding: 20px;
  min-width: 400px;
}
</style>
