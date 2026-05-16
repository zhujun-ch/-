import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../components/Login.vue'
import Layout from '../components/Layout.vue'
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
        component: Layout,
        meta: { requiresAuth: true },
        redirect: '/home/list',
        children: [
            {
                path: 'list',
                name: 'WorkerList',
                component: SanitationDashboard,
                meta: { view: 'list' }
            },
            {
                path: 'add',
                name: 'WorkerAdd',
                component: SanitationDashboard,
                meta: { view: 'add' }
            },
            {
                path: 'stats',
                name: 'WorkerStats',
                component: SanitationDashboard,
                meta: { view: 'stats' }
            },
            {
                path: 'schedule',
                name: 'ScheduleAttendance',
                component: SanitationDashboard,
                meta: { view: 'schedule' }
            },
            {
                path: 'user',
                name: 'UserManagement',
                component: User
            }
        ]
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
