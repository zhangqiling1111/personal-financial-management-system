<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">总资产</div>
            <div class="stat-value">¥{{ totalAssets }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">本月收入</div>
            <div class="stat-value income">¥{{ monthlyIncome }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">本月支出</div>
            <div class="stat-value expense">¥{{ monthlyExpense }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-label">账户数量</div>
            <div class="stat-value">{{ accountCount }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近收支</span>
          </template>
          <el-table :data="recentTransactions" style="width: 100%">
            <el-table-column prop="transactionTime" label="时间" width="180" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.type === 'INCOME' ? 'success' : 'danger'">
                  {{ scope.row.type === 'INCOME' ? '收入' : '支出' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" />
            <el-table-column prop="category.name" label="分类" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>账户列表</span>
          </template>
          <el-table :data="accounts" style="width: 100%">
            <el-table-column prop="name" label="账户名称" />
            <el-table-column prop="type" label="类型" />
            <el-table-column prop="balance" label="余额" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAccounts } from '../api/account'
import { getTransactions } from '../api/transaction'

const totalAssets = ref(0)
const monthlyIncome = ref(0)
const monthlyExpense = ref(0)
const accountCount = ref(0)
const accounts = ref([])
const recentTransactions = ref([])

onMounted(async () => {
  // 从localStorage获取当前登录用户的userId
  const userId = localStorage.getItem('userId')
  if (!userId) {
    console.error('未找到userId，请重新登录')
    return
  }
  const accountsData = await getAccounts(userId)
  accounts.value = accountsData
  accountCount.value = accountsData.length
  totalAssets.value = accountsData.reduce((sum, acc) => sum + (parseFloat(acc.balance) || 0), 0)
  
  const transactions = await getTransactions(userId)
  recentTransactions.value = transactions.slice(0, 10)
  
  const now = new Date()
  const monthStart = new Date(now.getFullYear(), now.getMonth(), 1)
  const monthTransactions = transactions.filter(t => {
    const tDate = new Date(t.transactionTime)
    return tDate >= monthStart
  })
  
  monthlyIncome.value = monthTransactions
    .filter(t => t.type === 'INCOME')
    .reduce((sum, t) => sum + (parseFloat(t.amount) || 0), 0)
  
  monthlyExpense.value = monthTransactions
    .filter(t => t.type === 'EXPENSE')
    .reduce((sum, t) => sum + (parseFloat(t.amount) || 0), 0)
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 20px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-value.income {
  color: #67c23a;
}

.stat-value.expense {
  color: #f56c6c;
}
</style>

