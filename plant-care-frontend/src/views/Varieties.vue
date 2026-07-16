<script setup>
import { ref, onMounted } from 'vue'
import { fetchVarieties, searchVarieties, createVariety, updateVariety, deleteVariety } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const error = ref(null)
const varieties = ref([])
const searchQuery = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  id: null,
  name: '',
  waterCycle: null,
  fertilizerCycle: null,
  description: '',
})

const rules = {
  name: [{ required: true, message: '请输入品种名称', trigger: 'blur' }],
  waterCycle: [{ type: 'number', min: 1, message: '请输入有效天数', trigger: 'blur' }],
  fertilizerCycle: [{ type: 'number', min: 1, message: '请输入有效天数', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  error.value = null
  try {
    const res = searchQuery.value
      ? await searchVarieties(searchQuery.value)
      : await fetchVarieties()
    varieties.value = res.data
  } catch {
    error.value = '加载失败，请检查后端服务'
  } finally {
    loading.value = false
  }
}

function openCreate() {
  dialogTitle.value = '新增品种'
  form.value = { id: null, name: '', waterCycle: null, fertilizerCycle: null, description: '' }
  dialogVisible.value = true
}

function openEdit(row) {
  dialogTitle.value = '编辑品种'
  form.value = { ...row }
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除品种「${row.name}」吗？`, '确认删除', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
    await deleteVariety(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // cancelled
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const payload = {
      name: form.value.name,
      waterCycle: form.value.waterCycle,
      fertilizerCycle: form.value.fertilizerCycle,
      description: form.value.description,
    }
    if (form.value.id) {
      await updateVariety(form.value.id, payload)
      ElMessage.success('已更新')
    } else {
      await createVariety(payload)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    await load()
  } catch {
    ElMessage.error('操作失败')
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="varieties-page">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchQuery"
          placeholder="搜索品种..."
          clearable
          :prefix-icon="Search"
          style="width: 260px"
          @clear="load"
          @keyup.enter="load"
        >
          <template #append>
            <el-button @click="load">搜索</el-button>
          </template>
        </el-input>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增品种</el-button>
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

    <!-- Table -->
    <template v-else>
      <div v-if="varieties.length === 0" class="state-box">
        <el-icon :size="40"><Collection /></el-icon>
        <p>暂无品种数据</p>
        <el-button type="primary" @click="openCreate">添加第一个品种</el-button>
      </div>

      <el-table v-else :data="varieties" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="品种名称" min-width="140">
          <template #default="{ row }">
            <span class="variety-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="waterCycle" label="浇水周期" width="120">
          <template #default="{ row }">
            <span v-if="row.waterCycle">每 {{ row.waterCycle }} 天</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="fertilizerCycle" label="施肥周期" width="120">
          <template #default="{ row }">
            <span v-if="row.fertilizerCycle">每 {{ row.fertilizerCycle }} 天</span>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </template>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="品种名称" prop="name">
          <el-input v-model="form.name" placeholder="如：月季、多肉" />
        </el-form-item>
        <el-form-item label="浇水周期" prop="waterCycle">
          <el-input-number v-model="form.waterCycle" :min="1" :max="365" placeholder="天数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="施肥周期" prop="fertilizerCycle">
          <el-input-number v-model="form.fertilizerCycle" :min="1" :max="365" placeholder="天数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="品种描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="养护要点..." />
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
.varieties-page {
  /* fills content-inner */
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  gap: 12px;
  flex-wrap: wrap;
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

.variety-name {
  font-weight: 600;
  color: var(--color-ink);
}

.text-muted {
  color: var(--color-muted);
}
</style>
