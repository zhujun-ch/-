import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../components/Login.vue'
import SanitationDashboard from '../components/SanitationDashboard.vue'
import User from "../components/User.vue";

Vue.use(VueRouter)

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        name: 'Login',
        component: Login
    },
    {
        path: '/home',
        name: 'Home',
        component: SanitationDashboard,
        meta: { requiresAuth: true }
    },
    {
        path: '/user',
        name: 'User',
        component: User,
        meta: { requiresAuth: true }
    }
]

const router = new VueRouter({
    mode: 'history',
    base: '/',
    routes
})

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.meta.requiresAuth && !token) {
        next('/login')
    } else {
        next()
    }
})

export default router
