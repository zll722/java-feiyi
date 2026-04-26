<template>
  <div class="project-detail-container" v-loading="loading">
    <template v-if="projectData">
      <div class="detail-banner" :style="{ backgroundImage: `url(${normalizeImageUrl(projectData.coverImage || 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg')})` }">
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
            <section class="detail-section">
              <div class="section-title">
                <h2>项目简介</h2>
                <div class="title-line"></div>
              </div>
              <p class="paragraph-text">{{ projectData.summary || '暂无简介' }}</p>
            </section>

            <section class="detail-section" v-if="projectData.history">
              <div class="section-title">
                <h2>历史渊源</h2>
                <div class="title-line"></div>
              </div>
              <div class="rich-text-content" v-html="projectData.history"></div>
            </section>

            <section class="detail-section" v-if="projectData.craftProcess">
              <div class="section-title">
                <h2>制作工艺</h2>
                <div class="title-line"></div>
              </div>
              <div class="rich-text-content" v-html="projectData.craftProcess"></div>
            </section>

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
                      <el-image v-if="step.imageUrl" :src="normalizeImageUrl(step.imageUrl)" :preview-src-list="[normalizeImageUrl(step.imageUrl)]" class="step-img" fit="cover" />
                    </div>
                  </template>
                </el-step>
              </el-steps>
            </section>

            <section class="detail-section" v-if="projectData.mediaList?.length">
              <div class="section-title">
                <h2>相关多媒体与文献</h2>
                <div class="title-line"></div>
              </div>
              <el-row :gutter="15" class="media-list">
                <el-col :span="8" v-for="media in projectData.mediaList" :key="media.id" style="margin-bottom: 15px;">
                  <el-card shadow="hover" class="media-card" :body-style="{ padding: '10px' }">
                    <div class="media-preview" @click="handleMediaClick(media)">
                      <img v-if="media.type === 'IMAGE'" :src="normalizeImageUrl(media.fileUrl)" class="media-img" />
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

            <section class="detail-section">
              <div class="section-title">
                <h2>大家在说</h2>
                <div class="title-line"></div>
              </div>

              <div class="ugc-panel">
                <div class="ugc-panel-header">
                  <div>
                    <div class="ugc-panel-title">非遗共建内容</div>
                    <div class="ugc-panel-subtitle">上传老照片、分享非遗故事，审核通过后会展示在这里</div>
                  </div>
                  <div class="ugc-panel-actions">
                    <el-button plain type="warning" @click="openUgcDialog('PHOTO')">上传老照片</el-button>
                    <el-button plain type="success" @click="openUgcDialog('STORY')">分享非遗故事</el-button>
                  </div>
                </div>
                <el-empty v-if="!ugcList.length" description="暂无已展示的共建内容" />
                <div v-else class="ugc-list">
                  <div v-for="item in ugcList" :key="item.id" class="ugc-item">
                    <div class="ugc-user">
                      <el-avatar :src="item.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :size="36" />
                      <div>
                        <div class="ugc-username">{{ item.username }}</div>
                        <div class="ugc-type">{{ item.type === 'PHOTO' ? '老照片' : '非遗故事' }}</div>
                      </div>
                    </div>
                    <div class="ugc-content">{{ item.content }}</div>
                    <div v-if="parseImages(item.images).length" class="ugc-images">
                      <el-image v-for="img in parseImages(item.images)" :key="img" :src="img" :preview-src-list="parseImages(item.images)" class="ugc-image" fit="cover" />
                    </div>
                  </div>
                </div>
              </div>

              <div class="comment-publish">
                <div class="comment-score">
                  <span class="comment-score-label">给项目打分: </span>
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
                <div class="comment-submit">
                  <el-button type="primary" :loading="submittingComment" @click="handlePostComment">发布评论</el-button>
                </div>
              </div>

              <div class="comment-list" v-loading="loadingComments">
                <el-empty v-if="commentTotal === 0" description="暂无评论，快来抢沙发吧" />
                <template v-else>
                  <div class="comment-item" v-for="c in commentList" :key="c.id">
                    <el-avatar :src="c.userAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :size="48" />
                    <div class="comment-main">
                      <div class="comment-head">
                        <span class="comment-user">{{ c.username }}</span>
                        <span class="comment-time">{{ formatTime(c.createTime) }}</span>
                      </div>
                      <div class="comment-score-view" v-if="c.score">
                        <el-rate :model-value="c.score" disabled show-score text-color="#ff9900" score-template="{value} 星" />
                      </div>
                      <div class="comment-content">{{ c.content }}</div>
                    </div>
                  </div>
                  <div class="comment-pagination" v-if="commentTotal > 0">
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
            <el-card class="action-card" shadow="hover">
              <div class="action-btns">
                <el-button :type="isCollected ? 'info' : 'warning'" plain :icon="Star" class="full-btn" :loading="collecting" @click="toggleCollection">
                  {{ isCollected ? '已收藏' : '收藏本项目' }}
                </el-button>
                <el-button type="success" plain :icon="Share" class="full-btn" @click="handleShare">分享传承</el-button>
                <el-button type="primary" plain :icon="Edit" class="full-btn" @click="openUgcDialog('PHOTO')">提供老照片/故事</el-button>
              </div>
            </el-card>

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

  <el-dialog v-model="ugcDialogVisible" :title="ugcForm.type === 'PHOTO' ? '上传老照片' : '分享非遗故事'" width="620px">
    <div class="ugc-dialog-intro" v-if="ugcForm.type === 'PHOTO'">
      <div class="ugc-dialog-title">留下与非遗项目相关的老照片</div>
      <div class="ugc-dialog-tip">支持本地上传，审核通过后会展示在项目详情页</div>
    </div>
    <el-form label-position="top">
      <el-form-item label="内容说明">
        <el-input v-model="ugcForm.content" type="textarea" :rows="5" maxlength="500" show-word-limit placeholder="请输入照片背后的时间、地点、人物或故事" />
      </el-form-item>
      <el-form-item v-if="ugcForm.type === 'PHOTO'" label="上传本地照片">
        <el-upload
          class="ugc-upload"
          action="/api/media/upload?type=IMAGE"
          :headers="uploadHeaders"
          :show-file-list="false"
          :before-upload="beforeUgcUpload"
          :on-success="handleUgcUploadSuccess"
        >
          <div class="ugc-upload-trigger" :class="{ 'has-image': ugcPreviewImages.length > 0 }">
            <img v-if="ugcPreviewImages.length" :src="ugcPreviewImages[0]" class="ugc-upload-preview" />
            <template v-else>
              <el-icon class="ugc-upload-icon"><Plus /></el-icon>
              <div class="ugc-upload-title">点击上传照片</div>
              <div class="ugc-upload-tip">支持 JPG / PNG / GIF / WEBP，单张不超过 5MB</div>
            </template>
          </div>
        </el-upload>
        <div v-if="ugcPreviewImages.length" class="ugc-preview-list">
          <div v-for="img in ugcPreviewImages" :key="img" class="ugc-preview-card">
            <el-image :src="img" :preview-src-list="ugcPreviewImages" fit="cover" class="ugc-preview-image" />
          </div>
        </div>
      </el-form-item>
      <el-form-item label="图片链接">
        <el-input v-model="ugcForm.images" type="textarea" :rows="3" placeholder="可输入 JSON 数组或英文逗号分隔的图片地址，也可直接上传本地照片" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="ugcDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="submittingUgc" @click="submitUgc">提交审核</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Menu, Location, View, Star, Share, Edit, VideoPlay, Document, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { getPublicComments, postUserComment } from '@/api/portal/comment'
