<template>
  <div class="donate-container">
    <div class="donate-content">
      <!-- 步骤指示器 -->
      <el-steps :active="activeStep" finish-status="success" simple>
        <el-step title="填写衣物信息"></el-step>
        <el-step title="填写取件信息"></el-step>
        <el-step title="提交申请"></el-step>
      </el-steps>
      
      <!-- 主内容容器 -->
      <div class="form-container">
        <!--填写衣物信息-->
        <div v-show="activeStep === 0" class="step-content">
          <h3 class="set-title">填写您要捐赠的衣物信息</h3>
          <el-form :model="data.form" :rules="rules" ref="oneDonateRef" label-width="120px">
            <!--新旧程度-->
            <el-form-item label="新旧程度" prop="type">
              <el-radio-group v-model="data.form.type">
                <el-radio v-for="item in conditions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>

            <!--衣物数量输入-->
            <el-form-item label="衣物数量" prop="quantity">
              <el-input-number v-model="data.form.quantity" :min="1"></el-input-number>
            </el-form-item>
          </el-form>

          <!--步骤操作按钮-->
          <div class="step-action">
            <el-button type="primary" @click="oneNextStep">下一步</el-button>
          </div>
        </div>

        <!--填写取件信息-->
        <div v-show="activeStep === 1" class="step-content">
          <h3 class="set-title">填写取件信息</h3>
          <el-form :model="data.form" :rules="rules" ref="twoDonateRef" label-width="120px">
            <!--取件时间-->
            <el-form-item label="预约取件时间" prop="pickupTime">
              <el-date-picker 
                v-model="data.form.pickupTime" 
                type="datetime" 
                placeholder="选择日期与时间" 
                value-format="YYYY-MM-DD HH:MM:ss">
              </el-date-picker>
            </el-form-item>
            
            <!--联系人姓名-->
            <el-form-item label="联系人姓名" prop="contactName">
              <el-input v-model="data.form.contactName" placeholder="请输入联系人姓名"></el-input>
            </el-form-item>
            <!--联系电话-->
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="data.form.contactPhone" placeholder="请输入联系电话"></el-input>
            </el-form-item>
            <!--地址-->
            <el-form-item label="取件地址" prop="pickupAddress">
              <el-input v-model="data.form.pickupAddress" placeholder="请输入取件地址"></el-input>
            </el-form-item>
            <!--备注-->
            <el-form-item label="备注" prop="notes">
              <el-input :rows="2" type="textarea" v-model="data.form.notes" placeholder="如有特殊需求请填写"></el-input>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <el-button @click="prevStep">上一步</el-button>
            <el-button type="primary" @click="twoNextStep">下一步</el-button>
          </div>
        </div>

        <!-- 步骤3 提交申请-->
        <div v-show="activeStep === 2" class="step-content">
          <h3 class="step-title">确认捐赠信息</h3>
          <!--确认卡片信息-->
          <el-card class="confirm-card">
            <div class="confirm-grid">
              <!--衣物信息-->
              <div class="confirm-section">
                <h4>衣物信息</h4>
                <p><span class="lable">新旧程度：</span>{{ getTypeLabel(data.form.type) }}</p>
                <p><span class="lable">衣物数量：</span>{{ data.form.quantity }}</p>
              </div>
              
              <!--取件信息-->
              <div class="confirm-section">
                <h4>取件信息</h4>
                <p><span class="lable">取件时间：</span>{{ data.form.pickupTime }}</p>
                <p><span class="lable">联系人姓名：</span>{{ data.form.contactName }}</p>
                <p><span class="lable">联系电话：</span>{{ data.form.contactPhone }}</p>
                <p><span class="lable">取件地址：</span>{{ data.form.pickupAddress }}</p>
              </div>
            </div>

            <!--备注-->
            <div class="confirm-item">
              <h4>备注</h4>
              <p>{{ data.form.notes || "无" }}</p>
            </div>
          </el-card>

          <div class="confirm-btn">
            <el-button @click="prevStep">上一步</el-button>
            <el-button type="primary" @click="submitDonate">提交申请</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from 'axios';
import router from '@/router';

// 定义响应式数据对象，包含表单数据
const data = reactive({
  form: {
    userId: 1,
    type: 'ALMOST_NEW',
    quantity: 1,
    pickupTime: null,
    contactName: null,
    contactPhone: null,
    pickupAddress: null,
    notes: null,
  },
});

// 定义新旧程度选项数组，包含值和对应的显示标签
const conditions = [
  { value: 'NEW', label: '全新' },
  { value: 'ALMOST_NEW', label: '几乎全新' },
  { value: 'LIGHTLY_USED', label: '轻微使用' },
  { value: 'NORMALLY_USED', label: '正常使用' },
  { value: 'NOTICEABLY_WORN', label: '磨损明显' },
];

// 定义表单验证规则对象，针对不同字段设置必填等验证规则
const rules = {
  type: [
    { required: true, message: '请选择衣物状态', trigger: 'change' },
  ],
  quantity: [
    { required: true, message: '请选择数量', trigger: 'change' },
  ],
  pickupTime: [
    { required: true, message: '请选择取件时间', trigger: 'change' },
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' },
  ],
  contactPhone: [
    { required: true, message: '请输入联系人电话', trigger: 'blur' },
  ],
  pickupAddress: [
    { required: true, message: '请输入取货地址', trigger: 'blur' },
  ],
};

