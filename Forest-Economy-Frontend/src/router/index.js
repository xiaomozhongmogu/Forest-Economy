import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),

  routes: [
    {
      path: '/',
      name: 'layout',
      component: () => import('@/views/layout/LayoutContainer.vue'),
      redirect: '/home',
      children: [
        {
          path: '/home/:id?', // 添加可选的 :id 参数
          name: 'home',
          component: () => import('@/views/home/index.vue'),
          props: true, // 启用 props 传递参数
        },
        {
          path: '/community',
          name: 'community',
          component: () => import('@/views/community/index.vue'),
        },
        // {
        //   path: '/history',
        //   name: 'history',
        //   component: () => import('@/views/chatHistory/index.vue'),
        // },
        {
          path: '/data_dashboard',
          name: 'data_dashboard',
          component: () => import('@/views/dataDashboard/index.vue'),
        },
        {
          path: '/farmerInfo',
          name: 'farmerInfo',
          component: () => import('@/views/dataManagement/farmerInfo/index.vue'),
        },
        {
          path: '/plotInfo',
          name: 'plotInfo',
          component: () => import('@/views/dataManagement/plotInfo/index.vue'),
        },
        {
          path: '/cropInfo',
          name: 'cropInfo',
          component: () => import('@/views/dataManagement/cropInfo/index.vue'),
        },
        {
          path: '/marketInfo',
          name: 'marketInfo',
          component: () => import('@/views/dataManagement/marketInfo/index.vue'),
        },
      ],
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/register/index.vue'),
    },
  ],
})

export default router
