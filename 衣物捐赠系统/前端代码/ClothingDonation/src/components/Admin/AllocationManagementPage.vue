<template>
  <div class="allocation-management">
    <!-- 添加按钮和搜索框 -->
    <div class="action-bar">
      <div class="search-box">
        <input
          type="text"
          v-model="searchPartner"
          placeholder="按照合作伙伴搜索..."
          @keyup.enter="fetchAllocations"
        />
        <button @click="fetchAllocations" class="search-button">
          <i class="fa fa-search"></i>
        </button>
      </div>
    </div>

    <!-- 表格容器 -->
    <div class="table-container">
      <div class="table-header">
        <h2>衣物分配记录列表</h2>
        <div class="stats">
          <span>总记录数: {{ totalRecords }}</span>
        </div>
      </div>

      <div class="table-wrapper">
        <table class="allocation-table">
          <thead>
            <tr>
              <th>序号</th>
              <!-- 将“分配ID”改为“序号” -->
              <th>捐赠记录ID</th>
              <th>合作伙伴</th>
              <th>衣物数量</th>
              <th>新旧程度</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <!-- 使用 computed 计算序号，结合当前页和数组索引 -->
            <tr v-for="(record, index) in processedAllocationRecords" :key="record.allocationId">
              <td>{{ getSequenceNumber(index) }}</td>
              <!-- 调用方法生成序号 -->
              <td>{{ record.recordId }}</td>
              <td>{{ record.partnerName }}</td>
              <td>{{ record.quantity }}</td>
              <td>
                <span class="badge" :class="getTypeClass(record.type)">
                  {{ donationTypeMap.get(record.type) || '未知' }}
                </span>
              </td>
              <td class="actions">
                <button @click="viewAllocationDetails(record)" class="view-button">
                  <i class="fa fa-eye"></i> 查看
                </button>
                <button @click="deleteAllocation(record.allocationId)" class="delete-button">
                  <i class="fa fa-trash"></i> 删除
                </button>
              </td>
            </tr>
            <tr v-if="processedAllocationRecords.length === 0">
              <td colspan="6" class="empty-message">暂无分配记录</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页控件 -->
      <div class="pagination">
        <button @click="currentPage = 1" :disabled="currentPage === 1" class="page-button">
          <i class="fa fa-angle-double-left"></i>
        </button>
        <button @click="currentPage--" :disabled="currentPage === 1" class="page-button">
          <i class="fa fa-angle-left"></i>
        </button>
        <span class="page-info"> 第 {{ currentPage }} 页，共 {{ totalPages }} 页 </span>
        <button @click="currentPage++" :disabled="currentPage >= totalPages" class="page-button">
          <i class="fa fa-angle-right"></i>
        </button>
        <button
          @click="currentPage = totalPages"
          :disabled="currentPage >= totalPages"
          class="page-button"
        >
          <i class="fa fa-angle-double-right"></i>
        </button>
      </div>
    </div>

    <!-- 查看详情模态框 -->
    <div v-if="showDetailsModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>分配记录详情</h3>
          <button @click="showDetailsModal = false" class="close-button">
            <i class="fa fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <!-- 移除分配记录ID的详情展示 -->
          <div class="detail-item">
            <span class="item-label">捐赠记录ID:</span>
            <span class="item-value">{{ selectedRecord.recordId }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">合作伙伴ID:</span>
            <span class="item-value">{{ selectedRecord.partnerId }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">合作伙伴名称:</span>
            <span class="item-value">{{ selectedRecord.partnerName }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">衣物数量:</span>
            <span class="item-value">{{ selectedRecord.quantity }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">新旧程度:</span>
            <span class="item-value">{{
              donationTypeMap.get(selectedRecord.type) || selectedRecord.type
            }}</span>
          </div>
          <div class="detail-item">
            <span class="item-label">创建时间:</span>
            <span class="item-value">{{ formatDateTime(selectedRecord.createTime) }}</span>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showDetailsModal = false" class="close-button">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'

// 定义衣物类型映射（英文枚举值 → 中文描述）
const donationTypeMap = new Map([
  ['NEW', '全新'],
  ['ALMOST_NEW', '几乎全新'],
  ['LIGHTLY_USED', '轻微使用'],
  ['NORMALLY_USED', '正常使用'],
  ['NOTICEABLY_WORN', '磨损明显'],
])

// 状态管理
const allocationRecords = ref<AllocationRecord[]>([])
const showDetailsModal = ref(false)
const selectedRecord = ref<AllocationRecord>({} as AllocationRecord)
const currentPage = ref(1)
const pageSize = ref(5) // 修改为每页显示5条记录
const totalRecords = ref(0)
const totalPages = ref(0)
const searchPartner = ref('')

// 计算序号方法
const getSequenceNumber = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// 计算处理后的分配记录，用于分页展示
const processedAllocationRecords = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return allocationRecords.value.slice(startIndex, endIndex)
})

// 生命周期：初始化加载数据
onMounted(() => {
  fetchAllocations()
})

// 获取分配记录列表
const fetchAllocations = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/admin/allocation/list', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        partnerName: searchPartner.value,
      },
    })

    allocationRecords.value = response.data.data.records
    totalRecords.value = response.data.data.total
    totalPages.value = Math.ceil(totalRecords.value / pageSize.value)
  } catch (error) {
    console.error('获取分配记录失败:', error)
    alert('获取分配记录失败，请稍后重试')
  }
}

