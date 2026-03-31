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
      LoginFormRef: null
    }
  },
  methods: {
    async login(){
      try {
        const valid = await this.$refs.LoginFormRef.validate()
        if(valid){
          const loading = this.$loading({
            lock: true,
            text: '登录中...',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          })

          try {
            // 发送登录请求到后端 (后端用@RequestParam接收，需要form-data格式)
            const res = await this.$http.post('/api/auth/login',
              new URLSearchParams({
                username: this.loginForm.username,
                password: this.loginForm.password
              }), {
              headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
            })

            // 假设后端返回格式：{code: 200, message: 'success', data: {token: 'xxx', userInfo: {...}}}
            if (res.code === 200 || res.success) {
              // 保存 token 到 localStorage
              const token = res.data?.token || res.token
              const userInfo = res.data?.userInfo || res.data || res.userInfo

              if (token) {
                localStorage.setItem('token', token)
              }
              if (userInfo) {
                localStorage.setItem('userInfo', JSON.stringify(userInfo))
              }

              this.$message.success('登录成功')

              // 跳转到首页或其他页面
              setTimeout(() => {
                this.$router.push('/home').catch(err => {
                  console.log('路由跳转错误:', err)
                })
              }, 500)
            } else {
              this.$message.error(res.message || '登录失败')
            }
          } catch (error) {
            console.error('登录请求失败:', error)
            this.$message.error(error.response?.data?.message || '登录失败，请检查网络连接')
          } finally {
            loading.close()
          }
        }
      } catch (error) {
        console.log('表单验证失败:', error)
        return false
      }
    },

    validateField(prop) {
      this.$refs.LoginFormRef.validateField(prop)
    },

    // 清空表单
    resetForm() {
      this.$refs.LoginFormRef.resetFields()
    }
  }
}



</script>

<template>
  <div class="bodyDiv">
    <div class="login_container">
      <div class="title">登录</div>
      <el-form class="login_form" ref="LoginFormRef" :model="loginForm" :rules="loginRules">
        <el-form-item prop="username" >
          <el-input v-model="loginForm.username" prefix-icon="icon iconfont icon-zhanghu" type="text" @input="validateField('username')"></el-input>
        </el-form-item>
        <el-form-item prop="password" >
          <el-input v-model="loginForm.password" prefix-icon="icon iconfont icon-mima" type="password" @input="validateField('password')"></el-input>
        </el-form-item>

        <el-form-item class="btns">
          <el-button type="success" @click="login">登录</el-button>
          <el-button type="info">注册</el-button>
        </el-form-item>
      </el-form>

    </div>
  </div>
</template>

<style scoped>

.bodyDiv{
  height: 100%;
  width: 100%;
  background-image: url("./../assets/img.png");
}
.login_container{
  height: 350px;
  width: 350px;

  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%,-50%);

}
.btns{
  display: flex;
  justify-content: center;
}
.login_form{
  position: absolute;
  bottom: 0px;
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
}
.title{
  width: 100%;
  height: 60px;
  font-size: 40px;
  margin-top: 50px;
}
</style>
