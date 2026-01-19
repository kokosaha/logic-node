<template>
  <div class="validation-rules">
    <!-- 工具栏 -->
    <el-card shadow="never" class="toolbar-card">
      <el-row :gutter="20" align="middle">
        <el-col :span="12">
          <el-statistic title="验证规则总数" :value="validationStore.totalRulesCount" />
        </el-col>
        <el-col :span="12">
          <el-statistic title="已启用" :value="validationStore.enabledRulesCount">
            <template #suffix>
              <el-icon color="#67C23A"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
      <el-divider />
      <el-space wrap>
        <el-button type="primary" :icon="Plus" @click="handleCreate">新建验证规则</el-button>
        <el-button :icon="Refresh" @click="handleRefresh" :loading="validationStore.loading">刷新</el-button>
        <el-button :icon="DocumentCopy" @click="handleUseTemplate">使用模板</el-button>
      </el-space>
    </el-card>

    <!-- 规则列表 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="validationStore.rules"
        v-loading="validationStore.loading"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="ruleId" label="规则ID" width="180" />
        <el-table-column prop="name" label="规则名称" width="200" />
        <el-table-column prop="type" label="验证类型" width="150">
          <template #default="{ row }">
            <el-tag>{{ getRuleTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="enabled" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              @change="handleToggleEnabled(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-space wrap>
              <el-button size="small" :icon="View" @click="handleView(row)">查看</el-button>
              <el-button size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" :icon="Document" @click="handleTest(row)">测试</el-button>
              <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新建/编辑对话框 -->
    <el-dialog
      v-model="formDialogVisible"
      :title="formMode === 'create' ? '新建验证规则' : '编辑验证规则'"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="规则名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入规则名称" />
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入描述信息"
          />
        </el-form-item>

        <el-form-item label="验证类型" prop="type">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="JSON Schema验证" value="JSON_SCHEMA" />
            <el-option label="正则表达式验证" value="REGEX" disabled />
            <el-option label="自定义验证" value="CUSTOM" disabled />
          </el-select>
        </el-form-item>

        <el-form-item label="Schema定义" prop="schemaDefinition" v-if="form.type === 'JSON_SCHEMA'">
          <el-input
            v-model="form.schemaDefinition"
            type="textarea"
            :rows="12"
            placeholder="请输入JSON Schema定义"
          />
          <div class="schema-tips">
            <el-link type="primary" :icon="QuestionFilled" @click="showSchemaHelp">JSON Schema帮助</el-link>
          </div>
        </el-form-item>

        <el-form-item label="严格模式">
          <el-switch v-model="form.strictMode" />
          <span class="form-tip">严格模式下，额外的字段会导致验证失败</span>
        </el-form-item>

        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ formMode === 'create' ? '创建' : '保存' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 测试对话框 -->
    <el-dialog
      v-model="testDialogVisible"
      title="测试验证规则"
      width="700px"
    >
      <div class="test-container">
        <div class="test-input">
          <div class="input-label">测试消息（JSON格式）:</div>
          <el-input
            v-model="testMessage"
            type="textarea"
            :rows="10"
            placeholder='{"deviceId":"device_1","timestamp":1234567890,"data":{"temperature":25.5}}'
          />
        </div>

        <el-button
          type="primary"
          :icon="Promotion"
          @click="runTest"
          :loading="testing"
          style="width: 100%; margin: 15px 0"
        >运行测试</el-button>

        <div v-if="testResult" class="test-result">
          <div class="result-header">
            <span>测试结果:</span>
            <el-tag :type="testResult.isValid ? 'success' : 'danger'" size="large">
              <el-icon><component :is="testResult.isValid ? 'CircleCheck' : 'CircleClose'" /></el-icon>
              {{ testResult.isValid ? '验证通过' : '验证失败' }}
            </el-tag>
          </div>

          <div v-if="!testResult.isValid && testResult.errors?.length > 0" class="error-details">
            <div class="error-title">错误信息:</div>
            <ul class="error-list">
              <li v-for="(error, index) in testResult.errors" :key="index">{{ error }}</li>
            </ul>
          </div>

          <el-descriptions :column="2" border style="margin-top: 15px">
            <el-descriptions-item label="验证耗时">
              {{ testResult.validationTime }} ms
            </el-descriptions-item>
            <el-descriptions-item label="规则ID">
              {{ testResult.ruleId }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-dialog>

    <!-- Schema模板对话框 -->
    <el-dialog
      v-model="templateDialogVisible"
      title="选择Schema模板"
      width="600px"
    >
      <el-row :gutter="20">
        <el-col :span="12" v-for="template in schemaTemplates" :key="template.id">
          <el-card shadow="hover" class="template-card" @click="useTemplate(template)">
            <div class="template-name">{{ template.name }}</div>
            <div class="template-desc">{{ template.description }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Refresh, DocumentCopy, View, Edit, Document, Delete,
  CircleCheck, CircleClose, QuestionFilled, Promotion
} from '@element-plus/icons-vue'
import { useValidationStore } from '@/stores/validation'

const validationStore = useValidationStore()

const formDialogVisible = ref(false)
const testDialogVisible = ref(false)
const templateDialogVisible = ref(false)
const formRef = ref(null)
const formMode = ref('create')
const submitting = ref(false)
const testing = ref(false)
const testMessage = ref('')
const testResult = ref(null)
const currentTestRule = ref(null)

const defaultForm = () => ({
  ruleId: '',
  name: '',
  description: '',
  type: 'JSON_SCHEMA',
  schemaDefinition: JSON.stringify({
    type: 'object',
    properties: {
      deviceId: { type: 'string' },
      timestamp: { type: 'integer' },
      data: { type: 'object' }
    },
    required: ['deviceId', 'timestamp', 'data']
  }, null, 2),
  strictMode: true,
  enabled: true
})

const form = ref(defaultForm())

const formRules = {
  name: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择验证类型', trigger: 'change' }],
  schemaDefinition: [{ required: true, message: '请输入Schema定义', trigger: 'blur' }]
}

// Schema模板
const schemaTemplates = [
  {
    id: 'device-data',
    name: '设备数据模板',
    description: '标准设备数据上报格式',
    schema: {
      type: 'object',
      properties: {
        deviceId: { type: 'string' },
        timestamp: { type: 'integer' },
        data: {
          type: 'object',
          properties: {
            temperature: { type: 'number', minimum: -50, maximum: 100 },
            humidity: { type: 'number', minimum: 0, maximum: 100 }
          },
          required: ['temperature', 'humidity']
        }
      },
      required: ['deviceId', 'timestamp', 'data']
    }
  },
  {
    id: 'device-status',
    name: '设备状态模板',
    description: '设备状态上报格式',
    schema: {
      type: 'object',
      properties: {
        deviceId: { type: 'string' },
        status: { type: 'string', enum: ['online', 'offline', 'fault'] },
        timestamp: { type: 'integer' }
      },
      required: ['deviceId', 'status', 'timestamp']
    }
  },
  {
    id: 'device-alarm',
    name: '设备告警模板',
    description: '设备告警上报格式',
    schema: {
      type: 'object',
      properties: {
        deviceId: { type: 'string' },
        alarmType: { type: 'string' },
        alarmLevel: { type: 'string', enum: ['info', 'warning', 'error', 'critical'] },
        message: { type: 'string' },
        timestamp: { type: 'integer' }
      },
      required: ['deviceId', 'alarmType', 'alarmLevel', 'timestamp']
    }
  },
  {
    id: 'custom',
    name: '自定义模板',
    description: '空白模板',
    schema: {
      type: 'object',
      properties: {},
      required: []
    }
  }
]

// 获取规则类型文本
const getRuleTypeText = (type) => {
  const types = {
    'JSON_SCHEMA': 'JSON Schema',
    'REGEX': '正则表达式',
    'CUSTOM': '自定义'
  }
  return types[type] || type
}

// 刷新列表
const handleRefresh = async () => {
  await validationStore.fetchRules()
  ElMessage.success('刷新成功')
}

// 新建规则
const handleCreate = () => {
  formMode.value = 'create'
  form.value = defaultForm()
  form.value.ruleId = `rule-${Date.now()}`
  formDialogVisible.value = true
}

// 查看规则
const handleView = (row) => {
  ElMessageBox.alert(
    `<pre style="max-height: 400px; overflow: auto;">${row.schemaDefinition}</pre>`,
    `规则详情 - ${row.name}`,
    { dangerouslyUseHTMLString: true, confirmButtonText: '关闭' }
  )
}

// 编辑规则
const handleEdit = (row) => {
  formMode.value = 'edit'
  form.value = { ...row }
  formDialogVisible.value = true
}

// 测试规则
const handleTest = (row) => {
  currentTestRule.value = row
  testMessage.value = JSON.stringify({
    deviceId: 'device_1',
    timestamp: Date.now(),
    data: {
      temperature: 25.5,
      humidity: 60
    }
  }, null, 2)
  testResult.value = null
  testDialogVisible.value = true
}

// 运行测试
const runTest = async () => {
  if (!testMessage.value) {
    ElMessage.warning('请输入测试消息')
    return
  }

  testing.value = true
  try {
    const result = await validationStore.testRule(currentTestRule.value.ruleId, testMessage.value)
    testResult.value = result
  } catch (error) {
    ElMessage.error(error.message || '测试失败')
  } finally {
    testing.value = false
  }
}

// 删除规则
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除验证规则"${row.name}"吗？此操作不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await validationStore.deleteRule(row.ruleId)
      ElMessage.success('删除成功')
    } catch (error) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {})
}

