// router/index.ts 路由配置
import { createRouter, createWebHistory } from 'vue-router'
import UserHomeView from '@/views/UserHomeView.vue'
import UserHome from '@/views/UserHome.vue'
import DonateClothes from '@/views/DonateClothes.vue'
import DonateRecords from '@/views/DonateRecords.vue'
import DonateSuccess from '@/views/DonateSuccess.vue'
import UserInfo from '@/views/UserInfo.vue'
import UserEdit from '@/views/UserEdit.vue'
import UserLogin from '@/views/UserLogin.vue'
import UserRegister from '@/views/UserRegister.vue'

import AdminHome from '@/views/AdminHome.vue'
import AdminHomeImg from '@/components/Admin/AdminHomeImg.vue'
import AllocationManagementPage from '@/components/Admin/AllocationManagementPage.vue'
import DonationManagementPage from '@/components/Admin/DonationManagementPage.vue'
import PartnerManagementPage from '@/components/Admin/PartnerManagementPage.vue'
import AdminLogin from '@/views/AdminLogin.vue'
import SuccessStoryManagementPage from '@/components/Admin/SuccessStoryManagementPage.vue'

const routes = [
 {
    path: '/', // 根路径
    redirect: '/user-home-view',// 重定向到首页
    component: UserHomeView,
    children: [
      {
        path: '/',
        name: 'Home',
        component: UserHome
      },
      {
          path: '/donate-clothes',
          name: 'DonateClothes',
          component: DonateClothes
      },
      {
        path: '/donate-records',
        name: 'DonationRecord',
        component: DonateRecords
      },

      {
        path: '/donate-success',
        name: 'DonateSuccess',
        component: DonateSuccess,
      },

      {
        path:  '/user-info',
        name: 'UserInfo',
        component: UserInfo,
      },
      {
        path:  '/user-edit',
        name: 'Useredit',
        component: UserEdit,
      },
      
      {
        path: '/user-login',
        name: 'UserLogin',
        component: UserLogin,
      },
      {
        path: '/user-register',
        name: 'UserRegister',
        component: UserRegister,
      },
      {
        path: '/user-home',
        component: UserHome
      },

    ]
  },
  


  // {
  //   path: '/',
  //     name: 'AdminLogin',
  //       component: AdminLogin,
  // },

  // {
  //       path: '/AdminHome',
  //       name: 'AdminHome',
  //       component: AdminHome,
  //       children: [
  //         {
  //           path: '',
  //           name: 'Home',
  //           component: AdminHomeImg,
  //         },
  //         {
  //           path: 'donation',
  //           name: 'DonationManagement',
  //           component: DonationManagementPage,
  //         },
  //         {
  //           path: 'allocation',
  //           name: 'AllocationManagement',
  //           component: AllocationManagementPage,
  //         },
  //         {
  //           path: 'partner',
  //           name: 'PartnerManagement',
  //           component: PartnerManagementPage,
  //         },
  //         {
  //           path: 'story',
  //           name: 'SuccessStoryManagement',
  //           component: SuccessStoryManagementPage,
  //         },
  //       ],
  //     },

   ]

const router = createRouter({
  history: createWebHistory(),
  routes
}) 

export default router