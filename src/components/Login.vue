<script>

export default {
  name: "Login",
  data() {
    return {
      loginForm: {
        username: "",
        password: ""
      },
      loginRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 10, message: '长度在 3 到 10 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur'}
        ]
      },
      LoginFormRef: null,
      isLoggingIn: false
    }
  },
  created() {
    // 检查是否已有有效token，避免重复跳转
    const token = localStorage.getItem('token')
    if (token && !this.isLoggingIn) {
      this.$router.replace('/home')
    }
  },
  methods: {
    login(){
      if (this.isLoggingIn) return

      this.$refs.LoginFormRef.validate((valid) => {
        if (!valid) return

        this.isLoggingIn = true
        const loading = this.$loading({
          lock: true,
          text: '登录中...',
          spinner: 'el-icon-loading',
          background: 'rgba(0, 0, 0, 0.7)'
        })

        this.$http.post('/api/auth/login',
          new URLSearchParams({
            username: this.loginForm.username,
            password: this.loginForm.password
          }), {
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        }).then(res => {
          console.log('登录响应完整数据:', res)
          console.log('响应类型:', typeof res)
          console.log('是否数组:', Array.isArray(res))

          // 防御性检查
          if (!res || typeof res !== 'object') {
            console.error('响应不是对象格式:', res)
            throw new Error('服务器响应格式错误')
          }

          // 如果是数组格式（后端返回 ['java.util.HashMap', {...}]）
          if (Array.isArray(res) && res.length >= 2) {
            const responseData = res[1]
            // 检查 code 是否为 200
            if (responseData.code !== 200) {
              throw new Error(responseData.message || '登录失败')
            }

            const dataArray = responseData.data
            if (!Array.isArray(dataArray) || dataArray.length < 2) {
              throw new Error('服务器响应数据格式错误')
            }

            const userData = dataArray[1]
            const token = userData.token || ''
            const userId = Array.isArray(userData.userId) ? userData.userId[1] : userData.userId

            if (!token) {
              throw new Error(responseData.message || '登录失败：服务器未返回有效token')
            }

            localStorage.setItem('token', token)
            localStorage.setItem('userInfo', JSON.stringify({
              username: userData.username || this.loginForm.username,
              role: userData.role,
              userId: userId
            }))

            loading.close()
            this.$message.success('登录成功')
            this.$router.push('/home')
            return
          }

          // 如果是普通对象格式 {code: 200, data: {...}, token: "...", ...}
          if (res.code === 200 || res.token) {
            const token = res.token || (res.data && res.data.token)
            const userData = res.data || res
            const userId = userData.userId

            if (!token) {
              throw new Error(res.message || '登录失败：服务器未返回有效token')
            }

            localStorage.setItem('token', token)
            localStorage.setItem('userInfo', JSON.stringify({
              username: userData.username || this.loginForm.username,
              role: userData.role,
              userId: userId
            }))

            loading.close()
            this.$message.success('登录成功')
            this.$router.push('/home')
            return
          }

          // 其他未知格式
          console.error('未知响应格式:', res)
          throw new Error('服务器响应格式错误')

          // 检查 code 是否为 200
          if (responseData.code !== 200) {
            throw new Error(responseData.message || '登录失败')
          }

          // data 格式: ["com.example.demo36.contorller.AuthController$1", {...}]
          const dataArray = responseData.data
          if (!Array.isArray(dataArray) || dataArray.length < 2) {
            throw new Error('服务器响应数据格式错误')
          }

          const userData = dataArray[1]  // {token: "...", username: "...", role: "...", ...}

          // 只存储 token 本身，不要拼接 tokenHead
          // 请求拦截器会自动添加 "Bearer " 前缀
          const token = userData.token || ''
          const userId = Array.isArray(userData.userId) ? userData.userId[1] : userData.userId

          console.log('提取的token:', token)
          console.log('用户信息:', userData)

          // 必须有 token 才能认为是登录成功
          if (!token || typeof token !== 'string' || token.trim() === '') {
            console.error('登录响应缺少有效token:', res)
            throw new Error(responseData.message || '登录失败：服务器未返回有效token')
          }

          localStorage.setItem('token', token)
          localStorage.setItem('userInfo', JSON.stringify({
            username: userData.username || this.loginForm.username,
            role: userData.role,
            userId: userId
          }))

          loading.close()
          this.$message.success('登录成功')
          console.log('准备跳转到/home')
          this.$router.push('/home')
        }).catch(error => {
          loading.close()
          this.isLoggingIn = false
          console.error('登录请求失败:', error)
          console.error('error.response:', error.response)
          console.error('error.request:', error.request)
          console.error('error.message:', error.message)

          if (error.response) {
            const status = error.response.status
            const message = error.response.data?.message || ''

            if (status === 401) {
              this.$message.error('用户名或密码错误')
            } else if (status === 403) {
              this.$message.error(message || '账号已被禁用')
            } else if (status === 400) {
              this.$message.error(message || '请求参数错误')
            } else {
              this.$message.error(message || '登录失败')
            }
          } else if (error.request) {
            this.$message.error('无法连接到服务器，请检查网络或后端服务')
          } else {
            this.$message.error('登录请求失败')
          }
        })
      })
    },

    validateField(prop) {
      this.$refs.LoginFormRef.validateField(prop)
    },

    resetForm() {
      this.$refs.LoginFormRef.resetFields()
    }
  }
}
</script>

<template>
  <div class="login-wrapper">
    <div class="login-container">
      <div class="login-header">
        <div class="logo">
          <i class="icon iconfont icon-guanliyu"></i>
        </div>
        <h1 class="title">环卫管理系统</h1>
        <p class="subtitle">Sanitation Management System</p>
      </div>

      <el-form class="login-form" ref="LoginFormRef" :model="loginForm" :rules="loginRules" @keyup.enter.native="login">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            size="large"
            clearable
          ></el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            type="password"
            size="large"
            show-password
            clearable
          ></el-input>
        </el-form-item>

        <el-form-item class="login-btn-item">
          <el-button type="primary" class="login-btn" size="large" @click="login" :loading="isLoggingIn">
            {{ isLoggingIn ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="footer">
      <p>Welcome to Sanitation Management System</p>
    </div>
  </div>
</template>

<style scoped>
.login-wrapper {
  height: 100vh;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%);
}

.login-container {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  width: 70px;
  height: 70px;
  margin: 0 auto 15px;
  background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo .icon {
  font-size: 36px;
  color: #fff;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px;
}

.subtitle {
  font-size: 12px;
  color: #999;
  margin: 0;
  letter-spacing: 1px;
}

.login-form {
  margin-top: 20px;
}

.login-form >>> .el-input__inner {
  height: 44px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
  transition: all 0.3s;
}

.login-form >>> .el-input__inner:focus {
  border-color: #0083b0;
  box-shadow: 0 0 0 2px rgba(0, 131, 176, 0.1);
}

.login-form >>> .el-form-item {
  margin-bottom: 22px;
}

.login-btn-item {
  margin-top: 30px;
  margin-bottom: 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  background: linear-gradient(135deg, #00b4db 0%, #0083b0 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.login-btn:hover {
  background: linear-gradient(135deg, #0096b4 0%, #006680 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 131, 176, 0.4);
}

.footer {
  margin-top: 30px;
  text-align: center;
}

.footer p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}
</style>
