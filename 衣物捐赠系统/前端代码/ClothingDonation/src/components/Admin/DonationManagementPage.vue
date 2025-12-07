<template>
  <div class="donation-record-management">
    <!-- 搜索和筛选栏 -->
    <div class="action-bar">
      <div class="search-and-filter">
        <!-- 新增包裹容器 -->
        <div class="search-box">
          <input
            type="text"
            v-model="searchKeyword"
            placeholder="搜索联系人/电话/地址..."
            @keyup.enter="fetchDonationRecords"
          />
          <button @click="fetchDonationRecords" class="search-button">
            <i class="fa fa-search"></i>
          </button>
        </div>
        <div class="status-filter">
          <label>状态筛选:</label>
          <select v-model="statusFilter" @change="fetchDonationRecords">
            <option value="">全部</option>
            <option v-for="(status, key) in statusOptions" :key="key" :value="key">
              {{ status }}
            </option>
          </select>
        </div>
      </div>
    </div>
    <!-- 表格容器 -->
    <div class="table-container">
      <!-- 使用flex布局实现标题和统计信息左右对齐 -->
      <div style="display: flex; justify-content: space-between; align-items: center; width: 100%">
        <h2>捐赠记录列表</h2>
        <div class="stats">
          <span>总记录数: {{ totalRecords }}</span>
        </div>
      </div>
      <div class="table-wrapper">
        <table class="donation-table">
          <thead>
            <tr>
              <th>序号</th>
              <th>衣物类型</th>
              <th>数量</th>
              <th>取件地址</th>
              <th>联系人</th>
              <th>状态</th>
              <th>取件时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(record, index) in processedDonationRecords" :key="record.recordId">
              <td>{{ getSequenceNumber(index) }}</td>
              <td>
                <span class="badge" :class="getTypeClass(record.type)">
                  {{ donationTypeMap.get(record.type) || '未知' }}
                </span>
              </td>
              <td>{{ record.quantity }}</td>
              <td>{{ record.pickupAddress || '未填写' }}</td>
              <td>{{ record.contactName || '未填写' }}</td>
              <td>
                <span
                  v-if="record.status === DonationStatus.PENDING"
                  class="status-badge status-pending"
                  @click="showStatusOptions(record)"
                >
                  {{ statusOptions[record.status as DonationStatus] || '未知' }}
                </span>
                <span v-else class="status-badge" :class="getStatusClass(record.status)">
                  {{ statusOptions[record.status as DonationStatus] || '未知' }}
                </span>
              </td>
              <td>{{ formatDateTime(record.pickupTime) }}</td>
              <td class="actions">
                <button @click="viewRecordDetails(record)" class="view-button">
                  <i class="fa fa-eye"></i> 查看详情
                </button>
                <!-- 新增：状态为已接收时显示分配按钮 -->
                <button
                  v-if="record.status === DonationStatus.RECEIVED"
                  @click="openAllocateModal(record)"
                  class="allocate-button"
                >
                  <i class="fa fa-share"></i> 分配
                </button>
              </td>
            </tr>
            <tr v-if="donationRecords.length === 0">
              <td colspan="9" class="empty-message">暂无捐赠记录</td>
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

    <!-- 详情模态框 -->
