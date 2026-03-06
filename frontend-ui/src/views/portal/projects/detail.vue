<template>
  <div class="project-detail-container" v-loading="loading">
    <template v-if="projectData">
      <!-- 顶部 Banner 区 -->
      <div class="detail-banner" :style="{ backgroundImage: `url(${projectData.coverImage || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'})` }">
        <div class="banner-overlay">
          <div class="content-wrapper">
            <el-tag effect="dark" type="danger" size="large" class="level-tag">{{ getLevelText(projectData.levelCode) }}</el-tag>
            <h1 class="project-title">{{ projectData.name }}</h1>
            <div class="project-meta">
              <span><el-icon><Menu /></el-icon> {{ projectData.categoryName }}</span>
              <span><el-icon><Location /></el-icon> {{ projectData.regionName }}</span>
              <span><el-icon><View /></el-icon> {{ projectData.viewCount || 0 }} 次浏览</span>
            </div>
            <div class="tags-wrapper" v-if="projectData.tags?.length">
              <el-tag v-for="tag in projectData.tags" :key="tag" effect="plain" class="custom-tag">{{ tag }}</el-tag>
            </div>
          </div>
        </div>
      </div>

      <div class="main-content">
        <el-row :gutter="40">
          <el-col :span="16">
            <!-- 项目简介 -->
            <section class="detail-section">
              <div class="section-title">
                <h2>项目简介</h2>
                <div class="title-line"></div>
              </div>
              <p class="paragraph-text">{{ projectData.summary || '暂无简介' }}</p>
            </section>

            <!-- 历史渊源 -->
            <section class="detail-section" v-if="projectData.history">
              <div class="section-title">
                <h2>历史渊源</h2>
                <div class="title-line"></div>
              </div>
              <div class="rich-text-content" v-html="projectData.history"></div>
            </section>

            <!-- 制作工艺 -->
            <section class="detail-section" v-if="projectData.craftProcess">
              <div class="section-title">
                <h2>制作工艺</h2>
                <div class="title-line"></div>
              </div>
              <div class="rich-text-content" v-html="projectData.craftProcess"></div>
            </section>

             <!-- 工艺步骤 (如果有) -->
            <section class="detail-section" v-if="projectData.craftSteps?.length">
              <div class="section-title">
                <h2>工艺图解</h2>
                <div class="title-line"></div>
              </div>
              <el-steps direction="vertical">
                <el-step v-for="step in projectData.craftSteps" :key="step.stepNo" :title="`步骤 ${step.stepNo}: ${step.title}`">
                  <template #description>
                     <div class="step-desc">
                       <p>{{ step.content }}</p>
                       <el-image v-if="step.imageUrl" :src="step.imageUrl" :preview-src-list="[step.imageUrl]" class="step-img" fit="cover"/>
                     </div>
                  </template>
                </el-step>
              </el-steps>
            </section>

            <!-- 数字资产 (相关文件) -->
            <section class="detail-section" v-if="projectData.mediaList?.length">
              <div class="section-title">
                <h2>相关多媒体与文献</h2>
                <div class="title-line"></div>
              </div>
              <el-row :gutter="15" class="media-list">
                <el-col :span="8" v-for="media in projectData.mediaList" :key="media.id" style="margin-bottom: 15px;">
                  <el-card shadow="hover" class="media-card" :body-style="{ padding: '10px' }">
                    <div class="media-preview" @click="handleMediaClick(media)">
                      <img v-if="media.type === 'IMAGE'" :src="media.fileUrl" class="media-img" />
                      <div v-else-if="media.type === 'VIDEO'" class="media-video-cover">
                        <el-icon class="play-icon"><VideoPlay /></el-icon>
                        <span class="video-label">视频</span>
                      </div>
                      <div v-else class="media-doc-cover">
                        <el-icon class="doc-icon"><Document /></el-icon>
                        <span class="doc-label">文档</span>
                      </div>
                    </div>
                    <div class="media-info">
                      <h4 class="media-title text-ellipsis" :title="media.title">{{ media.title }}</h4>
                      <p class="media-desc text-ellipsis" :title="media.description">{{ media.description || '暂无描述' }}</p>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </section>

            <!-- 互动区：评论 / UGC占位 -->
            <section class="detail-section">
              <div class="section-title">
                <h2>大家在说</h2>
                <div class="title-line"></div>
              </div>
              
              <!-- 提交评论区 -->
              <div class="comment-publish" style="margin-bottom: 30px; padding: 20px; background: #fafafa; border-radius: 8px;">
                 <div style="margin-bottom: 12px; display: flex; align-items: center; gap: 10px;">
                    <span style="font-weight: bold; color: #333;">给项目打分: </span>
                    <el-rate v-model="commentForm.score" :colors="['#99A9BF', '#F7BA2A', '#FF9900']"></el-rate>
                 </div>
                 <el-input 
                    v-model="commentForm.content" 
                    type="textarea" 
                    :rows="3" 
                    placeholder="写下您的评价或提问，让更多人看到..." 
                    maxlength="500" 
                    show-word-limit
                    style="margin-bottom: 12px;"
                 />
                 <div style="text-align: right;">
                   <el-button type="primary" :loading="submittingComment" @click="handlePostComment">发布评论</el-button>
                 </div>
              </div>

              <!-- 评论列表区 -->
              <div class="comment-list" v-loading="loadingComments">
                 <el-empty v-if="commentTotal === 0" description="暂无评论，快来抢沙发吧" />
                 <template v-else>
                   <div class="comment-item" v-for="c in commentList" :key="c.id" style="display: flex; gap: 15px; margin-bottom: 24px; border-bottom: 1px solid #ebeef5; padding-bottom: 16px;">
                     <el-avatar :src="c.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :size="48" />
                     <div style="flex: 1;">
                       <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
                         <span style="font-weight: 600; color: #409EFF;">{{ c.username }}</span>
                         <span style="font-size: 13px; color: #999;">{{ formatTime(c.createTime) }}</span>
                       </div>
                       <div style="margin-bottom: 8px;" v-if="c.score">
                          <el-rate :model-value="c.score" disabled show-score text-color="#ff9900" score-template="{value} 星" />
                       </div>
                       <div style="color: #333; line-height: 1.6; font-size: 14px; white-space: pre-wrap;">{{ c.content }}</div>
                     </div>
                   </div>
                   <!-- 分页 -->
                   <div style="display: flex; justify-content: center; margin-top: 20px;" v-if="commentTotal > 0">
                     <el-pagination
                       background
                       layout="prev, pager, next"
                       :total="commentTotal"
                       v-model:current-page="commentPage"
                       :page-size="5"
                       @current-change="loadComments"
                     />
                   </div>
                 </template>
              </div>
            </section>
          </el-col>

          <el-col :span="8">
            <!-- 侧边栏：操作区 -->
            <el-card class="action-card" shadow="hover">
              <div class="action-btns">
                <el-button :type="isCollected ? 'info' : 'warning'" plain :icon="Star" class="full-btn" :loading="collecting" @click="toggleCollection">
                  {{ isCollected ? '已收藏' : '收藏本项目' }}
                </el-button>
                <el-button type="success" plain :icon="Share" class="full-btn" @click="handleShare">分享传承</el-button>
                <el-button type="primary" plain :icon="Edit" class="full-btn" @click="router.push('/user/clues')">提供线索/老照片</el-button>
              </div>
            </el-card>

            <!-- 侧边栏：代表性传承人 -->
            <div class="sidebar-section" v-if="projectData.inheritors?.length">
              <div class="sidebar-title">
                <h3>代表性传承人</h3>
                <span class="view-all">查看全部 ></span>
              </div>
              <div class="inheritor-list">
                <div class="inheritor-item" v-for="p in projectData.inheritors" :key="p.inheritorId" @click="router.push(`/portal/inheritors/${p.inheritorId}`)">
                  <el-avatar :size="50" :src="p.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                  <div class="info">
                    <h4>{{ p.realName }}</h4>
                    <p>{{ getLevelText(p.level || '') }}传承人</p>
                  </div>
                  <el-tag v-if="p.isPrimary" size="small" type="danger" effect="dark">代表性</el-tag>
                </div>
              </div>
            </div>

            <!-- 数据概览 -->
            <div class="sidebar-section">
               <div class="sidebar-title"><h3>数据概览</h3></div>
               <div class="data-overview">
                 <div class="data-item"><div class="num">{{ projectData.viewCount || 0 }}</div><div class="label">浏览量</div></div>
                 <div class="data-item"><div class="num">{{ projectData.collectCount || 0 }}</div><div class="label">收藏数</div></div>
                 <div class="data-item"><div class="num">{{ projectData.commentCount || 0 }}</div><div class="label">评价数</div></div>
                 <div class="data-item"><div class="num" style="color:#e6a23c">{{ projectData.scoreAvg || '0.0' }}</div><div class="label">综合评分</div></div>
               </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </template>
    
    <el-empty v-else-if="!loading" description="项目不存在或已下架" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu, Location, View, Star, Share, Edit, VideoPlay, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { getPublicComments, postUserComment } from '@/api/portal/comment'


