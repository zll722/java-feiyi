<template>
  <div class="inheritor-detail-container" v-loading="loading">
    <div class="content-wrapper" v-if="inheritorData">
      <!-- 头部档案信息区 -->
      <div class="profile-header">
        <div class="header-bg"></div>
        <div class="profile-card">
          <el-avatar :size="120" :src="inheritorData.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" class="avatar" />
          <div class="profile-info">
            <div class="name-row">
              <h1 class="name">{{ inheritorData.realName }}</h1>
              <el-tag effect="dark" :color="getLevelColor(inheritorData.level)" class="level-tag">{{ getLevelText(inheritorData.level) }}传承人</el-tag>
            </div>
            
            <div class="meta-row">
              <span><el-icon><Location /></el-icon> {{ inheritorData.regionName }}</span>
              <span><el-icon><Tools /></el-icon> 专长：{{ inheritorData.specialty || '暂无' }}</span>
              <span class="view-count"><el-icon><View /></el-icon> 热度 {{ inheritorData.viewCount || 0 }}</span>
            </div>
            
            <div class="projects-row" v-if="inheritorData.projects?.length">
              <span class="label">代表项目：</span>
              <el-tag 
                v-for="p in inheritorData.projects" 
                :key="p.projectId" 
                :type="p.isPrimary ? 'danger' : 'info'" 
                effect="plain"
                class="proj-tag"
                @click="router.push(`/portal/projects/${p.projectId}`)"
              >
                {{ p.projectName }}
              </el-tag>
            </div>
          </div>
          <div class="action-zone">
            <el-button :type="isCollected ? 'info' : 'danger'" :icon="Star" round size="large" :loading="collecting" @click="toggleCollection">
              {{ isCollected ? '已关注' : '关注作者' }}
            </el-button>
            <el-button plain round size="large" :icon="ChatDotRound" @click="openConsultDialog">提问咨询</el-button>
          </div>
        </div>
      </div>

      <!-- 主体内容区 -->
      <el-row :gutter="30" class="main-body">
        <el-col :span="16">
          <section class="info-section">
            <div class="section-title">
              <h3>个人简介</h3>
              <div class="title-line"></div>
            </div>
            <p class="bio-text">{{ inheritorData.bio || '暂无详细介绍' }}</p>
          </section>

          <section class="info-section" v-if="inheritorData.honor">
            <div class="section-title">
              <h3>荣誉成就</h3>
              <div class="title-line"></div>
            </div>
            <div class="honor-text" v-html="inheritorData.honor"></div>
          </section>

          <section class="info-section">
            <div class="section-title">
              <h3>传承记录 (日志)</h3>
              <div class="title-line"></div>
            </div>
            <div v-if="portalLogs.length" class="log-list">
              <div v-for="log in portalLogs" :key="log.id" class="log-item">
                <div class="log-head">
                  <h4 class="log-title">{{ log.title }}</h4>
                  <span class="log-time">{{ formatTime(log.createTime) }}</span>
                </div>
                <p class="log-project" v-if="log.projectName">关联项目：{{ log.projectName }}</p>
                <div class="log-content">{{ log.content }}</div>
                <div v-if="parseImages(log.images).length" class="log-images">
                  <el-image
                    v-for="img in parseImages(log.images)"
                    :key="img"
                    :src="img"
                    :preview-src-list="parseImages(log.images)"
                    fit="cover"
                    class="log-image"
                  />
                </div>
              </div>
            </div>
            <el-empty v-else description="该传承人暂未发布日志" />
          </section>
        </el-col>
        
        <el-col :span="8">
          <div class="side-widget">
            <div class="widget-title">师傅与徒弟</div>
            <!-- 这里原本可以调用 /api/portal/lineage/tree 展示简单图谱或列表 -->
            <el-empty description="暂无传承谱系数据" :image-size="80" />
          </div>

          <div class="side-widget">
            <div class="widget-title">非遗数字作品</div>
            <el-empty description="暂未上传多媒体数字资产" :image-size="80" />
          </div>
        </el-col>
      </el-row>
    </div>
    
    <el-empty v-else-if="!loading" description="未找到该传承人档案" />

    <!-- 提问咨询弹窗 -->
    <el-dialog title="向传承人提问" v-model="consultDialogVisible" width="500px">
      <el-form ref="consultFormRef" :model="consultForm" :rules="consultRules">
        <el-form-item prop="content">
          <el-input 
            v-model="consultForm.content" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入您想咨询的问题，传承人会在看到后回复您..." 
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="consultDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submittingConsult" @click="submitConsult">发送提问</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Location, Tools, View, Star, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { getPortalInheritorLogs } from '@/api/portalInheritorLog'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const inheritorData = ref<any>(null)
const portalLogs = ref<any[]>([])

const isCollected = ref(false)
const collecting = ref(false)

const consultDialogVisible = ref(false)
const submittingConsult = ref(false)
const consultFormRef = ref()
const consultForm = reactive({ content: '' })
const consultRules = {
  content: [{ required: true, message: '咨询内容不能为空', trigger: 'blur' }]
}

const loadProfile = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res: any = await request.get(`/api/portal/inheritors/${id}/profile`)
    inheritorData.value = res
  } catch(e) {} finally { loading.value = false }
}

const loadPortalLogs = async () => {
  const id = route.params.id
  if (!id) return
  try {
    const res: any = await getPortalInheritorLogs(id as string)
    portalLogs.value = Array.isArray(res) ? res : []
  } catch (e) {
    portalLogs.value = []
  }
}