// 查看分配详情
const viewAllocationDetails = (record: AllocationRecord) => {
  selectedRecord.value = { ...record }
  showDetailsModal.value = true
}

// 删除分配记录
const deleteAllocation = async (id: number) => {
  if (confirm('确认删除此分配记录？')) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/allocation/${id}`)
      alert('删除成功')
      fetchAllocations() // 刷新列表
    } catch (error) {
      console.error('删除失败:', error)
      alert('删除失败，请重试')
    }
  }
}

// 根据衣物类型获取样式类（修正：使用英文枚举值匹配）
const getTypeClass = (type: string) => {
  switch (type) {
    case 'NEW':
      return 'badge-new'
    case 'ALMOST_NEW':
      return 'badge-almost-new'
    case 'LIGHTLY_USED':
      return 'badge-slightly-used'
    case 'NORMALLY_USED':
      return 'badge-normally-used'
    case 'NOTICEABLY_WORN':
      return 'badge-worn'
    default:
      return 'badge-default'
  }
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString()
}

// 接口返回数据类型
interface AllocationRecord {
  allocationId: number
  recordId: number
  partnerId: number
  partnerName: string
  quantity: number
  type: string
  createTime: string
}
</script>

<style scoped>
.allocation-management {
  margin-top: 45px;
  margin-left: 220px; /* 与侧边栏宽度保持一致 */
  padding: 20px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: -40px;
}

.add-button {
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
}

.add-button:hover {
  background-color: #3a80d2;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.3);
}

.search-box {
  margin-top: 2rex;
  margin-left: 15rex;
  display: flex;
  align-items: center;
  background: white;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.search-box input {
  border: none;
  padding: 10px 16px;
  width: 240px;
  outline: none;
}

.search-button {
  background: #f0f0f0;
  color: #666;
  border: none;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.search-button:hover {
  background: #e0e0e0;
}

.table-container {
  margin-left: 15rex;
  margin-top: 10px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  width: 80%;
}

.table-header {
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-header h2 {
  margin: 0;
  color: #333;
}

.stats {
  color: #666;
  font-size: 14px;
}

.table-wrapper {
  overflow-x: auto;
}

.allocation-table {
  width: 100%;
  border-collapse: collapse;
}

.allocation-table th {
  background-color: #f5f7fa;
  color: #333;
  font-weight: 500;
  padding: 14px 16px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;
  white-space: nowrap;
  position: sticky;
  top: 0;
  z-index: 1;
}

.allocation-table td {
  text-align: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.allocation-table tr:hover {
  background-color: #f9fafc;
  transition: background-color 0.2s;
}

.badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  display: inline-block;
  min-width: 60px;
  text-align: center;
}

.badge-new {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.badge-almost-new {
  background-color: #e0f7fa;
  color: #006064;
}

.badge-slightly-used {
  background-color: #e8eaf6;
  color: #3949ab;
}

.badge-normally-used {
  background-color: #fff3e0;
  color: #e65100;
}

.badge-worn {
  background-color: #fbe9e7;
  color: #d84315;
}

.actions {
  display: flex;
  gap: 8px;
}

.view-button {
  
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
}

.view-button:hover {
  background-color: #5a6268;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(108, 117, 125, 0.3);
}

.delete-button {
  background-color: #e53935;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
}

.delete-button:hover {
  background-color: #c62828;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(229, 57, 53, 0.3);
}

.empty-message {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  gap: 10px;
}

.page-button {
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-button:hover:not(:disabled) {
  background: #f0f0f0;
}

.page-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  padding: 0 10px;
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10;
}

.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  width: 600px;
  max-width: 90%;
  max-height: 80vh;
  overflow-y: auto;
  position: relative;
}

.modal-header {
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.close-button {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  color: #666;
  transition: color 0.2s;
}

.close-button:hover {
  color: #333;
}

.modal-body {
  padding: 24px;
}

.detail-item {
  display: flex;
  margin-bottom: 16px;
}

.item-label {
  width: 120px;
  color: #666;
  font-weight: 500;
}

.item-value {
  flex: 1;
  color: #333;
}

/* 表单模态框 */
.form-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10;
}

.form-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  width: 480px;
  max-width: 90%;
  padding: 24px 32px;
  position: relative;
}

.form-container h2 {
  margin-top: 0;
  color: #333;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 16px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #666;
  font-weight: 500;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  outline: none;
  transition: border-color 0.2s;
}

.form-group input:focus,
.form-group select:focus {
  border-color: #4a90e2;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 24px;
}

.submit-button {
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.submit-button:hover {
  background-color: #3a80d2;
}

.cancel-button {
  background-color: #f0f0f0;
  color: #666;
  border: none;
  border-radius: 4px;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-button:hover {
  background-color: #e0e0e0;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .allocation-management {
    margin-left: 0;
  }

  .action-bar {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .search-box {
    width: 100%;
  }

  .search-box input {
    width: 100%;
  }
}
</style>
