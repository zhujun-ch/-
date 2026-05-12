<template>
  <div class="login-wrapper">
    <section class="login-hero">
      <p class="eyebrow">城市精细化管理</p>
      <h1>环卫管理系统</h1>
      <p class="hero-copy">统一管理环卫人员、作业数据和系统账号，为排班、工单、车辆设备等后续业务模块预留扩展空间。</p>
      <div class="hero-stats">
        <div><strong>人员</strong><span>台账管理</span></div>
        <div><strong>任务</strong><span>闭环规划</span></div>
        <div><strong>数据</strong><span>统计看板</span></div>
      </div>
    </section>

    <section class="login-card">
      <div class="card-header">
        <span class="logo"><i class="el-icon-s-grid"></i></span>
        <div>
          <h2>欢迎登录</h2>
          <p>请输入账号密码进入管理后台</p>
        </div>
      </div>

      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form" @keyup.enter.native="login">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="el-icon-user" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginForm.password" placeholder="密码" prefix-icon="el-icon-lock" type="password" show-password clearable />
        </el-form-item>
        <el-button type="primary" class="login-btn" @click="login" :loading="isLoggingIn">
          {{ isLoggingIn ? '登录中...' : '登录系统' }}
        </el-button>
      </el-form>
    </section>
  </div>
</template>

<script>
export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度为 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 3, max: 30, message: '长度为 3 到 30 个字符', trigger: 'blur' }
        ]
      },
      isLoggingIn: false
    }
  },
  created() {
    if (localStorage.getItem('token')) {
      this.$router.replace('/home')
    }
  },
  methods: {
    login() {
      if (this.isLoggingIn) return
      this.$refs.loginFormRef.validate(valid => {
        if (!valid) return
        this.doLogin()
      })
    },
    async doLogin() {
      this.isLoggingIn = true
      const loading = this.$loading({
        lock: true,
        text: '正在登录...',
        spinner: 'el-icon-loading',
        background: 'rgba(15, 23, 42, 0.35)'
      })
      try {
        const res = await this.$http.post('/api/auth/login', new URLSearchParams(this.loginForm), {
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        const userData = res.data || res
        if (!userData.token) {
          throw new Error('服务端未返回有效 token')
        }
        localStorage.setItem('token', userData.token)
        localStorage.setItem('userInfo', JSON.stringify({
          username: userData.username || this.loginForm.username,
          role: userData.role,
          userId: userData.userId,
          avatar: userData.avatar || ''
        }))
        this.$message.success('登录成功')
        this.$router.push('/home')
      } catch (error) {
        this.$message.error(error.response?.data?.message || error.message || '登录失败，请检查账号或后端服务')
      } finally {
        loading.close()
        this.isLoggingIn = false
      }
    }
  }
}
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 440px;
  background:
    linear-gradient(120deg, rgba(20, 33, 61, 0.94), rgba(32, 180, 134, 0.84)),
    url('../assets/hero.png') center/cover no-repeat;
  color: #fff;
}

.login-hero {
  padding: 72px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 760px;
}

.eyebrow {
  margin: 0 0 14px;
  font-size: 14px;
  letter-spacing: 0;
  opacity: 0.85;
}

.login-hero h1 {
  margin: 0;
  font-size: 48px;
  line-height: 1.15;
  font-weight: 700;
}

.hero-copy {
  margin: 18px 0 32px;
  max-width: 560px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.86);
}

.hero-stats {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.hero-stats div {
  min-width: 124px;
  padding: 14px 16px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.1);
}

.hero-stats strong,
.hero-stats span {
  display: block;
}

.hero-stats strong {
  font-size: 20px;
}

.hero-stats span {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 13px;
}

.login-card {
  align-self: center;
  margin-right: 72px;
  padding: 34px;
  background: #fff;
  border-radius: 8px;
  color: #14213d;
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.28);
}

.card-header {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 26px;
}

.logo {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  background: #20b486;
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 23px;
}

.card-header h2 {
  margin: 0;
  font-size: 24px;
}

.card-header p {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 13px;
}

.login-form /deep/ .el-input__inner {
  height: 44px;
  border-radius: 8px;
}

.login-btn {
  width: 100%;
  height: 44px;
  border-radius: 8px;
  border: none;
  background: #20b486;
  font-size: 15px;
}

.login-btn:hover {
  background: #179b73;
}

@media (max-width: 900px) {
  .login-wrapper {
    grid-template-columns: 1fr;
    padding: 24px;
  }

  .login-hero {
    padding: 24px 0;
  }

  .login-hero h1 {
    font-size: 36px;
  }

  .login-card {
    margin: 0;
  }
}
</style>