const checkCollectionStatus = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) return
  const id = route.params.id
  try {
    const res: any = await request.get(`/api/user/collections/INHERITOR/${id}/status`)
    isCollected.value = res || false
  } catch (err) {}
}

const toggleCollection = async () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) {
    ElMessage.warning('请先登录后再进行关注操作')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }

  const id = route.params.id
  collecting.value = true
  try {
    await request.post(`/api/user/collections/INHERITOR/${id}`)
    isCollected.value = !isCollected.value
    ElMessage.success(isCollected.value ? '已成功关注' : '已取消关注')
  } catch (err) {} finally {
    collecting.value = false
  }
}

const openConsultDialog = () => {
  const userToken = localStorage.getItem('token')
  if (!userToken) {
    ElMessage.warning('请先登录后再进行提问咨询')
    router.push(`/login?redirect=${encodeURIComponent(route.fullPath)}`)
    return
  }
  consultForm.content = ''
  consultDialogVisible.value = true
}

const submitConsult = () => {
  consultFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      submittingConsult.value = true
      try {
        const payload = {
            inheritorId: route.params.id,
            question: consultForm.content
        }
        await request.post('/api/user/consultations', payload)
        ElMessage.success('咨询消息发送成功，请耐心等待回复！')
        consultDialogVisible.value = false
      } catch (err: any) {
        ElMessage.error(err.message || '发送失败')
      } finally {
        submittingConsult.value = false
      }
    }
  })
}

const parseImages = (images?: string) => {
  if (!images) return []
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return images.split(',').map(item => item.trim()).filter(Boolean)
  }
}

const formatTime = (time?: string) => time ? time.replace('T', ' ').slice(0, 16) : ''
const getLevelText = (code: string) => ({ NATIONAL: '国家级', PROVINCIAL: '省级', MUNICIPAL: '市级', COUNTY: '县级' }[code] || '未知')
const getLevelColor = (code: string) => ({ NATIONAL: '#c0392b', PROVINCIAL: '#d35400', MUNICIPAL: '#27ae60', COUNTY: '#2980b9' }[code] || '#95a5a6')

onMounted(() => {
  loadProfile()
  loadPortalLogs()
  checkCollectionStatus()
})
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.inheritor-detail-container {
  background: #f4f6f9; min-height: calc(100vh - 64px); padding-bottom: 50px;
}

.content-wrapper { max-width: 1200px; margin: 0 auto; }

.profile-header {
  position: relative; margin-bottom: 30px;
  .header-bg { height: 180px; background: linear-gradient(135deg, $primary-color, darken($primary-color, 15%)); border-radius: 0 0 12px 12px; }
  
  .profile-card {
    margin: -80px 40px 0; background: #fff; border-radius: 12px; padding: 30px 40px; box-shadow: 0 8px 24px rgba(0,0,0,0.08);
    display: flex; align-items: flex-start; gap: 30px; position: relative;
    
    .avatar { border: 4px solid #fff; box-shadow: 0 4px 12px rgba(0,0,0,0.1); background: #fff; }
    
    .profile-info {
      flex: 1; padding-top: 10px;
      .name-row {
        display: flex; align-items: center; gap: 15px; margin-bottom: 12px;
        .name { margin: 0; font-size: 28px; color: #333; font-family: "Noto Serif SC", serif; }
        .level-tag { border: none; }
      }
      .meta-row {
        display: flex; gap: 20px; color: #666; font-size: 14px; margin-bottom: 20px;
        span { display: flex; align-items: center; gap: 4px; }
        .view-count { color: #f39c12; }
      }
      .projects-row {
        display: flex; align-items: center; flex-wrap: wrap; gap: 10px;
        .label { font-size: 14px; color: #999; }
        .proj-tag { cursor: pointer; &:hover { opacity: 0.8; } }
      }
    }

    .action-zone { display: flex; flex-direction: column; gap: 15px; padding-top: 10px; }
  }
}

.main-body { padding: 0 40px; }

.info-section {
  background: #fff; padding: 30px; border-radius: 12px; margin-bottom: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  
  .section-title {
    margin-bottom: 20px;
    h3 { margin: 0 0 8px; font-size: 20px; color: #333; }
    .title-line { width: 30px; height: 3px; background: $primary-color; border-radius: 2px; }
  }

  .bio-text { font-size: 15px; line-height: 1.8; color: #555; text-align: justify; }
  .honor-text { font-size: 15px; line-height: 1.8; color: #555; :deep(p) { margin-bottom: 10px; } }
  .log-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  .log-item {
    padding: 18px;
    border-radius: 10px;
    background: #fafafa;
    border: 1px solid #f0f0f0;
  }
  .log-head {
    display: flex;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 10px;
  }
  .log-title {
    margin: 0;
    font-size: 16px;
    color: #333;
  }
  .log-time {
    color: #999;
    font-size: 13px;
    white-space: nowrap;
  }
  .log-project {
    margin: 0 0 10px;
    color: #999;
    font-size: 13px;
  }
  .log-content {
    color: #555;
    line-height: 1.8;
    white-space: pre-wrap;
  }
  .log-images {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 14px;
  }
  .log-image {
    width: 140px;
    height: 100px;
    border-radius: 8px;
    overflow: hidden;
  }
}

.side-widget {
  background: #fff; padding: 25px; border-radius: 12px; margin-bottom: 30px; box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  .widget-title { font-size: 18px; color: #333; font-weight: bold; margin-bottom: 20px; border-bottom: 1px solid #f0f0f0; padding-bottom: 10px; }
}
</style>