<div v-if="showDetailsModal" class="modal">
  <div class="modal-content">
    <div class="modal-header">
      <h3 class="detail-title">捐赠记录详情</h3>
      <button @click="showDetailsModal = false" class="close-button">
        <i class="fa fa-times"></i>
      </button>
    </div>

    <div class="modal-body">
      <div class="detail-card">
        <!-- 状态标签 -->
        <div class="status-tag-container">
          <span 
            class="status-badge" 
            :class="getStatusClass(selectedRecord.status)"
          >
            {{ statusOptions[selectedRecord.status as DonationStatus] }}
          </span>
        </div>

        <!-- 信息分组 -->
        <div class="detail-group">
          <h4 class="group-title">基本信息</h4>
          <div class="info-item">
            <span class="item-label">用户ID：</span>
            <span class="item-value">{{ selectedRecord.userId }}</span>
          </div>
          <div class="info-item">
            <span class="item-label">衣物类型：</span>
            <span class="item-value">
              <span class="badge" :class="getTypeClass(selectedRecord.type)">
                {{ donationTypeMap.get(selectedRecord.type) || '未知' }}
              </span>
            </span>
          </div>
          <div class="info-item">
            <span class="item-label">数量：</span>
            <span class="item-value">{{ selectedRecord.quantity }} 件</span>
          </div>
        </div>

        <div class="detail-group">
          <h4 class="group-title">取件信息</h4>
          <div class="info-item">
            <span class="item-label">取件时间：</span>
            <span class="item-value">{{ formatDateTime(selectedRecord.pickupTime) }}</span>
          </div>
          <div class="info-item">
            <span class="item-label">联系人：</span>
            <span class="item-value">{{ selectedRecord.contactName || '未填写' }}</span>
          </div>
          <div class="info-item">
            <span class="item-label">取件地址：</span>
            <span class="item-value">{{ selectedRecord.pickupAddress || '未填写' }}</span>
          </div>
        </div>

        <div class="detail-group">
          <h4 class="group-title">其他信息</h4>
          <div class="info-item">
            <span class="item-label">备注：</span>
            <span class="item-value">{{ selectedRecord.notes || '无备注' }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="modal-footer">
      <button @click="showDetailsModal = false" class="close-button">关闭</button>
    </div>
  </div>
</div>

    <!-- 状态操作弹窗 -->
    <!-- 状态操作弹窗 -->
<div v-if="showStatusActionModal" class="modal">
  <div class="modal-content">
    <div class="modal-header">
      <h3>操作确认</h3>
      <button @click="showStatusActionModal = false" class="close-button">
        <i class="fa fa-times"></i>
      </button>
    </div>
    <div class="modal-body">
  <p>请选择操作：</p>
  <!-- 包裹按钮的容器，用于居中布局 -->
  <div class="button-group">
    <button @click="acceptDonation(selectedRecordForStatus)" class="action-button accept-button">
      <i class="fa fa-check"></i> 接收
    </button>
    <button @click="rejectDonation(selectedRecordForStatus)" class="action-button reject-button">
      <i class="fa fa-times"></i> 拒绝
    </button>
    <button @click="showStatusActionModal = false" class="action-button cancel-button">
      <i class="fa fa-ban"></i> 取消
    </button>
  </div>
</div>
  </div>
</div>

    <!-- 分配衣物模态框 -->
    <div v-if="showAllocateModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>分配衣物给合作伙伴</h3>
          <button @click="showAllocateModal = false" class="close-button">
            <i class="fa fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div v-if="partners.length > 0">
            <select v-model="selectedPartnerId" required>
              <option value="">请选择合作伙伴</option>
              <option
                v-for="partner in partners"
                :key="partner.partnerId"
                :value="partner.partnerId"
              >
                {{ partner.partnerName }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showAllocateModal = false" class="cancel-button">取消</button>
          <button @click="handleAllocate" class="submit-button">确认分配</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'

const getSequenceNumber = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}


// 衣物类型枚举
enum ClothingType {
  NEW = 'NEW',
  ALMOST_NEW = 'ALMOST_NEW',
  LIGHTLY_USED = 'LIGHTLY_USED',
  NORMALLY_USED = 'NORMALLY_USED',
  NOTICEABLY_WORN = 'NOTICEABLY_WORN',
}

// 衣物类型映射（英文枚举值 → 中文描述）
const donationTypeMap = new Map([
  [ClothingType.NEW, '全新'],
  [ClothingType.ALMOST_NEW, '几乎全新'],
  [ClothingType.LIGHTLY_USED, '轻微使用'],
  [ClothingType.NORMALLY_USED, '正常使用'],
  [ClothingType.NOTICEABLY_WORN, '磨损明显'],
])

// 捐赠状态枚举
enum DonationStatus {
  PENDING = 'PENDING',
  RECEIVED = 'RECEIVED',
  REJECTED = 'REJECTED',
  ASSIGNED = 'ASSIGNED',
}

// 状态映射（英文枚举值 → 中文描述）
const statusOptions: Record<DonationStatus, string> = {
  [DonationStatus.PENDING]: '待处理',
  [DonationStatus.RECEIVED]: '已接收',
  [DonationStatus.REJECTED]: '已拒绝',
  [DonationStatus.ASSIGNED]: '已分配',
}

// 捐赠记录接口
interface DonationRecord {
  recordId: number
  userId: number
  type: ClothingType
  quantity: number
  status: DonationStatus
  pickupTime: string
  pickupAddress?: string
  contactName?: string
  contactPhone?: string
  notes?: string
}

// 接口响应类型
interface DonationListResponse {
  code: number
  message: string
  data: {
    records: DonationRecord[]
    total: number
  }
}

// 合作伙伴接口类型
interface Partner {
  partnerId: number
  partnerName: string
}

// 状态管理
const showDetailsModal = ref(false)
const selectedRecord = ref<DonationRecord>({} as DonationRecord)

const currentPage = ref(1)         // 当前页码，初始为1
const pageSize = ref(5)            // 每页显示的记录数
const totalRecords = ref(0)        // 总记录数
const totalPages = ref(0)          // 总页数 = Math.ceil(总记录数 / 每页大小)
const donationRecords = ref<DonationRecord[]>([])  // 所有捐赠记录

const searchKeyword = ref('')
const statusFilter = ref<DonationStatus | ''>('')

// 状态操作弹窗相关状态
const showStatusActionModal = ref(false)
const selectedRecordForStatus = ref<DonationRecord>({} as DonationRecord)

// 分配衣物相关状态
const partners = ref<Partner[]>([])
const showAllocateModal = ref(false)
const selectedPartnerId = ref<number>()
const currentRecord = ref<DonationRecord>({} as DonationRecord)

// 生命周期：初始化加载数据
onMounted(() => {
  fetchDonationRecords()
  fetchPartners()
})

const processedDonationRecords = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return donationRecords.value.slice(startIndex, endIndex)
})

