<template>
  <div class="media-container">
    <el-card class="filter-card">
      <el-form :inline="true" :model="queryParams" class="demo-form-inline">
        <el-form-item label="资料名称">
          <el-input v-model="queryParams.fileName" placeholder="检索文件名" clearable />
        </el-form-item>
        
        <el-form-item label="资料类型">
          <el-select v-model="queryParams.mediaType" placeholder="全部" clearable style="width: 120px">
            <el-option label="图片" value="IMAGE" />
            <el-option label="视频" value="VIDEO" />
            <el-option label="文献/PDF" value="DOCUMENT" />
          </el-select>
        </el-form-item>

        <el-form-item label="审核状态">
          <el-select v-model="queryParams.auditStatus" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="success" :icon="Upload" @click="openUploadDrawer">上传新资料</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 瀑布流卡片区 -->
    <div class="media-grid" v-loading="loading">
      <el-empty v-if="mediaList.length === 0" description="暂无符合条件的数字资产" style="grid-column: 1 / -1; background: #fff; border-radius: 12px; padding: 40px" />
      
      <div v-for="item in mediaList" :key="item.id" class="media-card">
        <!-- 封面展示区域 -->
        <div class="media-cover">
          <!-- 图片 -->
          <el-image 
            v-if="item.mediaType === 'IMAGE'" 
            :src="getRealUrl(item.fileUrl)" 
            fit="cover" 
            class="cover-img"
            :preview-src-list="[getRealUrl(item.fileUrl)]"
          />
          <!-- 视频占位 -->
          <div v-else-if="item.mediaType === 'VIDEO'" class="video-placeholder">
            <el-icon :size="40" color="#C83C23"><VideoCamera /></el-icon>
            <div class="play-btn" @click="viewVideo(item.fileUrl)">点击播放</div>
          </div>
          <!-- 文献占位 -->
          <div v-else class="doc-placeholder">
            <el-icon :size="40" color="#3C6370"><Document /></el-icon>
            <div class="play-btn" @click="openLink(item.fileUrl)">预览文档</div>
          </div>
          
          <!-- 悬浮遮罩操作区 -->
          <div class="hover-mask">
             <div class="actions">
               <el-tooltip content="编辑描述" placement="top"><el-button circle :icon="Edit" @click="openEditDialog(item)"/></el-tooltip>
               <el-tooltip content="审核资质" placement="top" v-if="item.auditStatus === 'PENDING'"><el-button circle type="success" :icon="Check" @click="openAudit(item)"/></el-tooltip>
               <el-tooltip content="移除资产" placement="top"><el-button circle type="danger" :icon="Delete" @click="handleDelete(item.id)"/></el-tooltip>
             </div>
          </div>

          <!-- 状态角标 -->
          <div class="status-badge" :class="item.auditStatus.toLowerCase()">
             {{ getStatusText(item.auditStatus) }}
          </div>
        </div>
        
        <!-- 底部信息区 -->
        <div class="media-info">
          <h4 class="title" :title="item.fileName">{{ item.fileName }}</h4>
          <p class="project-tag" v-if="item.projectName">
            <el-icon><CollectionTag /></el-icon> {{ item.projectName }}
          </p>
          <div class="meta">
             <span>上传者: {{ item.uploaderName || '系统' }}</span>
             <span class="time">{{ item.createTime?.split(' ')[0] }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="queryParams.current"
        v-model:page-size="queryParams.size"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="getList"
        @current-change="getList"
      />
    </div>

    <!-- 上传/编辑资料的抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      :title="dialogTitle"
      size="500px"
      :destroy-on-close="true"
    >
      <div class="drawer-content">
        <el-form :model="form" ref="formRef" :rules="rules" label-width="100px" label-position="top">
          
          <el-form-item label="挂载非遗项目" prop="projectId">
            <el-input-number v-model="form.projectId" :min="1" style="width: 100%" placeholder="填写需绑定的非遗项目ID" />
          </el-form-item>

          <el-form-item label="资产类型" prop="mediaType">
             <el-radio-group v-model="form.mediaType">
                <el-radio label="IMAGE">图片展示</el-radio>
                <el-radio label="VIDEO">音视频流</el-radio>
                <el-radio label="DOCUMENT">文献档案</el-radio>
             </el-radio-group>
          </el-form-item>

          <!-- 新增模式下显示实际上传组件 -->
          <template v-if="!form.id">
            <el-form-item label="选择文件" prop="fileUrl">
               <el-upload
                 class="upload-demo"
                 drag
                 :action="uploadUrl"
                 :headers="uploadHeaders"
                 :data="{ type: form.mediaType }"
                 :show-file-list="false"
                 :on-success="handleUploadSuccess"
                 :before-upload="beforeUpload"
               >
                 <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                 <div class="el-upload__text">将文件拖到此处，或 <em>点击上传</em></div>
                 <template #tip>
                   <div class="el-upload__tip">须符合要求，当前已选类型：{{ getMediaText(form.mediaType) }}</div>
                 </template>
               </el-upload>
               <!-- 上传后的预览 -->
               <div v-if="form.fileUrl" class="upload-preview">
                  <el-alert title="文件已成功上传至临时空间" type="success" :closable="false" show-icon />
                  <p class="filename">{{ form.fileName }}</p>
               </div>
            </el-form-item>
          </template>

          <el-form-item label="文件名称" prop="fileName">
            <el-input v-model="form.fileName" placeholder="给该资产起个描述性名字" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div style="flex: auto">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :disabled="!form.fileUrl && !form.id">保 存</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 简易视频弹窗预览 -->
    <el-dialog v-model="videoVisible" title="视频预览" width="800px" destroy-on-close>
      <video v-if="currentVideoUrl" :src="currentVideoUrl" controls autoplay style="width:100%; max-height: 500px; background: #000"></video>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { Search, Refresh, Upload, Edit, Delete, Check, VideoCamera, Document, UploadFilled, CollectionTag } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// ==== 列表数据 ====
const loading = ref(false)
const mediaList = ref<any[]>([])
const total = ref(0)
const queryParams = ref({
  current: 1, size: 12, fileName: '', mediaType: '', auditStatus: ''
})

onMounted(() => { getList() })

const getList = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/admin/media', { params: queryParams.value })
    mediaList.value = res.records || []
    total.value = res.total || 0
  } catch (err) {} finally { loading.value = false }
}

