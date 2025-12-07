<template>
  <div class="partner-management">
    <!-- 添加按钮 -->
    <div class="action-bar">
      <button @click="openAddModal" class="add-button">点击添加</button>
    </div>

    <!-- 表格容器 -->
    <div class="table-container">
      <div class="table-header">
        <h2>合作伙伴列表</h2>
        <div class="stats">
          <span>总记录数: {{ totalRecords }}</span>
        </div>
      </div>

      <div class="table-wrapper">
        <table class="partner-table">
          <thead>
            <tr>
              <th>序号</th>
              <th>名称</th>
              <th>联系人</th>
              <th>电话</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(partner, index) in processedPartners" :key="partner.partnerId">
              <td>{{ getSequenceNumber(index) }}</td>
              <td class="text-ellipsis">{{ partner.partnerName }}</td>
              <td class="text-ellipsis">{{ partner.contactName }}</td>
              <td class="text-ellipsis">{{ partner.contactPhone }}</td>
              <td class="actions">
                <button @click="editPartner(partner)" class="edit-button">编辑</button>
                <button
                  v-if="partner.partnerId"
                  @click="deletePartner(partner.partnerId)"
                  class="delete-button"
                >
                  删除
                </button>
              </td>
            </tr>
            <tr v-if="processedPartners.length === 0">
              <td colspan="5" class="empty-message">暂无合作伙伴记录</td>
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

    <!-- 添加/编辑模态框 -->
    <div v-if="showModal" class="modal">
      <div class="modal-content">
        <div class="modal-header">
          <h2>{{ formTitle }}</h2>
          <button @click="closeModal" class="close-button">
            <i class="fa fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSubmit">
            <div class="form-group">
              <label>合作伙伴名称：</label>
              <input
                type="text"
                v-model="formData.partnerName"
                required
                placeholder="请输入合作伙伴名称"
              />
            </div>
            <div class="form-group">
              <label>联系人姓名：</label>
              <input
                type="text"
                v-model="formData.contactName"
                required
                placeholder="请输入联系人姓名"
              />
            </div>
            <div class="form-group">
              <label>联系人电话：</label>
              <input
                type="tel"
                v-model="formData.contactPhone"
                required
                placeholder="请输入联系电话"
              />
            </div>
            <div class="form-group">
              <label>地址：</label>
              <input type="text" v-model="formData.address" required placeholder="请输入地址" />
            </div>
            <button type="submit" class="submit-button">
              {{ formTitle === '添加合作伙伴' ? '提交' : '更新' }}
            </button>
            <button @click="closeModal" class="cancel-button">取消</button>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import axios from 'axios'

// 状态管理
const partners = ref<Partner[]>([])
const showModal = ref(false) // 控制模态框显示隐藏
const formData = reactive<Partner>({
  partnerId: 0,
  partnerName: '',
  contactName: '',
  contactPhone: '',
  address: '',
})
const isEditMode = ref(false)
const formTitle = ref('')

// 分页相关状态
const currentPage = ref(1)
const pageSize = ref(5) // 每页显示5条记录
const totalRecords = ref(0)
const totalPages = ref(0)

// 计算序号方法
const getSequenceNumber = (index: number) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// 计算处理后的合作伙伴列表，用于分页展示
const processedPartners = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return partners.value.slice(startIndex, endIndex)
})

// 监听当前页码变化，重新加载数据
watch(currentPage, () => {
  fetchPartners()
})

// 生命周期：初始化加载数据
onMounted(() => {
  fetchPartners()
})

// 获取合作伙伴列表
const fetchPartners = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/admin/partner/list')
    partners.value = response.data.data.records
    totalRecords.value = partners.value.length
    totalPages.value = Math.ceil(totalRecords.value / pageSize.value)
  } catch (error) {
    console.error('获取合作伙伴失败:', error)
  }
}

// 打开添加模态框
const openAddModal = () => {
  resetForm()
  showModal.value = true
  formTitle.value = '添加合作伙伴'
}

// 编辑合作伙伴
const editPartner = (partner: Partner) => {
  resetForm(partner)
  isEditMode.value = true
  showModal.value = true
  formTitle.value = '编辑合作伙伴'
}