// 监听 currentPage 变化
watch(currentPage, () => {
  fetchDonationRecords()  // 页码变化时重新加载数据
})

// 获取捐赠记录列表
const fetchDonationRecords = async () => {
  try {
    const response = await axios.get<DonationListResponse>(
      'http://localhost:8080/api/donation/list',
      {
        params: {
          sort: 'recordId,asc',
          //实现模糊查询
          keyword: searchKeyword.value,
          status: statusFilter.value,
        },
      },
    )
    const allRecords = response.data.data.records
    totalRecords.value = allRecords.length
    totalPages.value = Math.ceil(totalRecords.value / pageSize.value)
    donationRecords.value = allRecords
  } catch (error) {
    console.error('获取捐赠记录失败:', error)
    alert('获取捐赠记录失败，请稍后重试')
  }
}

// 查看详情
const viewRecordDetails = (record: DonationRecord) => {
  selectedRecord.value = { ...record }
  showDetailsModal.value = true
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  if (!dateTime) return '未填写'
  return new Date(dateTime).toLocaleString()
}

// 获取类型对应的样式类
const getTypeClass = (type: ClothingType) => {
  switch (type) {
    case ClothingType.NEW:
      return 'badge-new'
    case ClothingType.ALMOST_NEW:
      return 'badge-almost-new'
    case ClothingType.LIGHTLY_USED:
      return 'badge-slightly-used'
    case ClothingType.NORMALLY_USED:
      return 'badge-normally-used'
    case ClothingType.NOTICEABLY_WORN:
      return 'badge-worn'
    default:
      return 'badge-default'
  }
}