const handleQuery = () => { queryParams.value.current = 1; getList() }
const resetQuery = () => { queryParams.value = { current: 1, size: 12, fileName: '', mediaType: '', auditStatus: '' }; getList() }

// ==== 上传/编辑资料 ====
const drawerVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = ref<any>({
  id: undefined, projectId: undefined, mediaType: 'IMAGE', fileName: '', fileUrl: ''
})
const rules = {
  projectId: [{ required: true, message: '请绑定关联非遗项目 ID', trigger: 'blur' }],
  fileName: [{ required: true, message: '文件名称不能为空', trigger: 'blur' }]
}

// 拼接接口 baseURL 以供 Upload 组件直接用
const BASE_API = import.meta.env.VITE_APP_BASE_API || ''
const uploadUrl = computed(() => `${BASE_API}/api/media/upload`)
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token') || ''
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const openUploadDrawer = () => {
  dialogTitle.value = '上传数字资产'
  form.value = { id: undefined, projectId: undefined, mediaType: 'IMAGE', fileName: '', fileUrl: '' }
  drawerVisible.value = true
}

const openEditDialog = (row: any) => {
  dialogTitle.value = '编辑资产元数据'
  form.value = { id: row.id, projectId: row.projectId, mediaType: row.mediaType, fileName: row.fileName, fileUrl: row.fileUrl }
  drawerVisible.value = true
}

const beforeUpload = (file: any) => {
  // 简易拦截：若类型不对给予提示，后端也会有更严格的校验
  const isImage = file.type.startsWith('image/')
  const isVideo = file.type.startsWith('video/')
  const isPdf = file.type === 'application/pdf'
  
  if (form.value.mediaType === 'IMAGE' && !isImage) { ElMessage.error('请上传图片格式'); return false }
  if (form.value.mediaType === 'VIDEO' && !isVideo) { ElMessage.error('请上传视频格式'); return false }
  if (form.value.mediaType === 'DOCUMENT' && !isPdf) { ElMessage.error('文献目前仅支持 PDF'); return false }
  
  return true
}

const handleUploadSuccess = (res: any, _file: any) => {
  if (res.code === 200) {
    ElMessage.success('文件上传成功')
    form.value.fileUrl = res.data.fileUrl
    // 若表单内没填文件名，则默认用源文件名
    if (!form.value.fileName) {
       form.value.fileName = res.data.fileName.substring(0, 50)
    }
  } else {
    ElMessage.error(res.message || '上传异常')
  }
}