// 重置表单
const resetForm = (partner?: Partner) => {
  formData.partnerId = partner ? partner.partnerId : 0
  formData.partnerName = partner ? partner.partnerName : ''
  formData.contactName = partner ? partner.contactName : ''
  formData.contactPhone = partner ? partner.contactPhone : ''
  formData.address = partner ? partner.address : ''
}

// 提交表单
const handleSubmit = async () => {
  try {
    if (isEditMode.value) {
      // 更新操作
      await axios.put('http://localhost:8080/api/admin/partner/update', formData)
      alert('更新成功')
    } else {
      // 添加操作
      await axios.post('http://localhost:8080/api/admin/partner/add', formData)
      alert('添加成功')
    }
    closeModal()
    fetchPartners() // 刷新列表
  } catch (error) {
    console.error('操作失败:', error)
    alert('操作失败，请检查输入')
  }
}

// 删除合作伙伴
const deletePartner = async (id: number) => {
  if (confirm('确认删除此合作伙伴？')) {
    try {
      await axios.delete(`http://localhost:8080/api/admin/partner/delete/${id}`)
      alert('删除成功')
      fetchPartners() // 刷新列表
    } catch (error) {
      console.error('删除失败:', error)
      alert('删除失败，请重试')
    }
  }
}

// 关闭模态框
const closeModal = () => {
  showModal.value = false
  isEditMode.value = false
  resetForm()
}

// 接口返回数据类型（与后端实体类保持一致）
interface Partner {
  partnerId?: number
  partnerName: string
  contactName: string
  contactPhone: string
  address: string
}
</script>

<style scoped>
/* 表格容器 - 调整宽度计算 */
.table-container {
  position: fixed;
  margin-left: 360px; /* 与侧边栏宽度保持一致 */
  margin-top: 5px;
  width: 65%; /* 自适应宽度 */
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 表格头部样式 */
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

/* 表格样式优化 */
.partner-table {
  width: 100%;
  border-collapse: collapse;
}

/* 表头样式 */
.partner-table th {
  background-color: #f5f7fa;
  color: #333;
  font-weight: 500;
  padding: 14px 16px;
  text-align: center;
  border-bottom: 1px solid #e0e0e0;
  white-space: nowrap; /* 表头不换行 */
}

/* 单元格样式 */
.partner-table td {
  text-align: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
  white-space: nowrap; /* 禁止内容换行 */
  overflow: hidden;
  text-overflow: ellipsis; /* 超出内容显示省略号 */
}

/* 操作列样式 */
.actions {
  display: flex;
  gap: 8px;
}

.add-button {
  margin-top: 40px;
  margin-left: 360px;
  background-color: #4a90e2;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 12px 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 8px rgba(74, 144, 226, 0.2);
  font-size: 16px;
  font-weight: 500;
}

.add-button:hover {
  background-color: #3a80d2;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(74, 144, 226, 0.3);
}

.edit-button,
.delete-button {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  color: white;
  cursor: pointer;
  transition: all 0.2s;
}

.edit-button {
  background-color: #4a90e2;
}

.delete-button {
  background-color: #e53935;
}

/* 空数据提示 */
.empty-message {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

/* 分页控件样式 */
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

/* 悬停效果 */
.partner-table tr:hover {
  background-color: #f9fafc;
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
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  width: 480px;
  max-width: 90%;
  padding: 32px;
  position: relative;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.modal-header h2 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.close-button {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
  transition: color 0.2s;
}

.close-button:hover {
  color: #333;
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

.form-group input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  outline: none;
  transition: border-color 0.2s;
}

.form-group input:focus {
  border-color: #4a90e2;
}

.submit-button,
.cancel-button {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.submit-button {
  background-color: #4a90e2;
  color: white;
}

.submit-button:hover {
  background-color: #3a80d2;
}

.cancel-button {
  background-color: #f0f0f0;
  color: #666;
}

.cancel-button:hover {
  background-color: #e0e0e0;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .table-container {
    margin-left: 20px;
    width: calc(100% - 40px);
  }
}
</style>
