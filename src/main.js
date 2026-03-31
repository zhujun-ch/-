import Vue from 'vue'
import App from './App.vue'
import axios from "axios"
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './assets/css/global.css'
import './assets/font_oz2owgiq78s/iconfont.css'




Vue.use(ElementUI)

axios.defaults.baseURL = "http://localhost:8080/api/auth/login"
Vue.prototype.$http = axios
axios.defaults.timeout = 10000

new Vue({
    render: h => h(App),
}).$mount('#app')

axios.interceptors.request.use(
    config => {
        // 如果有 token，添加到请求头
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = token
        }
        return config
    },
    error => {
        console.error('请求错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
axios.interceptors.response.use(
    response => {
        const res = response.data
        // 根据后端返回的状态码判断
        if (res.code !== 200 && res.code !== undefined) {
            ElementUI.Message.error(res.message || '请求失败')
            return Promise.reject(new Error(res.message || 'Error'))
        }
        return res
    },
    error => {
        console.error('响应错误:', error)
        ElementUI.Message.error(error.message || '网络错误')
        return Promise.reject(error)
    }
)

Vue.prototype.$http = axios

new Vue({
    render: h => h(App),
}).$mount('#app')