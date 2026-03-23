<template>
  <div class="profile-container">
    <el-row :gutter="24">
      <!-- 左侧：用户信息卡片 -->
      <el-col :xs="24" :sm="8" :md="7">
        <el-card class="info-card">
          <div class="avatar-wrap">
            <el-avatar :size="88" :src="userInfo.avatar || defaultAvatar" class="avatar" />
            <el-upload
              action="/api/media/upload?type=IMAGE"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="onAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              class="avatar-upload-btn"
            >
              <el-button size="small" :icon="Camera">更换头像</el-button>
            </el-upload>
          </div>
          <div class="user-meta">
            <p class="nickname">{{ userInfo.nickname || userInfo.username }}</p>
            <el-tag type="danger" size="small" round>超级管理员</el-tag>
          </div>
          <el-divider />
          <ul class="stat-list">
            <li>
              <span class="label">用户名</span>
              <span class="value">{{ userInfo.username }}</span>
            </li>
            <li>
              <span class="label">邮&nbsp;&nbsp;&nbsp;箱</span>
              <span class="value">{{ userInfo.email || '未填写' }}</span>
            </li>
            <li>
              <span class="label">手机号</span>
              <span class="value">{{ userInfo.phone || '未填写' }}</span>
            </li>
            <li>
              <span class="label">注册时间</span>
              <span class="value">{{ formatDate(userInfo.createTime) }}</span>
            </li>
          </ul>
        </el-card>
      </el-col>

      <!-- 右侧：编辑表单 -->
      <el-col :xs="24" :sm="16" :md="17">
        <!-- 基本信息 -->
        <el-card class="form-card">
          <template #header>
            <span class="card-title"><el-icon><UserFilled /></el-icon> 基本信息</span>
          </template>
          <el-form :model="profileForm" ref="profileRef" label-width="90px" :rules="profileRules">
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card class="form-card" style="margin-top: 20px">
          <template #header>
            <span class="card-title"><el-icon><Lock /></el-icon> 修改密码</span>
          </template>
          <el-form :model="pwdForm" ref="pwdRef" label-width="90px" :rules="pwdRules">
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少 6 位" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="warning" :loading="savingPwd" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { UserFilled, Lock, Camera } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const userInfo = ref<any>({})
const savingProfile = ref(false)
const savingPwd = ref(false)
const profileRef = ref()
const pwdRef = ref()

const profileForm = ref({ nickname: '', email: '', phone: '' })
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

const profileRules = {
  nickname: [{ max: 30, message: '昵称不超过30个字符', trigger: 'blur' }],
  email:    [{ type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }],
  phone:    [{ pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }]
}

const validateConfirm = (_: any, value: string, callback: Function) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword:     [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword:     [{ required: true, message: '请输入新密码', trigger: 'blur' },
                    { min: 6, message: '密码至少 6 位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请再次输入新密码', trigger: 'blur' },
                    { validator: validateConfirm, trigger: 'blur' }]
}

const loadUserInfo = async () => {
  try {
    const res: any = await request.get('/api/auth/me')
    const user = res || {}
    userInfo.value = user
    profileForm.value = {
      nickname: user.nickname || '',
      email:    user.email    || '',
      phone:    user.phone    || ''
    }
  } catch {
    ElMessage.error('获取用户信息失败')
  }
}

const saveProfile = () => {
  profileRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    savingProfile.value = true
    try {
      await request.put('/api/auth/profile', profileForm.value)
      ElMessage.success('个人信息已更新')
      // 同步更新 localStorage 里的昵称
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const u = JSON.parse(userStr)
        u.nickname = profileForm.value.nickname
        localStorage.setItem('user', JSON.stringify(u))
      }
      loadUserInfo()
    } finally {
      savingProfile.value = false
    }
  })
}

const changePassword = () => {
  pwdRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    savingPwd.value = true
    try {
      await request.put('/api/auth/password', {
        oldPassword: pwdForm.value.oldPassword,
        newPassword: pwdForm.value.newPassword
      })
      ElMessage.success('密码修改成功，下次登录请使用新密码')
      pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    } finally {
      savingPwd.value = false
    }
  })
}

const beforeAvatarUpload = (file: any) => {
  const ok = ['image/jpeg', 'image/png', 'image/webp'].includes(file.type) && file.size / 1024 / 1024 < 5
  if (!ok) ElMessage.error('请上传 5MB 以内的 JPG/PNG/WebP 图片')
  return ok
}

const onAvatarSuccess = async (res: any) => {
  const url = res?.data?.fileUrl || res?.data
  if (!url) return ElMessage.error('头像上传失败')
  await request.put('/api/auth/profile', { avatar: url })
  userInfo.value.avatar = url
  ElMessage.success('头像已更新')
}

const formatDate = (dt: string) => {
  if (!dt) return '未知'
  return dt.substring(0, 10)
}

onMounted(loadUserInfo)
</script>

<style lang="scss" scoped>
@import "@/assets/styles/variables.scss";

.profile-container {
  padding: 4px 0;
}

.info-card {
  .avatar-wrap {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 16px 0 8px;
  }

  .avatar {
    border: 3px solid $border-color-light;
    box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  }

  .user-meta {
    text-align: center;
    margin-bottom: 4px;

    .nickname {
      font-size: 18px;
      font-weight: 600;
      color: $text-primary;
      margin: 0 0 8px;
      font-family: "Noto Serif SC", serif;
    }
  }

  .stat-list {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 9px 0;
      border-bottom: 1px dashed $border-color-light;
      font-size: 13px;

      &:last-child { border-bottom: none; }

      .label { color: $text-secondary; }
      .value  { color: $text-primary; font-weight: 500; }
    }
  }
}

.form-card {
  .card-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-weight: 600;
    font-family: "Noto Serif SC", serif;
    color: $primary-color;
  }
}
</style>
