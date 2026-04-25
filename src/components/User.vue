<template>
  <div class="user-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>用户管理</h2>
    </div>

    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd" class="add-btn">
        <i class="icon iconfont icon-jia"></i>
        新增用户
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名..."
        prefix-icon="el-icon-search"
        class="search-input"
        @input="handleSearch"
        clearable
      ></el-input>
      <el-button type="primary" @click="fetchUsers" class="refresh-btn">
        <i class="icon iconfont icon-shuaxin"></i>
        刷新
      </el-button>
    </div>

    <!-- 用户列表 -->
    <div class="data-table">
      <el-table
        :data="filteredUsers"
        stripe
        border
        style="width: 100%"
        v-loading="loading"
        :header-cell-style="{ background: '#f5f7fa', color: '#333' }"
      >
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="150"></el-table-column>
        <el-table-column prop="role" label="角色" width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-switch
              :value="scope.row.status === 1"
              @change="handleStatusChange(scope.row)"
              active-text="启用"
              inactive-text="禁用"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" style="color: #F56C6C;" @click="handleDelete(scope.row)" :disabled="scope.row.username === 'admin'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 总条数 -->
    <div class="total-info">
      <span>共 {{ pagination.total }} 条</span>
    </div>

    <!-- 新增用户弹窗 -->
    <el-dialog title="新增用户" :visible.sync="addDialogVisible" width="500px" @close="resetAddForm">
      <el-form :model="addForm" :rules="addRules" ref="addFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="addForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="addForm.password" type="password" placeholder="请输入密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="addForm.role" placeholder="请选择角色" style="width: 100%;">
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="普通用户" value="USER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="addForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          ></el-switch>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitLoading">确定</el-button>
      </span>
    </el-dialog>

    <!-- 编辑用户弹窗 -->
    <el-dialog title="编辑用户" :visible.sync="editDialogVisible" width="500px" @close="resetEditForm">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="editForm.username" placeholder="请输入用户名" :disabled="true"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="password">
          <el-input v-model="editForm.password" type="password" placeholder="留空则不修改密码" show-password></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="editForm.role" placeholder="请选择角色" style="width: 100%;">
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="普通用户" value="USER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="editForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          ></el-switch>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitLoading">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'UserManagement',
  data() {
    return {
      searchKeyword: '',
      loading: false,
      users: [],
      pagination: {
        total: 0
      },
      // 新增相关
      addDialogVisible: false,
      submitLoading: false,
      addForm: {
        username: '',
        password: '',
        role: 'USER',
        status: 1
      },
      addRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      },
      // 编辑相关
      editDialogVisible: false,
      editForm: {
        id: null,
        username: '',
        password: '',
        role: 'USER',
        status: 1
      },
      editRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    filteredUsers() {
      if (!this.searchKeyword) {
        return this.users
      }
      const keyword = this.searchKeyword.toLowerCase()
      return this.users.filter(u => u.username.toLowerCase().includes(keyword))
    }
  },
  created() {
    this.fetchUsers()
  },
  methods: {
    async fetchUsers() {
      this.loading = true
      try {
        const token = localStorage.getItem('token')
        const res = await this.$http.get('/api/users', {
          headers: {
            'Authorization': 'Bearer ' + token
          }
        })

        if (res.data && res.data.list) {
          this.users = res.data.list
          this.pagination.total = res.data.total || this.users.length
        } else if (Array.isArray(res.data)) {
          this.users = res.data
          this.pagination.total = this.users.length
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
        this.$message.error('获取用户列表失败')
      } finally {
        this.loading = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    handleSearch() {
      // 搜索是 computed 属性，自动更新
    },
    handleAdd() {
      this.addDialogVisible = true
    },
    resetAddForm() {
      this.$refs.addFormRef && this.$refs.addFormRef.resetFields()
      this.addForm = {
        username: '',
        password: '',
        role: 'USER',
        status: 1
      }
    },
    async submitAdd() {
      this.$refs.addFormRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          const token = localStorage.getItem('token')
          const res = await this.$http.post('/api/users', this.addForm, {
            headers: {
              'Authorization': 'Bearer ' + token
            }
          })

          this.$message.success('新增成功')
          this.addDialogVisible = false
          this.fetchUsers()
        } catch (error) {
          console.error('新增用户失败:', error)
          this.$message.error(error.response?.data?.message || '新增失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    handleEdit(row) {
      this.editForm = {
        id: row.id,
        username: row.username,
        password: '',
        role: row.role,
        status: row.status
      }
      this.editDialogVisible = true
    },
    resetEditForm() {
      this.$refs.editFormRef && this.$refs.editFormRef.resetFields()
    },
    async submitEdit() {
      this.$refs.editFormRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          const token = localStorage.getItem('token')
          const payload = {
            id: this.editForm.id,
            username: this.editForm.username,
            role: this.editForm.role,
            status: this.editForm.status
          }
          // 如果填写了新密码才带上去
          if (this.editForm.password) {
            payload.password = this.editForm.password
          }

          const res = await this.$http.put('/api/users', payload, {
            headers: {
              'Authorization': 'Bearer ' + token
            }
          })

          this.$message.success('更新成功')
          this.editDialogVisible = false
          this.fetchUsers()
        } catch (error) {
          console.error('更新用户失败:', error)
          this.$message.error(error.response?.data?.message || '更新失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    async handleDelete(row) {
      if (row.username === 'admin') {
        this.$message.warning('不能删除管理员账号')
        return
      }

      try {
        await this.$confirm(`确定要删除用户"${row.username}"吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const token = localStorage.getItem('token')
        await this.$http.delete(`/api/users/${row.id}`, {
          headers: {
            'Authorization': 'Bearer ' + token
          }
        })

        this.$message.success('删除成功')
        this.fetchUsers()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除用户失败:', error)
          this.$message.error(error.response?.data?.message || '删除失败')
        }
      }
    },
    async handleStatusChange(row) {
      try {
        const token = localStorage.getItem('token')
        const newStatus = row.status === 1 ? 0 : 1

        await this.$http.put('/api/users', {
          id: row.id,
          username: row.username,
          role: row.role,
          status: newStatus
        }, {
          headers: {
            'Authorization': 'Bearer ' + token
          }
        })

        row.status = newStatus
        this.$message.success(newStatus === 1 ? '已启用' : '已禁用')
      } catch (error) {
        console.error('修改状态失败:', error)
        this.$message.error('修改状态失败')
      }
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 24px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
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

.search-input {
  width: 300px;
}

/* 数据表格 */
.data-table {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 总条数 */
.total-info {
  text-align: center;
  font-size: 14px;
  color: #606266;
  margin-top: 16px;
}

/* 响应式 */
@media (max-width: 768px) {
  .toolbar {
    flex-wrap: wrap;
  }
  .search-input {
    width: 100%;
  }
}
</style>
