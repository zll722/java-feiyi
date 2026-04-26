<template>
  <div class="home-page">
    <!-- ===================== 轮播图 ===================== -->
    <section class="banner-section">
      <el-skeleton :loading="bannerLoading" animated>
        <template #template>
          <el-skeleton-item variant="image" style="width:100%;height:440px;" />
        </template>
        <template #default>
          <el-carousel
            trigger="click"
            height="440px"
            :interval="5000"
            arrow="always"
            indicator-position="outside"
          >
            <el-carousel-item v-for="item in banners" :key="item.id">
              <div
                class="banner-item"
                :style="{ backgroundImage: item.imageUrl ? `url(${item.imageUrl})` : '' }"
              >
                <div class="banner-overlay"></div>
                <div class="banner-content">
                  <h2 class="banner-title">{{ item.title }}</h2>
                  <p class="banner-desc" v-if="item.description">{{ item.description }}</p>
                  <el-button
                    v-if="item.linkUrl"
                    type="primary"
                    size="large"
                    class="banner-btn"
                    @click="item.linkUrl && $router.push(item.linkUrl)"
                  >
                    了解更多
                  </el-button>
                </div>
              </div>
            </el-carousel-item>
            <!-- 无轮播图时的默认占位 -->
            <el-carousel-item v-if="!banners.length && !bannerLoading">
              <div class="banner-placeholder">
                <div class="placeholder-content">
                  <h2>欢迎来到聊城非遗馆</h2>
                  <p>传承文化，守护非遗</p>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </template>
      </el-skeleton>
    </section>

    <!-- ===================== 统计数据条 ===================== -->
    <section class="stats-bar">
      <div class="stats-inner">
        <div class="stat-item">
          <span class="stat-num">{{ stats.projects }}</span>
          <span class="stat-label">非遗项目</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-num">{{ stats.inheritors }}</span>
          <span class="stat-label">传承人</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-num">{{ stats.activities }}</span>
          <span class="stat-label">活动场次</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-num">{{ stats.users }}</span>
          <span class="stat-label">参与人数</span>
        </div>
      </div>
    </section>

    <!-- ===================== 非遗推荐 ===================== -->
    <section class="section-wrap" id="projects">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title"><span class="bar"></span>精选非遗项目</h2>
          <el-button link type="primary" @click="$router.push('/portal/projects')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>

        <el-skeleton :loading="projectLoading" animated :count="6">
          <template #template>
            <div class="project-grid">
              <div v-for="i in 6" :key="i" class="project-card">
                <el-skeleton-item variant="image" style="height:200px;border-radius:8px 8px 0 0;" />
                <div style="padding:12px">
                  <el-skeleton-item variant="h3" style="width:60%;" />
                  <el-skeleton-item variant="text" style="margin-top:8px;width:40%;" />
                </div>
              </div>
            </div>
          </template>
          <template #default>
            <div class="project-grid" v-if="projects.length">
              <div
                class="project-card"
                v-for="item in projects"
                :key="item.id"
                @click="$router.push(`/portal/projects/${item.id}`)"
              >
                <div class="card-img-wrap">
                  <el-image
                    class="card-img"
                    :src="item.coverImage || defaultProjectImg"
                    :alt="item.name"
                    fit="cover"
                  >
                    <template #error>
                      <img :src="defaultProjectImg" class="card-img" />
                    </template>
                  </el-image>
                  <el-tag class="card-level-tag" size="small" :type="levelTagType(item.levelCode)">
                    {{ item.levelName || item.levelCode }}
                  </el-tag>
                </div>
                <div class="card-body">
                  <h3 class="card-title">{{ item.name }}</h3>
                  <p class="card-category">
                    <el-icon><Collection /></el-icon> {{ item.categoryName || '非遗项目' }}
                  </p>
                  <p class="card-desc">{{ item.description || '暂无描述' }}</p>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无非遗项目数据" />
          </template>
        </el-skeleton>
      </div>
    </section>

    <section class="section-wrap section-wrap--gray" v-if="announcements.length">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title"><span class="bar"></span>系统公告</h2>
        </div>
        <div class="announcement-list">
          <div class="announcement-card" v-for="item in announcements" :key="item.id" @click="openAnnouncement(item)">
            <div class="announcement-main">
              <div class="announcement-top">
                <el-tag v-if="item.isTop === 1" size="small" type="danger">置顶</el-tag>
                <h3 class="announcement-title">{{ item.title }}</h3>
              </div>
              <p class="announcement-content">{{ item.content }}</p>
            </div>
            <span class="announcement-time">{{ formatAnnouncementTime(item.createTime) }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ===================== 近期活动 ===================== -->
    <section class="section-wrap section-wrap--gray" id="activities">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title"><span class="bar"></span>近期精彩活动</h2>
          <el-button link type="primary" @click="$router.push('/portal/activities')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>

        <el-skeleton :loading="activityLoading" animated :count="4">
          <template #template>
            <div class="activity-list">
              <el-skeleton-item v-for="i in 4" :key="i" variant="text" style="height:80px;margin-bottom:12px;border-radius:8px;" />
            </div>
          </template>
          <template #default>
            <div class="activity-list" v-if="activities.length">
              <div
                class="activity-card"
                v-for="item in activities"
                :key="item.id"
                @click="$router.push(`/portal/activities/${item.id}`)"
              >
                <div class="activity-date-block">
                  <span class="activity-month">{{ formatMonth(item.startTime) }}</span>
                  <span class="activity-day">{{ formatDay(item.startTime) }}</span>
                </div>
                <div class="activity-info">
                  <h3 class="activity-title">{{ item.title }}</h3>
                  <p class="activity-meta">
                    <el-icon><Location /></el-icon> {{ item.location || '地点待定' }}
                    <span class="sep">|</span>
                    <el-icon><Calendar /></el-icon> {{ item.startTime }}
                  </p>
                  <p class="activity-desc">{{ item.description }}</p>
                </div>
                <div class="activity-action">
                  <el-tag :type="activityStatusType(item.enrollStatus)" size="small">
                    {{ activityStatusLabel(item.enrollStatus) }}
                  </el-tag>
                  <el-button type="primary" size="small" class="enroll-btn" @click.stop="$router.push(`/portal/activities/${item.id}`)">
                    查看详情
                  </el-button>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无近期活动" />
          </template>
        </el-skeleton>
      </div>
    </section>

    <!-- ===================== 传承人风采 ===================== -->
    <section class="section-wrap" id="inheritors">
      <div class="section-inner">
        <div class="section-header">
          <h2 class="section-title"><span class="bar"></span>传承人风采</h2>
          <el-button link type="primary" @click="$router.push('/portal/inheritors')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>

        <el-skeleton :loading="inheritorLoading" animated :count="6">
          <template #template>
            <div class="inheritor-grid">
              <div v-for="i in 6" :key="i" class="inheritor-card">
                <el-skeleton-item variant="circle" style="width:80px;height:80px;margin:0 auto 12px;" />
                <el-skeleton-item variant="h3" style="width:50%;margin:0 auto;" />
              </div>
            </div>
          </template>
          <template #default>
            <div class="inheritor-grid" v-if="inheritors.length">
              <div
                class="inheritor-card"
                v-for="item in inheritors"
                :key="item.id"
                @click="$router.push(`/portal/inheritors/${item.id}`)"
              >
                <el-avatar
                  class="inheritor-avatar"
                  :size="80"
                  :src="item.avatarUrl || defaultAvatar"
                  fit="cover"
                />
                <h3 class="inheritor-name">{{ item.realName }}</h3>
                <p class="inheritor-level">
                  <el-tag size="small" :type="levelTagType(item.level)" effect="plain">
                    {{ levelLabel(item.level) }}
                  </el-tag>
                </p>
                <p class="inheritor-specialty">{{ item.specialty || '非遗传承人' }}</p>
              </div>
            </div>
            <el-empty v-else description="暂无传承人数据" />
          </template>
        </el-skeleton>
      </div>
    </section>

    <!-- ===================== 底部资讯 ===================== -->
    <section class="bottom-banner">
      <div class="bottom-inner">
        <div class="bottom-text">
          <h3>加入非遗保护行列</h3>
          <p>上报线索 · 参与活动 · 共同守护传统文化</p>
        </div>
        <div class="bottom-actions">
          <el-button type="primary" size="large" @click="$router.push('/portal/activities')">浏览活动</el-button>
          <el-button size="large" plain @click="$router.push('/user/clues')">上报线索</el-button>
        </div>
      </div>
    </section>
  </div>

  <el-dialog v-model="announcementDialogVisible" :title="selectedAnnouncement?.title || '系统公告'" width="680px">
    <div class="announcement-dialog-time" v-if="selectedAnnouncement?.createTime">
      发布时间：{{ formatAnnouncementTime(selectedAnnouncement.createTime) }}
    </div>
    <div class="announcement-dialog-content">{{ selectedAnnouncement?.content }}</div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ArrowRight, Collection, Location, Calendar } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { getPortalAnnouncements } from '@/api/portalAnnouncement'
