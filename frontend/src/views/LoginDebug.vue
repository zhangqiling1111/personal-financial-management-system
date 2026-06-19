<template>
  <div class="login-debug-container">
    <el-card class="debug-card">
      <template #header>
        <div class="card-header">
          <span>登录调试页面</span>
          <el-button type="primary" @click="goBack">返回登录</el-button>
        </div>
      </template>

      <el-alert
        title="调试说明"
        type="info"
        description="这个页面用于调试登录响应格式。请在下方输入用户名和密码，然后查看响应数据。"
        :closable="false"
        style="margin-bottom: 20px"
      />

      <el-form :model="form" label-width="100px" style="margin-bottom: 20px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="testLogin" :loading="loading">测试登录</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <h4>登录响应数据：</h4>
      <div style="background: #f5f5f5; padding: 15px; border-radius: 4px; margin-bottom: 20px">
        <pre v-if="loginResponse">{{ JSON.stringify(loginResponse, null, 2) }}</pre>
        <p v-else style="color: #999">还未进行登录测试</p>
      </div>

      <h4>localStorage 中的数据：</h4>
      <div style="background: #f5f5f5; padding: 15px; border-radius: 4px">
        <pre>{{ storageInfo }}</pre>
      </div>

      <el-divider />

      <h4>诊断信息：</h4>
      <div style="background: #f5f5f5; padding: 15px; border-radius: 4px">
        <el-alert
          v-if="diagnosis"
          :title="diagnosis.title"
          :type="diagnosis.type"
          :description="diagnosis.description"
          :closable="false"
        />
        <p v-else style="color: #999">还未进行诊断</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/user'

const router = useRouter()
const loading = ref(false)
const loginResponse = ref(null)
const diagnosis = ref(null)

const form = ref({
  username: 'admin1',
  password: '123456'
})

const storageInfo = computed(() => {
  return JSON.stringify({
    token: localStorage.getItem('token'),
    userId: localStorage.getItem('userId'),
    username: localStorage.getItem('username')
  }, null, 2)
})

const testLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.error('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const res = await login(form.value.username, form.value.password)
    loginResponse.value = res
    
    console.log('完整响应对象:', res)
    console.log('响应类型:', typeof res)
    console.log('响应的所有键:', Object.keys(res))
    console.log('res.userId:', res.userId)
    console.log('res.token:', res.token)

    // 诊断
    analyzResponse(res)
    
    // 手动测试保存
    console.log('=== 手动测试保存 ===')
    if (res.userId) {
      console.log('检测到userId:', res.userId)
      localStorage.setItem('userId', res.userId)
      console.log('已保存userId到localStorage')
    } else {
      console.warn('未检测到userId字段')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败，请查看控制台')
    loginResponse.value = {
      error: error.message,
      status: error.response?.status,
      data: error.response?.data
    }
  } finally {
    loading.value = false
  }
}

const analyzResponse = (res) => {
  // 检查是否有userId
  if (res.userId) {
    diagnosis.value = {
      title: '✓ 响应格式正确',
      type: 'success',
      description: `后端返回了userId: ${res.userId}。前端应该能正确保存用户信息。`
    }
  } else if (res.user?.id) {
    diagnosis.value = {
      title: '✓ 响应格式正确（嵌套格式）',
      type: 'success',
      description: `后端返回了嵌套的user.id: ${res.user.id}。前端已支持此格式。`
    }
  } else if (res.data?.userId) {
    diagnosis.value = {
      title: '✓ 响应格式正确（data格式）',
      type: 'success',
      description: `后端返回了data.userId: ${res.data.userId}。前端已支持此格式。`
    }
  } else if (res.data?.user?.id) {
    diagnosis.value = {
      title: '✓ 响应格式正确（嵌套data格式）',
      type: 'success',
      description: `后端返回了data.user.id: ${res.data.user.id}。前端已支持此格式。`
    }
  } else {
    diagnosis.value = {
      title: '✗ 响应格式不正确',
      type: 'error',
      description: `后端没有返回userId或user.id。响应中的字段有: ${Object.keys(res).join(', ')}。需要修改后端代码。`
    }
  }
}

const goBack = () => {
  router.push('/login')
}
</script>

<style scoped>
.login-debug-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20px;
}

.debug-card {
  width: 100%;
  max-width: 800px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

pre {
  background: #fff;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  max-height: 400px;
  font-size: 12px;
  margin: 0;
}

h4 {
  margin: 20px 0 10px 0;
  color: #333;
}
</style>