const route = useRoute()
const router = useRouter()
const loading = ref(false)
const projectData = ref<any>(null)

// 收藏相关
const isCollected = ref(false)
const collecting = ref(false)

const loadDetail = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res: any = await request.get(`/api/portal/projects/${id}`)
    projectData.value = res
  } catch (err) {} finally {
    loading.value = false
    loadComments()
  }
}

const checkCollectionStatus = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) return // 未登录不检查收藏状态
  const id = route.params.id
  try {
    const res: any = await request.get(`/api/user/collections/PROJECT/${id}/status`)
    isCollected.value = res || false
  } catch (err) {}
}

const toggleCollection = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) {
    ElMessage.warning('请先登录后再进行收藏操作')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  
  const id = route.params.id
  collecting.value = true
  try {
    await request.post(`/api/user/collections/PROJECT/${id}`)
    isCollected.value = !isCollected.value
    if (projectData.value) {
        projectData.value.collectCount += isCollected.value ? 1 : -1
    }
    ElMessage.success(isCollected.value ? '已成功收藏' : '已取消收藏')
  } catch (err) {} finally {
    collecting.value = false
  }
}

const handleShare = () => {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板，快去分享吧！')
  }).catch(() => {
    ElMessage.info('复制失败，请手动复制浏览器地址栏的链接。')
  })
}