import { getPortalProjectUgc, submitProjectUgc } from '@/api/portalUgc'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const projectData = ref<any>(null)

const isCollected = ref(false)
const collecting = ref(false)

const ugcList = ref<any[]>([])
const ugcDialogVisible = ref(false)
const submittingUgc = ref(false)
const ugcForm = ref({ type: 'PHOTO', content: '', images: '' })
const uploadHeaders = {
  Authorization: 'Bearer ' + (localStorage.getItem('token') || '')
}

const normalizeImageUrl = (url?: string) => {
  if (!url) return ''
  const trimmed = url.trim()
  if (!trimmed) return ''
  if (/^https?:\/\//i.test(trimmed)) {
    return trimmed.replace(/^http:\/\/localhost:8080/i, window.location.origin).replace(/^http:\/\/127\.0\.0\.1:8080/i, window.location.origin)
  }
  if (trimmed.startsWith('/files/')) {
    return trimmed
  }
  if (trimmed.startsWith('files/')) {
    return `/${trimmed}`
  }
  return trimmed
}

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
    loadUgc()
  }
}

const checkCollectionStatus = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) return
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
  const fileUrl = normalizeImageUrl(media.fileUrl)
  if (media.type === 'IMAGE' || media.type === 'VIDEO') {
    window.open(fileUrl, '_blank')
  } else if (media.type === 'DOCUMENT') {
    window.open(fileUrl, '_blank')
  }
}

