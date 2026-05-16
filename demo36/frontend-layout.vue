<template>
  <div class="layout-container">
    <header class="top-header">
      <div class="brand">
        <span class="brand-mark"><i class="el-icon-s-grid"></i></span>
        <div>
          <strong>鐜崼绠＄悊绯荤粺</strong>
          <small>Sanitation Operations</small>
        </div>
      </div>
      <div class="header-right">
        <span class="date-text">{{ today }}</span>
        <el-dropdown @command="handleDropdownCommand" trigger="click">
          <div class="user-info-dropdown">
            <el-avatar v-if="avatar" :src="avatar" size="small" />
            <el-avatar v-else size="small">{{ usernameInitial }}</el-avatar>
            <span>{{ username }}</span>
            <i class="el-icon-arrow-down"></i>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">
              <i class="el-icon-user"></i> 涓汉淇℃伅
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <i class="el-icon-lock"></i> 淇敼瀵嗙爜
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <i class="el-icon-switch-button"></i> 閫€鍑虹櫥褰?            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </header>

    <div class="main-content">
      <aside class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#14213d"
          text-color="#cbd5e1"
          active-text-color="#ffffff"
          router
        >
          <el-submenu index="worker">
            <template slot="title">
              <i class="el-icon-user"></i>
              <span>浜哄憳绠＄悊</span>
            </template>
            <el-menu-item index="/home/list">宸ヤ汉鍙拌处</el-menu-item>
            <el-menu-item index="/home/stats">浜哄憳缁熻</el-menu-item>
          </el-submenu>
          <el-submenu index="future">
            <template slot="title">
              <i class="el-icon-s-operation"></i>
              <span>涓氬姟瑙勫垝</span>
            </template>
            <el-menu-item disabled>鎺掔彮鑰冨嫟</el-menu-item>
            <el-menu-item disabled>浣滀笟宸ュ崟</el-menu-item>
            <el-menu-item disabled>杞﹁締璁惧</el-menu-item>
          </el-submenu>
          <el-submenu index="system">
            <template slot="title">
              <i class="el-icon-setting"></i>
              <span>绯荤粺绠＄悊</span>
            </template>
            <el-menu-item index="/home/user">鐢ㄦ埛绠＄悊</el-menu-item>
          </el-submenu>
        </el-menu>
      </aside>

      <main class="content-area">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Layout',
  data() {
    return {
      username: '',
      avatar: ''
    }
  },
  computed: {
    activeMenu() {
      const path = this.$route.path
      if (path === '/home' || path === '/home/') return '/home/list'
      return path
    },
    usernameInitial() {
      return this.username ? this.username.charAt(0).toUpperCase() : 'U'
    },
    today() {
      return new Date().toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        weekday: 'long'
      })
    }
  },
  created() {
    this.initUser()
    window.addEventListener('avatar-updated', this.handleAvatarUpdated)
  },
  beforeDestroy() {
    window.removeEventListener('avatar-updated', this.handleAvatarUpdated)
  },
  methods: {
    initUser() {
      const userInfo = localStorage.getItem('userInfo')
      if (!userInfo) {
        this.username = '绠＄悊鍛?
        return
      }
      try {
        const parsed = JSON.parse(userInfo)
        this.username = parsed.username || '绠＄悊鍛?
        this.avatar = parsed.avatar || ''
      } catch (error) {
        this.username = '绠＄悊鍛?
      }
    },
    handleDropdownCommand(command) {
      if (command === 'logout') {
        this.handleLogout()
        return
      }
      this.$message.info(command === 'profile' ? '涓汉淇℃伅鍔熻兘寰呮帴鍏? : '淇敼瀵嗙爜鍔熻兘寰呮帴鍏?)
    },
    handleLogout() {
      this.$confirm('纭畾瑕侀€€鍑哄綋鍓嶈处鍙峰悧锛?, '閫€鍑虹櫥褰?, {
        confirmButtonText: '閫€鍑?,
        cancelButtonText: '鍙栨秷',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        this.$router.push('/login')
      }).catch(() => {})
    },
    handleAvatarUpdated(event) {
      if (event.detail && event.detail.avatar) {
        this.avatar = event.detail.avatar
      }
    }
  }
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  background: #f5f7fb;
}

.top-header {
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid #e6edf5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  position: fixed;
  inset: 0 0 auto;
  z-index: 1000;
}

.brand,
.header-right,
.user-info-dropdown {
  display: flex;
  align-items: center;
}

.brand {
  gap: 12px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: #20b486;
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.brand strong {
  display: block;
  color: #14213d;
  font-size: 18px;
}

.brand small,
.date-text {
  color: #64748b;
  font-size: 12px;
}

.header-right {
  gap: 18px;
}

.user-info-dropdown {
  gap: 8px;
  color: #14213d;
  cursor: pointer;
  padding: 8px 10px;
  border-radius: 8px;
}

.user-info-dropdown:hover {
  background: #f1f5f9;
}

.main-content {
  display: flex;
  min-height: calc(100vh - 64px);
  padding-top: 64px;
}

.sidebar {
  width: 224px;
  background: #14213d;
  position: fixed;
  left: 0;
  top: 64px;
  bottom: 0;
  overflow-y: auto;
}

.sidebar-menu {
  border-right: none;
  padding-top: 10px;
}

.sidebar /deep/ .el-menu-item.is-active {
  background: #20b486 !important;
}

.content-area {
  flex: 1;
  margin-left: 224px;
  padding: 24px;
  min-height: calc(100vh - 64px);
}

@media (max-width: 768px) {
  .date-text,
  .sidebar {
    display: none;
  }

  .brand small {
    display: none;
  }

  .content-area {
    margin-left: 0;
    padding: 16px;
  }
}
</style>

