<template>
  <div class="debug-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>借贷管理 - 调试页面</span>
        </div>
      </template>

      <el-alert
        title="调试信息"
        type="info"
        description="打开浏览器控制台（F12）查看详细日志"
        :closable="false"
        style="margin-bottom: 20px"
      />

      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="testConnection">测试后端连接</el-button>
        <el-button @click="loadLoansDebug">加载借贷记录</el-button>
        <el-button @click="clearLogs">清空日志</el-button>
      </div>

      <div style="background: #f5f5f5; padding: 15px; border-radius: 4px; margin-bottom: 20px">
        <h4>响应数据结构：</h4>
        <pre>{{ JSON.stringify(debugData, null, 2) }}</pre>
      </div>

      <div style="background: #f5f5f5; padding: 15px; border-radius: 4px">
        <h4>借贷记录列表：</h4>
        <el-table :data="loans" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="counterparty" label="对方" />
          <el-table-column prop="amount" label="金额" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getLoans } from '../api/loan'

const loans = ref([])
const debugData = ref({})

const testConnection = async () => {
  try {
    ElMessage.loading('测试连接中...')
    const response = await getLoans(1)
    console.log('完整响应对象:', response)
    console.log('响应类型:', typeof response)
    console.log('是否为数组:', Array.isArray(response))
    debugData.value = {
      isArray: Array.isArray(response),
      type: typeof response,
      keys: Object.keys(response || {}),
      data: response
    }
    ElMessage.success('连接成功！查看控制台了解详细信息')
  } catch (error) {
    console.error('连接失败:', error)
    debugData.value = {
      error: error.message,
      status: error.response?.status,
      statusText: error.response?.statusText
    }
    ElMessage.error('连接失败，查看控制台了解详细信息')
  }
}

const loadLoansDebug = async () => {
  try {
    const response = await getLoans(1)
    console.log('原始响应:', response)
    
    // 尝试多种方式解析数据
    let data = []
    if (Array.isArray(response)) {
      data = response
    } else if (response?.data && Array.isArray(response.data)) {
      data = response.data
    } else if (response?.list && Array.isArray(response.list)) {
      data = response.list
    }
    
    loans.value = data
    console.log('最终数据:', data)
    ElMessage.success(`加载成功，共 ${data.length} 条记录`)
  } catch (error) {
    console.error('加载失败:', error)
    ElMessage.error('加载失败')
  }
}

const clearLogs = () => {
  debugData.value = {}
  loans.value = []
  ElMessage.success('已清空')
}
</script>

<style scoped>
.debug-page {
  padding: 20px;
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
  max-height: 300px;
  font-size: 12px;
}
</style>