const getLevelText = (code: string) => {
  const map: Record<string, string> = { NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }
  return map[code] || '未知级别'
}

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
    loadDetail()
  } catch (err) {} finally {
    submittingComment.value = false
  }
}

const loadUgc = async () => {
  const id = route.params.id
  if (!id) return
  try {
    const res: any = await getPortalProjectUgc(id as string)
    ugcList.value = Array.isArray(res) ? res : []
  } catch {
    ugcList.value = []
  }
}

const openUgcDialog = (type: 'PHOTO' | 'STORY') => {
  const userToken = localStorage.getItem('token')
  if (!userToken) {
    ElMessage.warning('请先登录后再参与共建')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  uploadHeaders.Authorization = 'Bearer ' + userToken
  ugcForm.value = { type, content: '', images: '' }
  ugcDialogVisible.value = true
}

const beforeUgcUpload = (file: any) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('上传图片只能是 JPG/PNG/GIF/WEBP 格式!')
  if (!isLt5M) ElMessage.error('不能超过 5MB!')
  return isImage && isLt5M
}

const handleUgcUploadSuccess = (res: any) => {
  if (res.code === 200) {
    const fileUrl = normalizeImageUrl(res.data?.fileUrl || res.data)
    const currentImages = parseImages(ugcForm.value.images)
    ugcForm.value.images = JSON.stringify([...currentImages, fileUrl])
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const submitUgc = async () => {
  if (!ugcForm.value.content.trim()) {
    ElMessage.warning('请输入内容说明')
    return
  }
  submittingUgc.value = true
  try {
    await submitProjectUgc({
      projectId: Number(route.params.id),
      type: ugcForm.value.type,
      content: ugcForm.value.content,
      images: ugcForm.value.images
    })
    ElMessage.success('提交成功，等待管理员审核后展示')
    ugcDialogVisible.value = false
    ugcForm.value = { type: 'PHOTO', content: '', images: '' }
  } catch (err: any) {
    ElMessage.error(err.message || '提交失败')
  } finally {
    submittingUgc.value = false
  }
}

const parseImages = (images?: string) => {
  if (!images) return []
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed.map(item => normalizeImageUrl(String(item))).filter(Boolean) : []
  } catch {
    return images.split(',').map(item => normalizeImageUrl(item)).filter(Boolean)
  }
}

const ugcPreviewImages = computed(() => parseImages(ugcForm.value.images))

const formatTime = (timeStr: string) => {
  if (!timeStr) return ''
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
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(to bottom, rgba(0,0,0,0.1), rgba(0,0,0,0.7));
    display: flex;
    align-items: flex-end;
    padding-bottom: 40px;
  }
}

.content-wrapper {
  width: 1200px;
  margin: 0 auto;
  color: #fff;
}

.level-tag {
  margin-bottom: 16px;
}

.project-title {
  font-size: 42px;
  margin: 0 0 16px;
  font-family: "Noto Serif SC", serif;
}

.project-meta {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  font-size: 15px;

  span {
    display: inline-flex;
    align-items: center;
    gap: 6px;
  }
}

.tags-wrapper {
  margin-top: 18px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.custom-tag {
  border: none;
}

.main-content {
  width: 1200px;
  margin: 32px auto 48px;
}

.detail-section {
  margin-bottom: 28px;
  background: #fff;
  border-radius: 18px;
  padding: 26px 28px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.04);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 18px;

  h2 {
    margin: 0;
    font-size: 24px;
    color: #303133;
    font-family: "Noto Serif SC", serif;
  }
}

.title-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, rgba(230, 162, 60, 0.7), rgba(230, 162, 60, 0));
}

.paragraph-text {
  margin: 0;
  line-height: 1.9;
  color: #606266;
}