const submitForm = () => {
  formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        // 后端 DTO 字段名为 type，前端表单用 mediaType，需做映射
        const payload = {
          ...form.value,
          type: form.value.mediaType  // 映射 mediaType → type
        }
        if (form.value.id) {
           await request.put(`/api/media/${form.value.id}`, payload)
           ElMessage.success('修改成功')
        } else {
           await request.post('/api/media', payload)
           ElMessage.success('录入成功，已提交至审核')
        }
        drawerVisible.value = false
        getList()
      } catch (err) {}
    }
  })
}

// ==== 操作区 ====
const openAudit = (row: any) => {
  ElMessageBox.confirm(`您正在审核资料【${row.fileName}】，请选择合规判定：`, '资料审核', {
    confirmButtonText: '审核通过',
    cancelButtonText: '涉规驳回',
    type: 'warning',
    distinguishCancelAndClose: true
  }).then(async () => {
    await request.post(`/api/admin/media/${row.id}/audit`, { auditStatus: 'APPROVED' })
    ElMessage.success('已通过')
    getList()
  }).catch(async (action) => {
    if (action === 'cancel') {
        await request.post(`/api/admin/media/${row.id}/audit`, { auditStatus: 'REJECTED', remark: '管理员驳回该内容' })
        ElMessage.warning('已被驳回')
        getList()
    }
  })
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm(`确定废除并删除该数字资产吗？`, '警告', { type: 'error' }).then(async () => {
    await request.delete(`/api/media/${id}`)
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

// ==== 媒体预览辅助 ====
const videoVisible = ref(false)
const currentVideoUrl = ref('')
const viewVideo = (url: string) => { currentVideoUrl.value = getRealUrl(url); videoVisible.value = true }
const openLink = (url: string) => { window.open(getRealUrl(url), '_blank') }

// 辅助方法：拼接图片等静态资源的全局代理前缀
const getRealUrl = (path: string) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return BASE_API + path
}

const getMediaText = (st: string) => ({ IMAGE: '图片', VIDEO: '视频', DOCUMENT: '文献档案' }[st] || '未知')
const getStatusText = (st: string) => ({ PENDING: '审核中', APPROVED: '已通过', REJECTED: '已驳回' }[st] || '未知')
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.media-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card {
  padding: 10px 0 0;
  :deep(.el-form-item) { margin-bottom: 16px; }
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

// ---- 卡片与瀑布流视觉 ----
.media-card {
  background: #fff;
  border-radius: $border-radius-large;
  overflow: hidden;
  box-shadow: $box-shadow-medium;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: $box-shadow-hover;
    
    .hover-mask {
       opacity: 1;
    }
  }
}

.media-cover {
  width: 100%;
  height: 200px;
  position: relative;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .cover-img {
    width: 100%;
    height: 100%;
    display: block;
  }
  
  .video-placeholder, .doc-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    height: 100%;
    width: 100%;
    background: #EAE6D9;
    
    .play-btn {
      font-size: 13px;
      color: #555;
      background: rgba(255,255,255,0.8);
      padding: 4px 12px;
      border-radius: 20px;
      cursor: pointer;
      &:hover { background: #C83C23; color: white;}
    }
  }

  // 遮罩
  .hover-mask {
    position: absolute;
    top: 0; left: 0; width: 100%; height: 100%;
    background: rgba(0, 0, 0, 0.4);
    opacity: 0;
    transition: opacity 0.3s;
    display: flex;
    align-items: center;
    justify-content: center;
    pointer-events: none; // 防止挡住预览
    z-index: 10;
    
    .actions {
      display: flex;
      gap: 12px;
      pointer-events: auto;
    }
  }

  // 状态角标
  .status-badge {
    position: absolute;
    top: 10px; right: 10px;
    padding: 2px 8px;
    font-size: 12px;
    border-radius: 4px;
    color: white;
    font-weight: bold;
    z-index: 5;
    
    &.pending   { background: #e6a23c; }
    &.approved { background: #67c23a; }
    &.rejected  { background: #f56c6c; }
  }
}

.media-info {
  padding: 16px;
  
  .title {
    margin: 0 0 10px 0;
    font-size: 16px;
    color: $text-primary;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .project-tag {
    font-size: 13px;
    color: #3C6370;
    margin: 0 0 10px 0;
    display: flex;
    align-items: center;
    gap: 4px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .meta {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: $text-secondary;
  }
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  background: white;
  padding: 15px 20px;
  border-radius: $border-radius-large;
}

.upload-preview {
  margin-top: 12px;
  .filename { font-size: 13px; color: #666; word-break: break-all; margin-top: 8px;}
}
</style>
