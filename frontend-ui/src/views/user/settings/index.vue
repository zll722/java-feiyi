<template>
  <div class="user-settings">
    <el-card shadow="never">
      <template #header>
        <div class="header">账号设置</div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <div class="setting-section">
            <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="100px" class="setting-form">
              <el-form-item label="头像上传" prop="avatar">
                 <el-upload
                  class="avatar-uploader"
                  action="/api/media/upload?type=IMAGE"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                  accept="image/jpeg,image/png"
                >
                  <img v-if="profileForm.avatar" :src="profileForm.avatar" class="avatar" />
                  <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                </el-upload>
                <div class="upload-tip">支持 jpg、png 格式，大小不超过 5MB</div>
              </el-form-item>
              
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" maxlength="20" show-word-limit />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="11" />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="profileForm.email" placeholder="请输入邮箱地址" />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="savingProfile" @click="submitProfile">保存信息</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <div class="setting-section">
            <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px" class="setting-form">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
              </el-form-item>
              
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" :loading="savingPwd" @click="submitPassword">确认修改</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { updateProfileInfo, updatePassword } from '@/api/user/profile'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeTab = ref('basic')

// =======================
// 基本信息修改
// =======================
const profileFormRef = ref()
const savingProfile = ref(false)
const profileForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})

const profileRules = {
  nickname: [{ required: true, message: '请填写昵称', trigger: 'blur' }],
  phone: [
    { required: false, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: false, message: '请填写邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] }
  ]
}

const loadUserInfo = () => {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const userInfo = JSON.parse(userStr)
        profileForm.nickname = userInfo.nickname || ''
        profileForm.phone = userInfo.phone || ''
        profileForm.email = userInfo.email || ''
        profileForm.avatar = userInfo.avatar || ''
      } catch (e) {}
    }
}

const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

const beforeAvatarUpload = (file: any) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('只能上传 JPG/PNG 格式图片!')
  if (!isLt5M) ElMessage.error('图片大小不能超过 5MB!')
  return isImage && isLt5M
}

const handleAvatarSuccess = (res: any) => {
  if (res.code === 200) {
    profileForm.avatar = res.data.fileUrl || res.data
    ElMessage.success('头像上传成功，记得保存！')
  } else {
    ElMessage.error(res.message || res.msg || '上传失败')
  }
}

const submitProfile = () => {
  profileFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      savingProfile.value = true
      try {
        await updateProfileInfo(profileForm)
        ElMessage.success('信息保存成功')
        const userStr = localStorage.getItem('user')
        if (userStr) {
          try {
            const userInfo = JSON.parse(userStr)
            userInfo.nickname = profileForm.nickname
            userInfo.avatar = profileForm.avatar
            localStorage.setItem('user', JSON.stringify(userInfo))
          } catch(e) {}
        }
      } catch (e) {
      } finally {
        savingProfile.value = false
      }
    }
  })
}

// =======================
// 修改密码
// =======================
const pwdFormRef = ref()
const savingPwd = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPwd = (_rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== pwdForm.newPassword) {
    callback(new Error('两次密码不一致!'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirmPwd, trigger: 'blur' }]
}

const submitPassword = () => {
  pwdFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      savingPwd.value = true
      try {
        await updatePassword({
          oldPassword: pwdForm.oldPassword,
          newPassword: pwdForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        pwdFormRef.value.resetFields()
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
      } catch (e) {
      } finally {
        savingPwd.value = false
      }
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.user-settings {
  .header { font-size: 16px; font-weight: bold; }
  .setting-section {
    padding: 20px 40px;
    .setting-form {
      max-width: 500px;
    }
  }
  
  .avatar-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 50%;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: var(--el-transition-duration-fast);
      &:hover { border-color: var(--el-color-primary); }
    }
    .avatar-uploader-icon {
      font-size: 28px; color: #8c939d; width: 100px; height: 100px; text-align: center; line-height: 100px;
    }
    .avatar {
      width: 100px; height: 100px; display: block; object-fit: cover;
    }
  }
  .upload-tip { font-size: 12px; color: #999; margin-top: 5px; line-height: 1.5; }
}
</style>