// 获取状态对应的样式类
const getStatusClass = (status: DonationStatus) => {
  switch (status) {
    case DonationStatus.PENDING:
      return 'status-pending'
    case DonationStatus.RECEIVED:
      return 'status-received'
    case DonationStatus.REJECTED:
      return 'status-rejected'
    case DonationStatus.ASSIGNED:
      return 'status-assigned'
    default:
      return 'status-default'
  }
}

// 显示状态操作弹窗
const showStatusOptions = (record: DonationRecord) => {
  selectedRecordForStatus.value = record
  showStatusActionModal.value = true
}

// 接收捐赠
const acceptDonation = async (record: DonationRecord) => {
  try {
    await axios.put(`http://localhost:8080/api/donation/${record.recordId}`, {
      status: DonationStatus.RECEIVED,
    })
    alert('已成功接收捐赠记录')
    fetchDonationRecords()
    showStatusActionModal.value = false
  } catch (error) {
    console.error('接收捐赠记录失败:', error)
    alert('接收捐赠记录失败，请稍后重试')
  }
}

// 拒绝捐赠
const rejectDonation = async (record: DonationRecord) => {
  try {
    await axios.put(`http://localhost:8080/api/donation/${record.recordId}`, {
      status: DonationStatus.REJECTED,
    })
    alert('已成功拒绝捐赠记录')
    fetchDonationRecords()
    showStatusActionModal.value = false
  } catch (error) {
    console.error('拒绝捐赠记录失败:', error)
    alert('拒绝捐赠记录失败，请稍后重试')
  }
}

// 获取合作伙伴列表
const fetchPartners = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/admin/partner/list')
    partners.value = response.data.data.records
  } catch (error) {
    console.error('获取合作伙伴失败:', error)
  }
}

// 打开分配模态框
const openAllocateModal = (record: DonationRecord) => {
  currentRecord.value = record
  selectedPartnerId.value = undefined
  showAllocateModal.value = true
}

// 处理分配
const handleAllocate = async () => {
  const selectedPartner = partners.value.find(
    (partner) => partner.partnerId === selectedPartnerId.value,
  )
  if (!selectedPartnerId.value || !selectedPartner) {
    alert('请选择合作伙伴')
    return
  }

  const allocationData = {
    recordId: currentRecord.value.recordId,
    partnerId: selectedPartnerId.value,
    partnerName: selectedPartner.partnerName,
    quantity: currentRecord.value.quantity,
    type: currentRecord.value.type,
  }

  try {
    const response = await axios.post(
      'http://localhost:8080/api/admin/allocation/allocate',
      allocationData,
    )
    if (response.data.code === 200) {
      alert('分配成功')
      showAllocateModal.value = false
      fetchDonationRecords()
    } else {
      alert(response.data.message || '分配失败')
    }
  } catch (error) {
    console.error('分配失败:', error)
    alert('分配失败，请重试')
  }
}
</script>

<style scoped>
/* 样式部分保持不变，与之前版本一致 */
.modal {
  z-index: 9999; /* 提高遮罩层层级 */
}

.donation-record-management {
  margin-left: 300px;
  padding: 20px;
}

.action-bar {
  justify-content: flex-start; /* 内容左对齐，默认是space-between */
  align-items: center;
  gap: 15px; /* 搜索栏与其他元素的间距（如有） */
}

.search-and-filter {
  margin-top: 25px;
  display: flex; /* 启用flex布局 */
  align-items: center;
  gap: 100px; /* 搜索框和状态筛选栏之间的间距 */
}

.search-box,
.status-filter {
  margin: 0; /* 移除原有外边距，避免布局偏移 */
}

.status-filter {
  white-space: nowrap; /* 防止状态筛选栏换行 */
}

