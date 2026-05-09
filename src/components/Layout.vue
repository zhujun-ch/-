<template>
  <div class="layout-container">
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
        >
          <el-submenu index="worker">
            <template slot="title">
              <i class="icon iconfont icon-guanliyu"></i>
              <span>员工管理</span>
            </template>
            <el-menu-item index="/home/list">员工列表</el-menu-item>
            <el-menu-item index="/home/stats">员工统计</el-menu-item>
          </el-submenu>
          <el-submenu index="system">
            <template slot="title">
              <i class="icon iconfont icon-shezhi"></i>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/home/user">用户管理</el-menu-item>
          </el-submenu>
        </el-menu>
      </aside>

      <!-- 内容区域 - 路由出口 -->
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
      username: ''
    }
  },
  computed: {
    activeMenu() {
      const path = this.$route.path
      if (path === '/home' || path === '/home/') return '/home/list'
      if (path.startsWith('/home')) return path
      if (path.startsWith('/user')) return '/user'
      return path
    }
  },
  created() {
    this.initUser()
  },
  methods: {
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
.layout-container {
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
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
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

/* 主内容区 */
.main-content {
  display: flex;
  min-height: calc(100vh - 60px);
  margin-top: 60px;
}

/* 侧边栏 */
.sidebar {
  width: 220px;
  background: #304156;
  min-height: calc(100vh - 60px);
  position: fixed;
  left: 0;
  top: 60px;
  bottom: 0;
  overflow-y: auto;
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
  margin-left: 220px;
  padding: 24px;
  min-height: calc(100vh - 60px);
  overflow-y: auto;
}

/* 响应式 */
@media (max-width: 768px) {
  .sidebar {
    display: none;
  }
  .content-area {
    margin-left: 0;
  }
}
</style>