<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <div class="search-bar card-shadow">
      <div class="filter-group">
        <label class="filter-label">状态筛选：</label>
        <el-select
          v-model="selectedStatus"
          placeholder="请选择状态"
          clearable
          class="status-select"
          style="width: 200px"
        >
          <el-option
            v-for="(status, index) in statusOptions"
            :key="index"
            :label="status.label"
            :value="status.value"
          />
        </el-select>
        <el-button type="primary" @click="searchRecords" icon="Search">搜索</el-button>
      </div>
      <div class="action-buttons">
        
        <el-button @click="resetSearch" icon="Refresh">重置</el-button>
      </div>
    </div>

    <!-- 捐赠记录卡片 -->
    <div class="donation-card card-shadow">
      <div class="card-header">
        <h3 class="card-title">
          <el-icon class="icon-donate"><Opportunity /></el-icon>
          我的捐赠记录
        </h3>
        <div class="total-count">共 {{ totalRecords }} 条记录</div>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="filteredRecords"
        class="custom-table"
        stripe
        @row-click="viewDetails"
      >
        <!-- 序号列 -->
        <el-table-column label="序号" width="150" align="center">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <!-- 新旧程度 -->
        <el-table-column prop="condition" label="新旧程度" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="getConditionTagType(row.type)" effect="light" round>
              {{ mapConditionToLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 衣物数量 -->
        <el-table-column prop="quantity" label="数量" width="150" align="center" />

        <!-- 取件地址 -->
        <el-table-column label="取件地址" width="300" align="center" class-name="hidden-mobile">
          <template #default="{ row }">
            {{ row.pickupAddress || '-' }}
          </template>
        </el-table-column>

        <!-- 预约时间 -->
        <el-table-column prop="pickupTime" label="预约时间" width="300" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.pickupTime) || '-' }}
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column prop="status" label="状态" width="150" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getStatusTagType(row.status)"
              effect="light"
              class="status-tag"
              round
            >
              {{ mapStatusToLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 预约时间 -->
        <el-table-column prop="notes" label="备注" width="370" align="center">
          <template #default="{ row }">
            {{ (row.notes) || '-' }}
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalRecords"
          background
        />
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && filteredRecords.length === 0" class="status-container">
        <el-empty description="暂无捐赠记录" :image-size="160">
          <template #image>
            <el-icon class="empty-icon"><Box /></el-icon>
          </template>
        </el-empty>
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog v-model="dialogVisible" title="捐赠详情" class="detail-dialog" width="600px">
      <div class="dialog-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="新旧程度">
            <el-tag :type="getConditionTagType(selectedRecord.type)" round>
              {{ mapConditionToLabel(selectedRecord.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="衣物数量">
            {{ selectedRecord.quantity }}
          </el-descriptions-item>
          <el-descriptions-item label="预约时间">
            {{ formatDateTime(selectedRecord.pickupTime) || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusTagType(selectedRecord.status)" round>
              {{ mapStatusToLabel(selectedRecord.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="取件地址" :span="2">
            {{ selectedRecord.pickupAddress || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            <div class="remark-content">
              {{ selectedRecord.notes || '暂无备注信息' }}
            </div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import {
  Opportunity,
  Box,
  Search,
  Refresh
} from '@element-plus/icons-vue'

// 状态映射配置
const STATUS_MAP = {
  PENDING: { label: '待处理', type: 'warning' },
  RECEIVED: { label: '已接收', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  ASSIGNED: { label: '已分配', type: 'primary' }
}

// 新旧程度映射
const CONDITION_MAP = {
  NEW: { label: '全新', type: '' },
  ALMOST_NEW: { label: '几乎全新', type: 'success' },
  LIGHTLY_USED: { label: '轻微使用', type: 'info' },
  NORMALLY_USED: { label: '正常使用', type: 'warning' },
  NOTICEABLY_WORN: { label: '磨损明显', type: 'danger' }
}

// 响应式数据
const loading = ref(false)
const records = ref([])
const selectedStatus = ref('')
const dialogVisible = ref(false)
const selectedRecord = ref({})
const currentPage = ref(1)
const pageSize = ref(10)

// 计算属性
const statusOptions = computed(() => [
  { label: '全部状态', value: '' },
  ...Object.entries(STATUS_MAP).map(([value, item]) => ({
    label: item.label,
    value
  }))
])

const totalRecords = computed(() => records.value.length)

const filteredRecords = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = currentPage.value * pageSize.value
  return records.value
    .filter(record => !selectedStatus.value || record.status === selectedStatus.value)
    .slice(start, end)
})

// 方法定义
const mapConditionToLabel = (condition) => 
  CONDITION_MAP[condition]?.label || condition

const mapStatusToLabel = (status) => 
  STATUS_MAP[status]?.label || status

const getStatusTagType = (status) => 
  STATUS_MAP[status]?.type || 'info'

const getConditionTagType = (condition) =>
  CONDITION_MAP[condition]?.type || ''

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).replace(/\//g, '-')
}

const fetchDonationRecords = async () => {
  try {
    loading.value = true
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const { data } = await axios.get(`http://localhost:8080/api/donation/records/${userId}`)
    if (data.code === 200) {
      records.value = data.data
    }
  } catch (error) {
    ElMessage.error('数据加载失败')
  } finally {
    loading.value = false
  }
}

const searchRecords = () => {
  currentPage.value = 1
}

const resetSearch = () => {
  selectedStatus.value = ''
  currentPage.value = 1
}

const viewDetails = (row) => {
  selectedRecord.value = row
  dialogVisible.value = true
}

// 初始化
onMounted(() => {
  fetchDonationRecords()
})
</script>

<style scoped>
.app-container {
  position: fixed;
  margin-left: -33px;
  margin-top: 0px;
  top: 0vh;
  left: 0;
  width: 95%;
  height: 90vh;
  background: #f5f7fa;
  overflow-y: auto;
  padding: 4rem;
}

.search-bar {
  background: #fff;
  padding: 18px 24px;
  border-radius: 12px;
  margin-bottom: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: all 0.3s;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-label {
  color: #606266;
  font-size: 14px;
  white-space: nowrap;
}

.donation-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  position: relative;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.card-title {
  color: #303133;
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
}

.icon-donate {
  color: #409EFF;
  font-size: 24px;
}

.total-count {
  color: #909399;
  font-size: 14px;
}

.custom-table {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}

:deep(.custom-table) .el-table__row {
  cursor: pointer;
  transition: background-color 0.3s;
}

:deep(.custom-table) .el-table__row:hover {
  background-color: #f5f7fa;
}

:deep(.custom-table) th {
  text-align: center;
  background-color: #f8fafd !important;
  color: #606266;
  font-weight: 600;
}

.status-tag {
  font-weight: 500;
  letter-spacing: 0.5px;
}

.pagination-wrapper {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.status-container {
  padding: 40px 0;
}

.empty-icon {
  font-size: 64px;
  color: #c0c4cc;
}

.card-shadow {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.3s;
}

.card-shadow:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.remark-content {
  padding: 8px;
  line-height: 1.6;
  color: #606266;
}

@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  :deep(.hidden-mobile) {
    display: none;
  }

  .detail-dialog {
    width: 90% !important;
  }

  :deep(.el-descriptions-item__label) {
    width: 90px;
  }
}
</style>