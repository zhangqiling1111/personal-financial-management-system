import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import LoginDebug from '../views/LoginDebug.vue'
import Layout from '../layout/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import AccountList from '../views/AccountList.vue'
import TransactionList from '../views/TransactionList.vue'
import LoanList from '../views/LoanList.vue'
import LoanDebug from '../views/LoanDebug.vue'
import Statistics from '../views/Statistics.vue'
import CategoryList from '../views/CategoryList.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/login-debug',
    name: 'LoginDebug',
    component: LoginDebug
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard
      },
      {
        path: 'accounts',
        name: 'AccountList',
        component: AccountList
      },
      {
        path: 'transactions',
        name: 'TransactionList',
        component: TransactionList
      },
      {
        path: 'loans',
        name: 'LoanList',
        component: LoanList
      },
      {
        path: 'loans-debug',
        name: 'LoanDebug',
        component: LoanDebug
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: Statistics
      },
      {
        path: 'categories',
        name: 'CategoryList',
        component: CategoryList
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router

