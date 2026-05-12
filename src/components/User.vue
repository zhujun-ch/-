<template>
  <div class="user-management">
    <section class="page-title">
      <div>
        <p class="eyebrow">系统管理</p>
        <h2>用户管理</h2>
      </div>
      <el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增用户</el-button>
    </section>

    <section class="summary-grid">
      <div class="summary-card">
        <span>用户总数</span>
        <strong>{{ users.length }}</strong>
      </div>
      <div class="summary-card">
        <span>管理员</span>
        <strong>{{ adminCount }}</strong>
      </div>
      <div class="summary-card">
        <span>启用账号</span>
        <strong>{{ activeCount }}</strong>
      </div>
    </section>

    <section class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名"
        prefix-icon="el-icon-search"
        clearable
        class="search-input"
      />
      <el-button icon="el-icon-refresh" @click="fetchUsers">刷新</el-button>
    </section>

    <section class="data-table">
      <el-table
        :data="filteredUsers"
        stripe
        style="width: 100%"
        v-loading="loading"
        :header-cell-style="{ background: '#f7f9fc', color: '#334155' }"
      >
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="头像" width="80">
          <template slot-scope="scope">
            <el-avatar v-if="scope.row.avatar" :src="scope.row.avatar" size="small" />
            <el-avatar v-else size="small">{{ getInitial(scope.row.username) }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" min-width="150" />
        <el-table-column prop="role" label="角色" width="130">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'primary'" size="small">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="130">
          <template slot-scope="scope">
            <el-switch
              :value="scope.row.status === 1"
              active-text="启用"
              inactive-text="禁用"
              @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="180">
          <template slot-scope="scope">{{ formatDate(scope.row.createdTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="160">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" class="danger-link" :disabled="scope.row.username === 'admin'" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog :title="isEdit ? '编辑用户' : '新增用户'" :visible.sync="dialogVisible" width="520px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item :label="isEdit ? '新密码' : '密码'" prop="password">
          <el-input v-model="form.password" type="password" :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'" show-password />
        </el-form-item>
        <el-form-item v-if="isEdit" label="头像">
          <el-upload
            class="avatar-uploader"
            action="/api/upload/avatar"
            :headers="{ Authorization: 'Bearer ' + token }"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :on-error="handleAvatarError"
            :before-upload="beforeAvatarUpload"
          >
            <img v-if="form.avatar" :src="form.avatar" class="avatar-img">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" class="full-input" :disabled="!isAdminRole">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
const emptyForm = () => ({
  id: null,
  username: '',
  password: '',
  role: 'USER',
  status: 1,
  avatar: ''
})

export default {
  name: 'UserManagement',
  data() {
    return {
      searchKeyword: '',
      loading: false,
      users: [],
      currentUserRole: '',
      currentUserId: null,
      token: localStorage.getItem('token') || '',
      dialogVisible: false,
      isEdit: false,
      submitLoading: false,
      form: emptyForm(),
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度为 3 到 20 个字符', trigger: 'blur' }
        ],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  computed: {
    filteredUsers() {
      const keyword = this.searchKeyword.trim().toLowerCase()
      if (!keyword) return this.users
      return this.users.filter(user => String(user.username || '').toLowerCase().includes(keyword))
    },
    adminCount() {
      return this.users.filter(user => user.role === 'ADMIN').length
    },
    activeCount() {
      return this.users.filter(user => user.status === 1).length
    },
    isAdminRole() {
      return this.currentUserRole === 'ADMIN'
    }
  },
  created() {
    this.initCurrentUser()
    this.fetchUsers()
  },
  methods: {
    initCurrentUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (!userInfo) return
      try {
        const parsed = JSON.parse(userInfo)
        this.currentUserRole = parsed.role || ''
        this.currentUserId = parsed.userId || null
      } catch (error) {
        this.currentUserRole = ''
      }
    },
    async fetchUsers() {
      this.loading = true
      try {
        const res = await this.$http.get('/api/users')
        const payload = res.data || res
        this.users = Array.isArray(payload.list) ? payload.list : Array.isArray(payload) ? payload : []
      } catch (error) {
        this.$message.error(error.response?.data?.message || '获取用户列表失败')
      } finally {
        this.loading = false
      }
    },
    getInitial(username) {
      return username ? username.charAt(0).toUpperCase() : 'U'
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      return new Date(dateStr).toLocaleString('zh-CN')
    },
    handleAdd() {
      this.isEdit = false
      this.form = emptyForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEdit = true
      this.form = { ...emptyForm(), ...row, password: '' }
      this.dialogVisible = true
    },
    resetForm() {
      this.$refs.formRef && this.$refs.formRef.resetFields()
      this.form = emptyForm()
    },
    submitForm() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        if (!this.isEdit && !this.form.password) {
          this.$message.warning('请输入密码')
          return
        }
        this.submitLoading = true
        try {
          const payload = { ...this.form }
          if (this.isEdit && !payload.password) delete payload.password
          if (this.isEdit) {
            await this.$http.put('/api/users', payload)
          } else {
            await this.$http.post('/api/users', payload)
          }
          this.syncLocalAvatar(payload)
          this.$message.success(this.isEdit ? '更新成功' : '新增成功')
          this.dialogVisible = false
          this.fetchUsers()
        } catch (error) {
          this.$message.error(error.response?.data?.message || '保存失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    syncLocalAvatar(payload) {
      if (!this.isEdit || payload.id !== this.currentUserId || payload.avatar === undefined) return
      const userInfoStr = localStorage.getItem('userInfo')
      if (!userInfoStr) return
      try {
        const userInfo = JSON.parse(userInfoStr)
        userInfo.avatar = payload.avatar
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        window.dispatchEvent(new CustomEvent('avatar-updated', { detail: { avatar: payload.avatar } }))
      } catch (error) {
        // localStorage 同步失败不影响主流程
      }
    },
    async handleDelete(row) {
      if (row.username === 'admin') {
        this.$message.warning('不能删除默认管理员账号')
        return
      }
      try {
        await this.$confirm(`确定删除用户「${row.username}」吗？`, '删除确认', {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$http.delete(`/api/users/${row.id}`)
        this.$message.success('删除成功')
        this.fetchUsers()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(error.response?.data?.message || '删除失败')
        }
      }
    },
    async handleStatusChange(row) {
      try {
        const newStatus = row.status === 1 ? 0 : 1
        await this.$http.put('/api/users', {
          id: row.id,
          username: row.username,
          role: row.role,
          status: newStatus
        })
        row.status = newStatus
        this.$message.success(newStatus === 1 ? '账号已启用' : '账号已禁用')
      } catch (error) {
        this.$message.error(error.response?.data?.message || '状态更新失败')
      }
    },
    handleAvatarSuccess(res) {
      const payload = res.data || res
      if (typeof payload === 'string') {
        this.form.avatar = payload
        this.$message.success('头像上传成功')
        return
      }
      this.$message.error('头像上传响应格式错误')
    },
    handleAvatarError() {
      this.$message.error('头像上传失败')
    },
    beforeAvatarUpload(file) {
      const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isImage) this.$message.error('仅支持 JPG、PNG、GIF 图片')
      if (!isLt2M) this.$message.error('图片大小不能超过 2MB')
      return isImage && isLt2M
    }
  }
}
</script>

<style scoped>
.user-management {
  min-height: calc(100vh - 60px);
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

.summary-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.summary-card,
.toolbar,
.data-table {
  background: #fff;
  border: 1px solid #e6edf5;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.summary-card {
  padding: 18px;
}

.summary-card span {
  color: #64748b;
  font-size: 13px;
}

.summary-card strong {
  display: block;
  margin-top: 8px;
  color: #0f172a;
  font-size: 26px;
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

.data-table {
  padding: 16px;
}

.danger-link {
  color: #ef4444;
}

.full-input {
  width: 100%;
}

.avatar-uploader /deep/ .el-upload {
  border: 1px dashed #cbd5e1;
  border-radius: 50%;
  cursor: pointer;
  overflow: hidden;
  width: 82px;
  height: 82px;
  line-height: 82px;
  text-align: center;
}

.avatar-img {
  width: 82px;
  height: 82px;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 24px;
  color: #94a3b8;
}

@media (max-width: 760px) {
  .page-title,
  .toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }

  .search-input {
    max-width: none;
  }
}
</style>
