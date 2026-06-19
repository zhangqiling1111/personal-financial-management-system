<template>
  <div class="statistics">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>统计分析</span>
          <div>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="loadStatistics"
            />
            <el-select v-model="statType" @change="loadStatistics" style="width: 150px; margin-left: 10px">
              <el-option label="按分类" value="category" />
              <el-option label="按账户" value="account" />
              <el-option label="按时间" value="time" />
            </el-select>
          </div>
        </div>
      </template>
      <div v-if="statisticsResult" class="stat-content">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-statistic title="总收入" :value="statisticsResult.totalIncome" prefix="¥" />
          </el-col>
          <el-col :span="8">
            <el-statistic title="总支出" :value="statisticsResult.totalExpense" prefix="¥" />
          </el-col>
          <el-col :span="8">
            <el-statistic title="结余" :value="statisticsResult.balance" prefix="¥" />
          </el-col>
        </el-row>
        <div class="chart-container" style="margin-top: 30px">
          <div id="chart" style="width: 100%; height: 400px"></div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getStatistics } from '../api/statistics'
import * as echarts from 'echarts'

const dateRange = ref([new Date(new Date().getFullYear(), new Date().getMonth(), 1), new Date()])
const statType = ref('category')
const statisticsResult = ref(null)
let chartInstance = null

const loadStatistics = async () => {
  if (!dateRange.value || dateRange.value.length !== 2) return
  
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('未找到用户信息，请重新登录')
      return
    }
    const [startDate, endDate] = dateRange.value
    // 转换为日期字符串（只取日期部分，格式：YYYY-MM-DD）
    const startDateStr = startDate.toISOString().split('T')[0]
    const endDateStr = endDate.toISOString().split('T')[0]
    const result = await getStatistics(userId, statType.value, startDateStr, endDateStr)
    statisticsResult.value = result
    renderChart()
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}

const renderChart = () => {
  if (!statisticsResult.value || !statisticsResult.value.data) return
  
  const chartDom = document.getElementById('chart')
  if (!chartDom) return
  
  if (!chartInstance) {
    chartInstance = echarts.init(chartDom)
  }
  
  const data = statisticsResult.value.data
  const option = {
    tooltip: {
      trigger: 'item'
    },
    series: [{
      type: 'pie',
      data: Object.entries(data).map(([name, value]) => ({
        name,
        value: parseFloat(value)
      }))
    }]
  }
  
  chartInstance.setOption(option)
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.statistics {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-content {
  padding: 20px;
}
</style>