import { getPortalHomeStats } from '@/api/portalHome'

const defaultProjectImg = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const stats = ref({ projects: 0, inheritors: 0, activities: 0, users: 0 })

const bannerLoading = ref(true)
const banners = ref<any[]>([])
const loadBanners = async () => {
  bannerLoading.value = true
  try {
    const res: any = await request.get('/api/portal/banners')
    banners.value = Array.isArray(res) ? res : []
  } catch (e) {
    banners.value = []
  } finally {
    bannerLoading.value = false
  }
}

const loadStats = async () => {
  try {
    const res: any = await getPortalHomeStats()
    stats.value = {
      projects: Number(res?.projects || 0),
      inheritors: Number(res?.inheritors || 0),
      activities: Number(res?.activities || 0),
      users: Number(res?.users || 0)
    }
  } catch (e) {
    stats.value = { projects: 0, inheritors: 0, activities: 0, users: 0 }
  }
}

const projectLoading = ref(true)
const projects = ref<any[]>([])
const loadProjects = async () => {
  projectLoading.value = true
  try {
    const res: any = await request.get('/api/portal/projects', { params: { current: 1, size: 6 } })
    projects.value = res?.records || []
  } catch (e) {
    projects.value = []
  } finally {
    projectLoading.value = false
  }
}

