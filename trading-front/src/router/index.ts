import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      path: '/',
      component: () => import('@/views/Layout.vue'),
      redirect: () => {
        const userInfoStr = localStorage.getItem('userInfo')
        if (userInfoStr) {
          try {
            const info = JSON.parse(userInfoStr)
            if (info.userType === 'SELLER') return '/rfq/received'
          } catch {}
        }
        return '/rfq/my'
      },
      children: [
        {
          path: 'rfq/my',
          name: 'MyRfqList',
          component: () => import('@/views/rfq/MyRfqList.vue'),
          meta: { title: '我的询价', roles: ['BUYER'] }
        },
        {
          path: 'rfq/received',
          name: 'ReceivedRfqList',
          component: () => import('@/views/rfq/ReceivedRfqList.vue'),
          meta: { title: '收到的询价', roles: ['SELLER'] }
        },
        {
          path: 'rfq/create',
          name: 'CreateRfq',
          component: () => import('@/views/rfq/CreateRfq.vue'),
          meta: { title: '创建询价', roles: ['BUYER'] }
        },
        {
          path: 'rfq/:id',
          name: 'RfqDetail',
          component: () => import('@/views/rfq/RfqDetail.vue'),
          meta: { title: '询价详情' }
        },
        {
          path: 'rfq/:id/edit',
          name: 'EditRfq',
          component: () => import('@/views/rfq/CreateRfq.vue'),
          meta: { title: '编辑询价', roles: ['BUYER'] }
        },
        {
          path: 'rfq/:rfqId/quotes',
          name: 'QuoteList',
          component: () => import('@/views/rfq/QuoteList.vue'),
          meta: { title: '报价列表', roles: ['BUYER'] }
        },
        {
          path: 'rfq/:rfqId/quote/create',
          name: 'CreateQuoteForRfq',
          component: () => import('@/views/rfq/CreateQuote.vue'),
          meta: { title: '报价', roles: ['SELLER'] }
        },
        {
          path: 'quote/my',
          name: 'MyQuoteList',
          component: () => import('@/views/rfq/MyQuoteList.vue'),
          meta: { title: '我的报价', roles: ['SELLER'] }
        },
        {
          path: 'quote/proactive/create',
          name: 'CreateProactiveQuote',
          component: () => import('@/views/rfq/CreateQuote.vue'),
          meta: { title: '主动报价', roles: ['SELLER'] }
        }
      ]
    }
  ]
})

// Auth guard
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  let userType = ''
  try {
    if (userInfoStr) userType = JSON.parse(userInfoStr).userType
  } catch {}

  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }

  if (to.path === '/login' && token) {
    next('/')
    return
  }

  if (to.meta.roles) {
    const roles = to.meta.roles as string[]
    if (!roles.includes(userType)) {
      next('/')
      return
    }
  }

  next()
})

export default router
