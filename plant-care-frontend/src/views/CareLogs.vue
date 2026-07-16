<script setup>
import { ref, onMounted } from 'vue'
import { fetchCareLogs, createCareLog, deleteCareLog, fetchPlants, fetchDictItems } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const error = ref(null)
const logs = ref([])
const plants = ref([])
const careTypeOptions = ref([])
const plantFilter = ref(null)

const dialogVisible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  plant: null,
  careType: null,
  careDate: '',
  detail: '',
})

async function load() {
  loading.value = true
  error.value = null
  try {
    const res = await fetchCareLogs(plantFilter.value || undefined)
    logs.value = res.data
  } catch {
    error.value = '加载失败'
  } finally {
    loading.value = false
  }
}

async function loadOptions() {
  try {
    const [pRes, tRes] = await Promise.all([
      fetchPlants(),
      fetchDictItems('CARE_TYPE'),
    ])
    plants.value = pRes.data
    careTypeOptions.value = tRes.data
  } catch { /* ignore */ }
}

function openCreate() {
  const now = new Date()
  form.value = {
    plant: null,
    careType: null,
    careDate: now.toISOString().slice(0, 16),
    detail: '',
  }
  dialogVisible.value = true
}

async function handleDelete(log) {
  try {
    await ElMessageBox.confirm('确定删除这条养护记录吗？', '确认删除', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
    await deleteCareLog(log.id)
    ElMessage.success('已删除')
    await load()
  } catch { /* cancelled */ }
}

function extractId(val) {
  if (!val) return null
  return typeof val === 'object' ? val.id : val
}

async function handleSubmit() {
  if (!form.value.plant) { ElMessage.warning('请选择植物'); return }
  if (!form.value.careType) { ElMessage.warning('请选择养护类型'); return }
  if (!form.value.careDate) { ElMessage.warning('请选择养护时间'); return }

  submitting.value = true
  try {
    await createCareLog({
      plant: { id: extractId(form.value.plant) },
      careType: { id: extractId(form.value.careType) },
      careDate: form.value.careDate,
      detail: form.value.detail || null,
    })
    ElMessage.success('养护记录已添加')
    dialogVisible.value = false
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message || '添加失败'
    ElMessage.error(typeof msg === 'string' ? msg : '添加失败，请检查数据')
  } finally {
    submitting.value = false
  }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', {
    month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit',
  })
}

function getCareTypeLabel(log) {
  return log.careType?.itemName || '养护'
}

onMounted(() => {
  load()
  loadOptions()
})
</script>

<template>
  <div class="care-logs-page">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select
          v-model="plantFilter"
          placeholder="按植物筛选"
          clearable
          value-key="id"
          style="width: 200px"
          @change="load"
        >
          <el-option v-for="p in plants" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增记录</el-button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="state-box error">
      <p>{{ error }}</p>
      <el-button @click="load">重试</el-button>
    </div>

    <!-- Empty -->
    <div v-else-if="logs.length === 0" class="state-box">
      <el-icon :size="40"><Edit /></el-icon>
      <p>暂无养护记录</p>
      <el-button type="primary" @click="openCreate">添加第一条记录</el-button>
    </div>

    <!-- Table -->
    <el-table v-else :data="logs" stripe style="width: 100%">
      <el-table-column label="植物" min-width="140">
        <template #default="{ row }">
          <div class="plant-cell">
            <span class="plant-avatar-sm">{{ row.plant?.name?.charAt(0) }}</span>
            <span class="plant-name-sm">{{ row.plant?.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="养护类型" width="120">
        <template #default="{ row }">
          <span class="care-type-tag">{{ getCareTypeLabel(row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="养护时间" width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.careDate) }}
        </template>
      </el-table-column>
      <el-table-column label="详情" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.detail">{{ row.detail }}</span>
          <span v-else class="text-muted">—</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" title="新增养护记录" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="植物" required>
          <el-select v-model="form.plant" placeholder="选择植物" value-key="id" style="width: 100%">
            <el-option v-for="p in plants" :key="p.id" :label="p.name" :value="p" />
          </el-select>
        </el-form-item>
        <el-form-item label="养护类型" required>
          <el-select v-model="form.careType" placeholder="选择类型" value-key="id" style="width: 100%">
            <el-option v-for="t in careTypeOptions" :key="t.id" :label="t.itemName" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="养护时间" required>
          <el-date-picker
            v-model="form.careDate"
            type="datetime"
            placeholder="选择时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="详情">
          <el-input v-model="form.detail" type="textarea" :rows="3" placeholder="操作详情..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.care-logs-page {
  /* fills content-inner */
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  gap: 12px;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 80px 0;
  color: var(--color-muted);
}
.state-box.error { color: var(--color-danger); }

.plant-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.plant-avatar-sm {
  width: 30px;
  height: 30px;
  border-radius: var(--radius-sm);
  background: var(--color-primary-light);
  color: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.plant-name-sm {
  font-weight: 500;
  color: var(--color-ink);
}

.care-type-tag {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-primary);
  background: var(--color-primary-light);
  padding: 2px 10px;
  border-radius: var(--radius-sm);
}

.text-muted {
  color: var(--color-muted);
}
</style>