const announcements = ref<any[]>([])
const announcementDialogVisible = ref(false)
const selectedAnnouncement = ref<any>(null)
const loadAnnouncements = async () => {
  try {
    const res: any = await getPortalAnnouncements()
    announcements.value = Array.isArray(res) ? res : []
  } catch (e) {
    announcements.value = []
  }
}
const openAnnouncement = (item: any) => {
  selectedAnnouncement.value = item
  announcementDialogVisible.value = true
}

const activityLoading = ref(true)
const activities = ref<any[]>([])
const loadActivities = async () => {
  activityLoading.value = true
  try {
    const res: any = await request.get('/api/portal/activities', { params: { current: 1, size: 4 } })
    activities.value = res?.records || []
  } catch (e) {
    activities.value = []
  } finally {
    activityLoading.value = false
  }
}

const inheritorLoading = ref(true)
const inheritors = ref<any[]>([])
const loadInheritors = async () => {
  inheritorLoading.value = true
  try {
    const res: any = await request.get('/api/portal/inheritors', { params: { current: 1, size: 6 } })
    inheritors.value = res?.records || []
  } catch (e) {
    inheritors.value = []
  } finally {
    inheritorLoading.value = false
  }
}

const formatMonth = (t: string) => t ? new Date(t).toLocaleDateString('zh-CN', { month: 'short' }).replace('月', '') + '月' : '--'
const formatDay = (t: string) => t ? new Date(t).getDate().toString().padStart(2, '0') : '--'
const formatAnnouncementTime = (t: string) => t ? t.replace('T', ' ').slice(0, 16) : ''