const handleMediaClick = (media: any) => {
  if (media.type === 'IMAGE' || media.type === 'VIDEO') {
    window.open(media.fileUrl, '_blank')
  } else if (media.type === 'DOCUMENT') {
    window.open(media.fileUrl, '_blank')
  }
}

const getLevelText = (code: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[code] || '未知级别'
}

// === 评论板块 ===
const commentList = ref<any[]>([])
const commentTotal = ref(0)
const commentPage = ref(1)
const loadingComments = ref(false)
const submittingComment = ref(false)
const commentForm = ref({ content: '', score: 5 })

const loadComments = async () => {
  const id = route.params.id
  if (!id) return
  loadingComments.value = true
  try {
    const res: any = await getPublicComments({
      targetType: 'PROJECT',
      targetId: id,
      current: commentPage.value,
      size: 5
    })
    commentList.value = res.records || []
    commentTotal.value = res.total || 0
  } catch (err) {} finally {
    loadingComments.value = false
  }
}

const handlePostComment = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) {
    ElMessage.warning('请登录后再参与评论打分！')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  if (!commentForm.value.content.trim()) {
    ElMessage.warning('评论内容不能为空！')
    return
  }
  submittingComment.value = true
  try {
    const id = route.params.id
    await postUserComment({
      targetType: 'PROJECT',
      targetId: id,
      content: commentForm.value.content,
      score: commentForm.value.score
    })
    ElMessage.success('发布评价成功！')
    commentForm.value.content = ''
    commentForm.value.score = 5
    commentPage.value = 1
    loadComments()
    loadDetail() // 重新拉取以更新统计分数
  } catch (err) {} finally {
    submittingComment.value = false
  }
}

const formatTime = (timeStr: string) => {
  if(!timeStr) return ''
  return timeStr.replace('T', ' ').slice(0, 16)
}

onMounted(() => {
  loadDetail()
  checkCollectionStatus()
})
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.project-detail-container {
  min-height: calc(100vh - 64px);
  background: #fdfdfd;
}

