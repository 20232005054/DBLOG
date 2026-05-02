<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>

      <div class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <el-avatar :size="100" class="user-avatar">
            {{ userInfo?.nickname?.charAt(0) || 'U' }}
          </el-avatar>
          <div class="user-info">
            <h2 class="username">{{ userInfo?.nickname }}</h2>
            <p class="user-email">{{ userInfo?.email }}</p>
            <el-tag :type="userInfo?.role === 'ADMIN' ? 'danger' : 'primary'">
              {{ userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </div>
        </div>

        <!-- 信息表单 -->
        <el-form
          ref="profileFormRef"
          :model="profileForm"
          :rules="profileRules"
          label-width="100px"
          class="profile-form"
        >
          <el-form-item label="用户名">
            <el-input v-model="userInfo.username" disabled />
          </el-form-item>

          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
          </el-form-item>

          <el-form-item label="个人简介" prop="bio">
            <el-input
              v-model="profileForm.bio"
              type="textarea"
              :rows="4"
              placeholder="介绍一下自己吧"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="updateLoading" @click="handleUpdateProfile">
              保存修改
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 修改密码 -->
        <el-divider />
        <h3 class="section-title">修改密码</h3>
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          label-width="100px"
          class="password-form"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="请输入原密码"
              show-password
            />
          </el-form-item>

          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="请输入新密码（6-20位）"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { updateUserInfo, updatePassword } from '@/api/user'
import { ElMessage } from 'element-plus'
import { validateEmail, validatePassword } from '@/utils/validate'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const updateLoading = ref(false)
const passwordLoading = ref(false)

// 个人信息表单
const profileForm = reactive({
  nickname: '',
  email: '',
  bio: ''
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 确认密码验证
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入新密码'))
  } else if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 个人信息验证规则
const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度为2-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 初始化表单数据
const initFormData = () => {
  if (userInfo.value) {
    profileForm.nickname = userInfo.value.nickname || ''
    profileForm.email = userInfo.value.email || ''
    profileForm.bio = userInfo.value.bio || ''
  }
}

// 更新个人信息
const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return

  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return

    updateLoading.value = true
    try {
      await updateUserInfo(profileForm)
      // 更新本地用户信息
      await userStore.getUserInfo()
      ElMessage.success('个人信息更新成功')
    } catch (error) {
      // 错误已经在 request.js 中处理了
      console.error('更新失败：', error)
    } finally {
      updateLoading.value = false
    }
  })
}

// 修改密码
const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return

    passwordLoading.value = true
    try {
      await updatePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      ElMessage.success('密码修改成功，请重新登录')
      // 清空表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      passwordFormRef.value.resetFields()
      // 退出登录
      setTimeout(() => {
        userStore.logout()
        window.location.href = '/login'
      }, 1500)
    } catch (error) {
      // 错误已经在 request.js 中处理了
      console.error('修改失败：', error)
    } finally {
      passwordLoading.value = false
    }
  })
}

onMounted(() => {
  initFormData()
})
</script>

<style scoped lang="scss">
.profile-page {
  max-width: 800px;
  margin: 0 auto;

  .profile-card {
    .card-header {
      font-size: 18px;
      font-weight: bold;
    }

    .profile-content {
      .avatar-section {
        display: flex;
        align-items: center;
        gap: 30px;
        padding: 20px 0;
        margin-bottom: 30px;
        border-bottom: 1px solid #f0f0f0;

        .user-avatar {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }

        .user-info {
          flex: 1;

          .username {
            font-size: 24px;
            font-weight: bold;
            margin: 0 0 10px;
            color: #303133;
          }

          .user-email {
            font-size: 14px;
            color: #909399;
            margin: 0 0 10px;
          }
        }
      }

      .section-title {
        font-size: 18px;
        font-weight: bold;
        margin: 20px 0;
        color: #303133;
      }

      .profile-form,
      .password-form {
        max-width: 600px;
      }
    }
  }
}

// 暗黑模式
:global(.dark) .profile-page {
  .profile-card {
    .profile-content {
      .avatar-section {
        border-bottom-color: #3a3a3a;

        .user-info {
          .username {
            color: #e0e0e0;
          }
        }
      }

      .section-title {
        color: #e0e0e0;
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .profile-page {
    .profile-card {
      .profile-content {
        .avatar-section {
          flex-direction: column;
          text-align: center;
        }

        .profile-form,
        .password-form {
          :deep(.el-form-item__label) {
            width: 80px !important;
          }
        }
      }
    }
  }
}
</style>