// 定义当前步骤的响应式引用，初始为0
const activeStep = ref(0);
// 定义第一个表单的引用
const oneDonateRef = ref();
// 定义第二个表单的引用
const twoDonateRef = ref();

// 第一步的下一步按钮点击处理函数
const oneNextStep = () => {
  const userId = localStorage.getItem('userId');
  if (!userId) {
    ElMessage.error('请先登录');
    return;
  }
  oneDonateRef.value?.validate((valid: boolean) => {
    if (valid) {
      // 强制更新表单数据（确保响应式生效）
      data.form = { ...data.form };
      activeStep.value++;
    } else {
      ElMessage.error('请完善衣物信息');
    }
  });
};

// 上一步按钮点击处理函数
const prevStep = () => {
  activeStep.value--;
};

// 第二步的下一步按钮点击处理函数
const twoNextStep = () => {
  twoDonateRef.value?.validate((valid: boolean) => {
    if (valid) {
      activeStep.value++;
    }
  });
};

// 根据表单中选择的新旧程度值获取对应的显示标签
const getTypeLabel = (value: string) => {
  const option = conditions.find(item => item.value === value);
  return option ? option.label : '无';
};

// 将前端显示的新旧程度值映射为后端需要的值
const mapToBackendCondition = (frontendCondition: string) => {
  switch (frontendCondition) {
    case 'NEW':
      return 'NEW';
    case 'ALMOST_NEW':
      return 'ALMOST_NEW';
    case 'LIGHTLY_USED':
      return 'LIGHTLY_USED';
    case 'NORMALLY_USED':
      return 'NORMALLY_USED';
    case 'NOTICEABLY_WORN':
      return 'NOTICEABLY_WORN';
    default:
      return 'NORMALLY_USED';
  }
};

// 提交捐赠申请的处理函数
const submitDonate = async () => {
  const userId = localStorage.getItem('userId');
  if (!userId) {
    ElMessage.error('请先登录');
    return;
  }
  const submitData = {
    userId: parseInt(userId, 10),
    type: mapToBackendCondition(data.form.type),
    quantity: data.form.quantity,
    status: 'PENDING',
    pickupTime: data.form.pickupTime,
    pickupAddress: data.form.pickupAddress,
    contactName: data.form.contactName,
    contactPhone: data.form.contactPhone,
    notes: data.form.notes,
  };
  console.log('提交数据：', submitData);
  try {
    const response = await axios.post('http://localhost:8080/api/donation/submit', submitData);
  
    if (response.data.code === 200) {
      ElMessage.success('提交成功');
      router.push('/donate-success');
    } else {
      ElMessage.error(response.data.message || '提交失败，请重试');
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试');
  }
};

// 组件挂载完成后的钩子函数
onMounted(() => {
  console.log('表单初始化完成');
  loadUserId();
});

// 从本地存储加载用户ID并赋值给表单的函数
const loadUserId = () => {
  const userId = localStorage.getItem('userId');
  if (userId) {
    data.form.userId = parseInt(userId, 10); // 赋值给表单
  } 
};
</script>

<style scoped>
/* 捐赠容器样式 */
.donate-container {
  margin-top: 10px;
  top: 8vh; 
  left: 0; 
  width: 100%; 
  height: 150vh;
  display: flex;
  justify-content: center;
  z-index: 100;
  overflow: hidden;
}

/* 捐赠内容样式 */
.donate-content {
  width: 90%; 
  margin-top: 50px;
  max-width: 800px;
  height: 84vh;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
}

/* 表单主容器 */
.form-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 0vh;
  overflow-y: auto; /* 添加垂直滚动条 */
  padding: 0 10px;
}

/* 步骤内容样式 */
.step-content {
  width: 100%;
  max-width: 600px;
}

/* 步骤标题样式 */
.step-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
  text-align: center;
}

/* 步骤操作按钮容器样式 */
.step-action {
  margin-top: 70px;
  text-align: center;
}

.form-footer, .confirm-btn {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

/* 确认卡片样式 - 优化后的样式 */
.confirm-card {
  margin-top: 15px;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

/* 使用网格布局优化确认信息区域 */
.confirm-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
  margin-bottom: 15px;
}

/* 确认部分样式 */
.confirm-section {
  padding-bottom: 10px;
  margin-bottom: 10px;
}

/* 确认部分标题样式 */
.confirm-section h4, .confirm-item h4 {
  margin-bottom: 10px;
  color: #409EFF;
  font-size: 15px;
}

/* 确认部分段落样式 */
.confirm-section p {
  margin-bottom: 5px;
  color: #666;
  font-size: 14px;
}

/* 标签样式 */
.lable {
  display: inline-block;
  min-width: 80px;
  color: #999;
}

/* 备注样式 */
.confirm-item p {
  color: #666;
  font-size: 14px;
  padding: 8px;
  background-color: #f8f8f8;
  border-radius: 4px;
}

/* 滚动条样式优化 */
::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 小屏幕适配 */
@media (max-width: 600px) {
  .donate-content {
    padding: 15px;
  }
  
  .confirm-grid {
    grid-template-columns: 1fr;
  }
  
  .lable {
    min-width: 70px;
  }
  
  .el-form-item {
    margin-bottom: 15px;
  }
  
  .el-form-item__label {
    font-size: 14px;
  }
  
  .step-title {
    font-size: 16px;
  }
}
</style>