const levelTagType = (level: string): any => {
  const map: Record<string, string> = { NATIONAL: 'danger', PROVINCIAL: 'warning', MUNICIPAL: 'success', COUNTY: 'info' }
  return map[level] || 'info'
}
const levelLabel = (level: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[level] || level || '传承人'
}
const activityStatusType = (s: string): any => {
  const map: Record<string, string> = { OPEN: 'success', CLOSED: 'info', FULL: 'warning', CANCELLED: 'danger' }
  return map[s] || 'info'
}
const activityStatusLabel = (s: string) => {
  const map: Record<string, string> = { OPEN: '报名中', CLOSED: '已截止', FULL: '已满员', CANCELLED: '已取消' }
  return map[s] || s || '进行中'
}

onMounted(() => {
  loadStats()
  loadBanners()
  loadProjects()
  loadAnnouncements()
  loadActivities()
  loadInheritors()
})
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.home-page { background: #f9f6f0; }

// =================== Banner ===================
.banner-section { position: relative; }
.banner-item {
  position: relative;
  width: 100%; height: 100%;
  background-size: cover;
  background-position: center;
  background-color: #2c1810;
}
.banner-overlay {
  position: absolute; inset: 0;
  background: linear-gradient(to bottom, rgba(0,0,0,.1) 30%, rgba(0,0,0,.7));
}
.banner-content {
  position: absolute; bottom: 60px; left: 10%; right: 10%; color: #fff; z-index: 2;
  .banner-title { font-size: 38px; font-weight: bold; margin: 0 0 12px; text-shadow: 0 2px 8px rgba(0,0,0,.5); }
  .banner-desc  { font-size: 16px; margin: 0 0 20px; opacity: .85; }
  .banner-btn   { letter-spacing: 2px; font-size: 15px; }
}
.banner-placeholder {
  width: 100%; height: 100%;
  background: linear-gradient(135deg, #8B3A3A 0%, #c0392b 50%, #922B21 100%);
  display: flex; align-items: center; justify-content: center;
  .placeholder-content { color: #fff; text-align: center;
    h2 { font-size: 36px; margin: 0 0 12px; letter-spacing: 4px; }
    p  { font-size: 18px; opacity: .8; letter-spacing: 6px; }
  }
}

// =================== Stats Bar ===================
.stats-bar {
  background: $primary-color;
  padding: 18px 0;
}
.stats-inner {
  max-width: 1100px; margin: 0 auto;
  display: flex; align-items: center; justify-content: center; gap: 0;
}
.stat-item {
  display: flex; flex-direction: column; align-items: center; gap: 4px; padding: 0 60px;
  .stat-num   { font-size: 28px; font-weight: bold; color: #fff; }
  .stat-label { font-size: 13px; color: rgba(255,255,255,.75); letter-spacing: 2px; }
}
.stat-divider { width: 1px; height: 40px; background: rgba(255,255,255,.3); }

// =================== Section Layout ===================
.section-wrap {
  padding: 60px 0;
  &--gray { background: #f3ede3; }
}
.section-inner { max-width: 1200px; margin: 0 auto; padding: 0 24px; }
.section-header {
  display: flex; align-items: center; justify-content: space-between; margin-bottom: 28px;
}
.section-title {
  font-size: 24px; font-weight: bold; color: #2c1810; margin: 0;
  display: flex; align-items: center; gap: 10px;
  .bar { display: inline-block; width: 4px; height: 22px; background: $primary-color; border-radius: 2px; }
}

// =================== Project Grid ===================
.announcement-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}
.announcement-card {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px;
  border-radius: 14px;
  background: #fff;
  cursor: pointer;
  transition: all .2s ease;
  box-shadow: 0 6px 18px rgba(0,0,0,.05);
  &:hover { transform: translateY(-2px); box-shadow: 0 10px 24px rgba(0,0,0,.08); }
}
.announcement-main { flex: 1; min-width: 0; }
.announcement-top { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.announcement-title { margin: 0; font-size: 18px; color: #2c3e50; }
.announcement-content {
  margin: 0;
  color: #666;
  line-height: 1.8;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.announcement-time { color: #999; font-size: 13px; white-space: nowrap; }
.announcement-dialog-time { margin-bottom: 12px; color: #999; font-size: 13px; }
.announcement-dialog-content { color: #555; line-height: 1.9; white-space: pre-wrap; }

.project-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  @media (max-width: 900px) { grid-template-columns: repeat(2, 1fr); }
  @media (max-width: 600px) { grid-template-columns: 1fr; }
}
.project-card {
  background: #fff; border-radius: 10px; overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,.06);
  cursor: pointer; transition: transform .25s, box-shadow .25s;
  &:hover { transform: translateY(-6px); box-shadow: 0 8px 24px rgba(0,0,0,.12); }
}
.card-img-wrap { position: relative; overflow: hidden; height: 200px; }
.card-img {
  width: 100%; height: 100%; object-fit: cover;
  transition: transform .4s;
  .project-card:hover & { transform: scale(1.06); }
}
.card-level-tag {
  position: absolute; top: 10px; left: 10px; border: none;
}
.card-body { padding: 16px; }
.card-title { font-size: 16px; font-weight: bold; color: #2c1810; margin: 0 0 6px; }
.card-category { font-size: 13px; color: #888; margin: 0 0 8px; display: flex; align-items: center; gap: 4px; }
.card-desc {
  font-size: 13px; color: #666; line-height: 1.6; margin: 0;
  display: -webkit-box; -webkit-line-clamp: 2; line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

// =================== Activity List ===================
.activity-list { display: flex; flex-direction: column; gap: 16px; }
.activity-card {
  background: #fff; border-radius: 10px; padding: 20px 24px;
  display: flex; align-items: center; gap: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,.05);
  cursor: pointer; transition: box-shadow .25s, transform .25s;
  &:hover { box-shadow: 0 6px 20px rgba(0,0,0,.1); transform: translateX(4px); }
}
.activity-date-block {
  min-width: 56px; display: flex; flex-direction: column; align-items: center;
  background: #f9f0ec; border-radius: 8px; padding: 8px 12px;
  .activity-month { font-size: 12px; color: $primary-color; font-weight: 500; }
  .activity-day   { font-size: 24px; font-weight: bold; color: #2c1810; line-height: 1; }
}
.activity-info { flex: 1; min-width: 0; }
.activity-title { font-size: 16px; font-weight: bold; color: #2c1810; margin: 0 0 6px; }
.activity-meta  { font-size: 13px; color: #888; margin: 0 0 6px; display: flex; align-items: center; gap: 6px; .sep { color: #ddd; } }
.activity-desc  { font-size: 13px; color: #666; line-height: 1.5; margin: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.activity-action { display: flex; flex-direction: column; align-items: center; gap: 10px; min-width: 88px; }
.enroll-btn { width: 88px; }

// =================== Inheritor Grid ===================
.inheritor-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  @media (max-width: 1100px) { grid-template-columns: repeat(4, 1fr); }
  @media (max-width: 700px)  { grid-template-columns: repeat(3, 1fr); }
}
.inheritor-card {
  background: #fff; border-radius: 12px; padding: 24px 12px;
  text-align: center; cursor: pointer;
  box-shadow: 0 2px 8px rgba(0,0,0,.05);
  transition: transform .25s, box-shadow .25s;
  &:hover { transform: translateY(-6px); box-shadow: 0 8px 20px rgba(0,0,0,.1); }
}
.inheritor-avatar { display: block; margin: 0 auto 12px; border: 3px solid #f5e5e5; }
.inheritor-name { font-size: 15px; font-weight: bold; color: #2c1810; margin: 0 0 8px; }
.inheritor-level { margin: 0 0 8px; }
.inheritor-specialty { font-size: 12px; color: #888; margin: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

// =================== Bottom Banner ===================
.bottom-banner {
  background: linear-gradient(135deg, #8B3A3A, #c0392b);
  padding: 48px 0;
}
.bottom-inner {
  max-width: 1000px; margin: 0 auto; padding: 0 24px;
  display: flex; align-items: center; justify-content: space-between; gap: 24px;
  @media (max-width: 700px) { flex-direction: column; text-align: center; }
}
.bottom-text {
  color: #fff;
  h3 { font-size: 26px; margin: 0 0 8px; letter-spacing: 2px; }
  p  { font-size: 14px; opacity: .8; margin: 0; letter-spacing: 3px; }
}
.bottom-actions { display: flex; gap: 16px; white-space: nowrap; }
</style>