// 切换启用状态
const handleToggleEnabled = async (row) => {
  try {
    await validationStore.updateRule(row.ruleId, row)
    ElMessage.success(row.enabled ? '已启用' : '已禁用')
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
    // 恢复状态
    row.enabled = !row.enabled
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    // 验证Schema是否为有效JSON
    if (form.value.type === 'JSON_SCHEMA') {
      try {
        JSON.parse(form.value.schemaDefinition)
      } catch {
        ElMessage.error('Schema定义不是有效的JSON格式')
        return
      }
    }

    submitting.value = true

    if (formMode.value === 'create') {
      await validationStore.createRule(form.value)
      ElMessage.success('创建成功')
    } else {
      await validationStore.updateRule(form.value.ruleId, form.value)
      ElMessage.success('更新成功')
    }

    formDialogVisible.value = false
    await handleRefresh()
  } catch (error) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

// 使用模板
const handleUseTemplate = () => {
  templateDialogVisible.value = true
}

// 应用模板
const useTemplate = (template) => {
  form.value.schemaDefinition = JSON.stringify(template.schema, null, 2)
  form.value.name = template.name
  form.value.description = template.description
  templateDialogVisible.value = false
  formDialogVisible.value = true
}

// 显示Schema帮助
const showSchemaHelp = () => {
  window.open('https://json-schema.org/understanding-json-schema/', '_blank')
}

onMounted(() => {
  validationStore.fetchRules()
})
</script>

<style scoped>
.validation-rules {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar-card {
  flex-shrink: 0;
}

.table-card {
  flex: 1;
}

.schema-tips {
  margin-top: 8px;
  font-size: 12px;
}

.form-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #909399;
}

.test-container {
  padding: 10px;
}

.input-label {
  margin-bottom: 10px;
  font-weight: 600;
  color: #303133;
}

.test-result {
  margin-top: 20px;
  padding: 15px;
  background: #F5F7FA;
  border-radius: 4px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  font-weight: 600;
  font-size: 14px;
}

.error-details {
  background: #FEF0F0;
  padding: 10px;
  border-left: 3px solid #F56C6C;
  border-radius: 4px;
}

.error-title {
  font-weight: 600;
  color: #F56C6C;
  margin-bottom: 8px;
}

.error-list {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  font-size: 12px;
}

.error-list li {
  margin-bottom: 4px;
}

.template-card {
  cursor: pointer;
  margin-bottom: 15px;
  transition: all 0.3s;
}

.template-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.template-name {
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 8px;
  color: #303133;
}

.template-desc {
  font-size: 12px;
  color: #909399;
}
</style>