.search-box {
  display: flex;
  margin-top: -2rex;
  margin-left: -2.7rex;
  align-items: center;
  background: white;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.search-box input {
  border: none;
  padding: 10px 16px;
  width: 300px;
  outline: none;
}

.search-button {
  background: #f0f0f0;
  color: #666;
  border: none;
  padding: 10px 16px;
  cursor: pointer;
}

.status-filter {
  margin-top: -2rex;
  margin-left: -10rex;
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-filter select {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  outline: none;
}

.table-container {
  margin-left: -2.7rex;
  margin-top: 1rex;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  width: 103%; /* 撑满容器宽度 */
}

.table-header {
  padding: 16px 24px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 50px; /* 从20px增加到30px */
}

.actions {
  position: relative; /* 作为定位基准 */
  overflow: visible; /* 允许子元素溢出 */
}

.status-popup {
  position: absolute; /* 相对于 `.actions` 定位 */
  top: 0; /* 顶部对齐 */
  right: -80px; /* 向右偏移（根据实际调整） */
  background: white; /* 背景色 */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); /* 阴影效果 */
  padding: 4px; /* 内边距 */
  border-radius: 4px; /* 圆角 */
  z-index: 10; /* 层级高于表格 */
}

.accept-button, .reject-button {
  display: block; /* 按钮垂直排列 */
  margin-bottom: 4px; /* 按钮间距 */
  width: 80px; /* 固定宽度 */
  text-align: center; /* 文字居中 */
}

.accept-button {
  color: #155724; /* 绿色 */
}

.reject-button {
  color: #721c24; /* 红色 */
}

.donation-table td {
  position: relative; /* 确保定位基准 */
  padding-right: 40px; /* 右侧预留空间 */
  white-space: nowrap; /* 防止文本换行 */
}

.donation-table {
  width: 100%;
  border-collapse: collapse;
}

.donation-table th,
.donation-table td {
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: center;
  white-space: nowrap; /* 禁止文本换行 */
}

.donation-table th {
  background-color: #f5f7fa;
  font-weight: 500;
  position: sticky;
  top: 0;
  z-index: 1;
}

.badge,
.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  min-width: 80px;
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

.status-pending {
  background-color: #fff3cd;
  color: #856404;
}
.status-received {
  background-color: #d4edda;
  color: #155724;
}
.status-rejected {
  background-color: #f8d7da;
  color: #721c24;
}
.status-assigned {
  background-color: #cce5ff;
  color: #004085;
}

.actions {
  display: flex;
  gap: 8px;
}

.view-button {
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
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
}

.page-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 状态操作弹窗样式 */
/* 状态操作弹窗样式 */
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
}

.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  width: 400px;
  max-width: 90%;
  padding: 14px;
  text-align: center;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.modal-header h3 {
  font-size: 1.25rem;
  font-weight: 600;
}

.close-button {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 1.25rem;
  color: #666;
}

.modal-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 新增按钮容器样式 */
.button-group {
  display: flex;
  justify-content: center;
  gap: 12px;
}

/* 修改后的按钮样式 */
.action-button {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  width: auto;
  min-width: 80px;
}

.accept-button {
  background-color: #4caf50;
  color: white;
}

.reject-button {
  background-color: #f44336;
  color: white;
}

.cancel-button {
  background-color: #f0f0f0;
  color: #666;
}

/* 详情模态框样式 */
.detail-title {
  color: #2c7d59;
  font-size: 1.25rem;
  font-weight: 600;
  margin-right: 20px;
}

.detail-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.06);
}

.status-tag-container {
  text-align: right;
  margin-bottom: 20px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
}

.detail-group {
  margin-bottom: 20px;
}

.group-title {
  color: #666;
  font-size: 1.1rem;
  margin-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 5px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  font-size: 0.95rem;
  color: #333;
}

.item-label {
  min-width: 80px;
  color: #999;
  text-align: right;
  margin-right: 15px;
}

/* 响应式调整 */
@media (max-width: 576px) {
  .info-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .item-label {
    margin-right: 0;
    margin-bottom: 5px;
    text-align: left;
  }
}
</style>