.detail-banner {
  height: 400px;
  background-size: cover;
  background-position: center;
  position: relative;

  .banner-overlay {
    position: absolute; top:0; left:0; right:0; bottom:0;
    background: linear-gradient(to bottom, rgba(0,0,0,0.1), rgba(0,0,0,0.7));
    display: flex; align-items: flex-end; padding-bottom: 40px;
  }

  .content-wrapper {
    max-width: 1200px; width: 100%; margin: 0 auto; color: #fff; padding: 0 20px;
    
    .level-tag { margin-bottom: 15px; font-weight: bold; border: none; }
    .project-title { font-size: 40px; margin: 0 0 15px; font-family: "Noto Serif SC", serif; text-shadow: 0 2px 4px rgba(0,0,0,0.5); }
    
    .project-meta {
      display: flex; gap: 30px; font-size: 16px; margin-bottom: 15px; text-shadow: 0 1px 2px rgba(0,0,0,0.5);
      span { display: flex; align-items: center; gap: 6px; }
    }
    
    .tags-wrapper {
      .custom-tag { margin-right: 10px; background: rgba(255,255,255,0.2); color: #fff; border: 1px solid rgba(255,255,255,0.4); }
    }
  }
}

.main-content {
  max-width: 1200px; margin: 40px auto; padding: 0 20px;
}

.detail-section {
  margin-bottom: 50px;
  
  .section-title {
    margin-bottom: 25px;
    h2 { font-size: 24px; color: #333; margin: 0 0 8px; font-family: "Noto Serif SC", serif; }
    .title-line { width: 40px; height: 3px; background: $primary-color; border-radius: 2px; }
  }

  .paragraph-text { font-size: 16px; line-height: 1.8; color: #444; text-align: justify; }
  
  .rich-text-content {
    font-size: 15px; line-height: 1.8; color: #444;
    :deep(img) { max-width: 100%; border-radius: 8px; margin: 10px 0; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
    :deep(p) { margin-bottom: 1em; }
  }

  .step-desc {
    margin-top: 10px;
    p { margin: 0 0 10px; color: #666; font-size: 14px; line-height: 1.6; }
    .step-img { width: 240px; height: 160px; border-radius: 6px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
  }

  /* 媒体列表样式 */
  .media-card {
    cursor: pointer; transition: transform 0.2s;
    &:hover { transform: translateY(-4px); }
  }
  .media-preview {
    height: 120px; overflow: hidden; border-radius: 4px; background: #f0f2f5; display: flex; align-items: center; justify-content: center; position: relative;
    .media-img { width: 100%; height: 100%; object-fit: cover; }
    .media-video-cover { background: #000; width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; position: relative; }
    .play-icon { font-size: 40px; color: rgba(255,255,255,0.8); }
    .video-label { position: absolute; bottom: 5px; right: 5px; background: rgba(0,0,0,0.6); color: #fff; font-size: 12px; padding: 2px 6px; border-radius: 4px; }
    .media-doc-cover { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; flex-direction: column; color: #909399; }
    .doc-icon { font-size: 40px; margin-bottom: 5px; }
    .doc-label { font-size: 13px; font-weight: bold; }
  }
  .media-info {
    margin-top: 10px;
    .media-title { margin: 0 0 4px; font-size: 14px; color: #333; }
    .media-desc { margin: 0; font-size: 12px; color: #999; }
  }
}

.action-card {
  margin-bottom: 30px; border-radius: 12px; border: none; box-shadow: 0 4px 16px rgba(0,0,0,0.05);
  .action-btns {
    display: flex; flex-direction: column; gap: 15px;
    .full-btn { width: 100%; margin: 0; height: 44px; font-size: 15px; letter-spacing: 1px; }
  }
}

.sidebar-section {
  background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 30px; box-shadow: 0 4px 16px rgba(0,0,0,0.05);
  
  .sidebar-title {
    display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; border-bottom: 1px solid #eee; padding-bottom: 12px;
    h3 { margin: 0; font-size: 18px; color: #333; border-left: 3px solid $primary-color; padding-left: 10px; }
    .view-all { font-size: 13px; color: #999; cursor: pointer; &:hover { color: $primary-color; } }
  }

  .inheritor-list {
    display: flex; flex-direction: column; gap: 15px;
    .inheritor-item {
      display: flex; align-items: center; gap: 12px; cursor: pointer; padding: 8px; border-radius: 8px; transition: background 0.3s;
      &:hover { background: #f5f7fa; }
      .info {
        flex: 1;
        h4 { margin: 0 0 4px; font-size: 15px; color: #333; }
        p { margin: 0; font-size: 12px; color: #999; }
      }
    }
  }

  .data-overview {
    display: grid; grid-template-columns: 1fr 1fr; gap: 20px;
    .data-item {
      text-align: center; background: #fafafa; padding: 15px 0; border-radius: 8px;
      .num { font-size: 24px; font-weight: bold; color: #333; margin-bottom: 4px; font-family: Arial, sans-serif; }
      .label { font-size: 13px; color: #999; }
    }
  }
}

.text-ellipsis { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
</style>
