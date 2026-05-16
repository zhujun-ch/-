import Vue from 'vue'
import App from './App.vue'
import axios from 'axios'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './assets/css/global.css'
import './assets/font_oz2owgiq78s/iconfont.css'
import router from './router'

Vue.use(ElementUI)
Vue.use(router)


axios.defaults.baseURL = ''
Vue.prototype.$http = axios
axios.defaults.timeout = 10000

axios.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = 'Bearer ' + token
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

axios.interceptors.response.use(
    response => {
        const res = response.data
        // 如果响应中有 code 字段且不是 200，才视为错误
        if (res.code !== undefined && res.code !== 200) {
            const err = new Error(res.message || '请求失败')
            err.response = {
                status: res.code,
                data: res
            }
            return Promise.reject(err)
        }
        // 没有 code 字段或 code === 200，都视为成功
        return res
    },
    error => {
        // 401错误时清除token并跳转登录页
        if (error.response && error.response.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            if (window.location.pathname !== '/login') {
                window.location.href = '/login'
            }
        }
        return Promise.reject(error)
    }
)

new Vue({
    router,
    render: h => h(App),
}).$mount('#app')
