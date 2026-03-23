import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes: Array<RouteRecordRaw> = [
    {
        path: '/',
        redirect: '/portal/home'
    },
    {
        path: '/portal/auth',
        name: 'PortalAuth',
        component: () => import('@/views/portal/auth/index.vue'),
        meta: { title: '平台登录注册' }
    },
    {
        path: '/portal',
        name: 'PortalLayout',
        component: () => import('@/layout/PortalLayout.vue'),
        redirect: '/portal/home',
        children: [
            {
                path: 'home',
                name: 'PortalHome',
                component: () => import('@/views/portal/home/index.vue'),
                meta: { title: '首页 - 聊城非遗馆' }
            },
            {
                path: 'projects',
                name: 'PortalProjects',
                component: () => import('@/views/portal/projects/index.vue'),
                meta: { title: '非遗名录 - 聊城非遗馆' }
            },
            {
                path: 'projects/:id',
                name: 'PortalProjectDetail',
                component: () => import('@/views/portal/projects/detail.vue'),
                meta: { title: '项目详情 - 聊城非遗馆' }
            },
            {
                path: 'activities',
                name: 'PortalActivities',
                component: () => import('@/views/portal/activities/index.vue'),
                meta: { title: '活动体验 - 聊城非遗馆' }
            },
            {
                path: 'activities/:id',
                name: 'PortalActivityDetail',
                component: () => import('@/views/portal/activities/detail.vue'),
                meta: { title: '活动详情 - 聊城非遗馆' }
            },
            {
                path: 'inheritors',
                name: 'PortalInheritors',
                component: () => import('@/views/portal/inheritors/index.vue'),
                meta: { title: '传承人名录 - 聊城非遗馆' }
            },
            {
                path: 'inheritors/:id',
                name: 'PortalInheritorDetail',
                component: () => import('@/views/portal/inheritors/detail.vue'),
                meta: { title: '传承人主页 - 聊城非遗馆' }
            },
            {
                path: 'map',
                name: 'PortalMap',
                component: () => import('@/views/portal/map/index.vue'),
                meta: { title: '文化地图 - 聊城非遗馆' }
            }
        ]
    },
    {
        path: '/login',
        redirect: '/portal/auth'
    },
    {
        path: '/admin',
        name: 'AdminLayout',
        // 这里使用一个基础的 Layout 作为所有后台页面的外壳
        component: () => import('@/layout/index.vue'),
        redirect: '/admin/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('@/views/admin/dashboard/index.vue'),
                meta: { title: '数据大屏看板', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'projects',
                name: 'AdminProjects',
                component: () => import('@/views/admin/projects/index.vue'),
                meta: { title: '非遗项目管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'activities',
                name: 'AdminActivities',
                component: () => import('@/views/admin/activities/index.vue'),
                meta: { title: '非遗活动管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'inheritors',
                name: 'AdminInheritors',
                component: () => import('@/views/admin/inheritors/index.vue'),
                meta: { title: '传承人管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'lineage',
                name: 'AdminLineage',
                component: () => import('@/views/admin/lineage/index.vue'),
                meta: { title: '传承谱系图谱', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'media',
                name: 'AdminMedia',
                component: () => import('@/views/admin/media/index.vue'),
                meta: { title: '非遗数字资产管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'category',
                name: 'AdminCategory',
                component: () => import('@/views/admin/category/index.vue'),
                meta: { title: '非遗字典配置', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'users',
                name: 'AdminUsers',
                component: () => import('@/views/admin/users/index.vue'),
                meta: { title: '系统用户管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'tags',
                name: 'AdminTags',
                component: () => import('@/views/admin/tags/index.vue'),
                meta: { title: '项目标签配置', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'announcements',
                name: 'AdminAnnouncements',
                component: () => import('@/views/admin/announcements/index.vue'),
                meta: { title: '系统公告管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'banners',
                name: 'AdminBanners',
                component: () => import('@/views/admin/banners/index.vue'),
                meta: { title: '首页轮播图配置', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'comments',
                name: 'AdminComments',
                component: () => import('@/views/admin/comments/index.vue'),
                meta: { title: '统一评论管理', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'ugc',
                name: 'AdminUgc',
                component: () => import('@/views/admin/ugc/index.vue'),
                meta: { title: 'UGC内容过审', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'consultations',
                name: 'AdminConsultations',
                component: () => import('@/views/admin/consultations/index.vue'),
                meta: { title: '在线问答咨询', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'clues',
                name: 'AdminClues',
                component: () => import('@/views/admin/clues/index.vue'),
                meta: { title: '非遗线索审批', requiresAuth: true, role: 'ADMIN' }
            },
            {
                path: 'profile',
                name: 'AdminProfile',
                component: () => import('@/views/admin/profile/index.vue'),
                meta: { title: '个人中心 - 管理后台', requiresAuth: true, role: 'ADMIN' }
            }
        ]
    },
    {
        path: '/inheritor',
        name: 'InheritorLayout',
        component: () => import('@/layout/InheritorLayout.vue'),
        redirect: '/inheritor/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'InheritorDashboard',
                component: () => import('@/views/inheritor/dashboard/index.vue'),
                meta: { title: '数据概览 - 传承人工作台', requiresAuth: true, role: 'INHERITOR' }
            },
            {
                path: 'profile',
                name: 'InheritorProfile',
                component: () => import('@/views/inheritor/profile/index.vue'),
                meta: { title: '我的档案 - 传承人工作台', requiresAuth: true }
            },
            {
                path: 'media',
                name: 'InheritorMedia',
                component: () => import('@/views/inheritor/media/index.vue'),
                meta: { title: '数字资产管理 - 传承人工作台', requiresAuth: true, role: 'INHERITOR' }
            },
            {
                path: 'logs',
                name: 'InheritorLogs',
                component: () => import('@/views/inheritor/logs/index.vue'),
                meta: { title: '传承日志 - 传承人工作台', requiresAuth: true, role: 'INHERITOR' }
            },
            {
                path: 'artworks',
                name: 'InheritorArtworks',
                component: () => import('@/views/inheritor/artworks/index.vue'),
                meta: { title: '作品档案簿 - 传承人工作台', requiresAuth: true, role: 'INHERITOR' }
            },
            {
                path: 'messages',
                name: 'InheritorMessages',
                component: () => import('@/views/inheritor/messages/index.vue'),
                meta: { title: '消息与咨询 - 传承人工作台', requiresAuth: true, role: 'INHERITOR' }
            }
        ]
    },
    {
        path: '/user',
        name: 'UserLayout',
        component: () => import('@/layout/UserLayout.vue'),
        redirect: '/user/center',
        children: [
            {
                path: 'center',
                name: 'UserCenter',
                component: () => import('@/views/user/center/index.vue'),
                meta: { title: '个人中心 - 聊城非遗馆', requiresAuth: true, role: 'USER' }
            },
            {
                path: 'collections',
                name: 'UserCollections',
                component: () => import('@/views/user/collections/index.vue'),
                meta: { title: '我的收藏 - 个人中心', requiresAuth: true, role: 'USER' }
            },
            {
                path: 'enrollments',
                name: 'UserEnrollments',
                component: () => import('@/views/user/enrollments/index.vue'),
                meta: { title: '活动报名记录 - 个人中心', requiresAuth: true, role: 'USER' }
            },
            {
                path: 'consultations',
                name: 'UserConsultations',
                component: () => import('@/views/user/consultations/index.vue'),
                meta: { title: '我的咨询 - 个人中心', requiresAuth: true, role: 'USER' }
            },
            {
                path: 'clues',
                name: 'UserClues',
                component: () => import('@/views/user/clues/index.vue'),
                meta: { title: '我的上报线索 - 个人中心', requiresAuth: true, role: 'USER' }
            },
            {
                path: 'settings',
                name: 'UserSettings',
                component: () => import('@/views/user/settings/index.vue'),
                meta: { title: '账号设置 - 个人中心', requiresAuth: true, role: 'USER' }
            }
        ]
    },
    // 匹配不到路由时重定向（404等后续可以完善）
    {
        path: '/:pathMatch(.*)*',
        redirect: '/admin/dashboard'
    }
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
    const token = localStorage.getItem('token')
    const userStr = localStorage.getItem('user')
    const user = userStr ? JSON.parse(userStr) : null

    // 设置网页标题
    document.title = (to.meta.title as string) || '聊城非遗馆'

    // 需要登录权限的页面
    if (to.meta.requiresAuth) {
        if (!token) {
            ElMessage.warning('请先登录平台')
            next({ path: '/portal/auth', query: { redirect: to.fullPath } })
        } else {
            // 需要角色校验的页面 (ADMIN/INHERITOR/USER)
            if (to.meta.role && user?.role !== to.meta.role) {
                ElMessage.error('无权限访问此页面')
                next(false)
            } else {
                next()
            }
        }
    } else {
        // 无需登录，直接放行（如首页、公共浏览）
        next()
    }
})

export default router