.rich-text-content {
  color: #606266;
  line-height: 1.9;

  :deep(p) {
    line-height: 1.9;
  }

  :deep(img) {
    max-width: 100%;
    border-radius: 12px;
  }
}

.step-desc {
  padding-bottom: 16px;

  p {
    margin: 0 0 12px;
    line-height: 1.8;
    color: #606266;
  }
}

.step-img {
  width: 320px;
  max-width: 100%;
  border-radius: 12px;
  overflow: hidden;
}

.media-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 12px;
}

.media-video-cover,
.media-doc-cover {
  height: 160px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #606266;
}

.play-icon,
.doc-icon {
  font-size: 34px;
  margin-bottom: 8px;
}

.ugc-panel {
  border: 1px solid #eee6d9;
  border-radius: 18px;
  background: linear-gradient(180deg, #fffdf9 0%, #fff 100%);
  padding: 22px;
}

.ugc-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.ugc-panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
}

.ugc-panel-subtitle {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
}

.ugc-panel-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.ugc-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ugc-item {
  padding: 18px;
  border-radius: 16px;
  background: #fff;
  border: 1px solid #f0e7d9;
}

.ugc-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ugc-username {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.ugc-type {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.ugc-content {
  margin-top: 12px;
  line-height: 1.8;
  color: #606266;
}

.ugc-images {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 14px;
}

.ugc-image {
  width: 160px;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
}

.comment-publish {
  margin-top: 24px;
  padding: 22px;
  border-radius: 18px;
  background: #fff;
  border: 1px solid #ebeef5;
}

.comment-score {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.comment-score-label {
  color: #606266;
}

.comment-submit {
  display: flex;
  justify-content: flex-end;
}

.comment-list {
  margin-top: 22px;
}

.comment-item {
  display: flex;
  gap: 16px;
  padding: 18px 0;
  border-bottom: 1px solid #f2f4f7;
}

.comment-main {
  flex: 1;
}

.comment-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-user {
  font-weight: 600;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  margin-top: 8px;
  line-height: 1.8;
  color: #606266;
}

.comment-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.action-card,
.sidebar-section {
  margin-bottom: 20px;
  border-radius: 18px;
}

.action-btns {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.full-btn {
  width: 100%;
}

.sidebar-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;

  h3 {
    margin: 0;
    font-size: 18px;
    color: #303133;
  }
}

.view-all {
  font-size: 12px;
  color: #909399;
}

.inheritor-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.inheritor-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;

  .info {
    flex: 1;
  }

  h4 {
    margin: 0 0 4px;
    color: #303133;
  }

  p {
    margin: 0;
    color: #909399;
    font-size: 13px;
  }
}

.data-overview {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.data-item {
  padding: 16px;
  border-radius: 14px;
  background: #faf8f4;
  text-align: center;

  .num {
    font-size: 22px;
    font-weight: 700;
    color: #303133;
  }

  .label {
    margin-top: 6px;
    font-size: 12px;
    color: #909399;
  }
}

.ugc-dialog-intro {
  margin-bottom: 16px;
  padding: 16px 18px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(230, 162, 60, 0.12), rgba(64, 158, 255, 0.08));
}

.ugc-dialog-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.ugc-dialog-tip {
  margin-top: 6px;
  font-size: 13px;
  color: #909399;
}

.ugc-upload-trigger {
  width: 100%;
  min-height: 200px;
  border: 1px dashed #d0d7de;
  border-radius: 16px;
  background: linear-gradient(180deg, #fcfcfd 0%, #f7f9fc 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.2s ease;
  padding: 24px;
  box-sizing: border-box;

  &:hover {
    border-color: #409eff;
    box-shadow: 0 10px 24px rgba(64, 158, 255, 0.12);
  }

  &.has-image {
    padding: 0;
    min-height: 240px;
  }
}

.ugc-upload-icon {
  font-size: 30px;
  color: #409eff;
  margin-bottom: 12px;
}

.ugc-upload-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.ugc-upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.ugc-upload-preview {
  width: 100%;
  height: 240px;
  object-fit: cover;
  display: block;
}

.ugc-preview-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 14px;
}

.ugc-preview-card {
  width: 120px;
  height: 90px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  background: #fff;
}

.ugc-preview-image {
  width: 100%;
  height: 100%;
}
</style>
