<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchPlants, searchPlants, createPlant, updatePlant, deletePlant, fetchVarieties, fetchDictItems } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const error = ref(null)
const plants = ref([])
const varieties = ref([])
const statusOptions = ref([])
const statusFilter = ref('')
const searchQuery = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  id: null, name: '', variety: null, status: null,
  plantDate: '', location: '', remark: '',
})

const rules = { name: [{ required: true, message: '请输入植物名称', trigger: 'blur' }] }

const varietyEmoji = (name) => {
  const map = {
    '月季': '🌹', '多肉': '🪴', '绿萝': '🌿',
    '薄荷': '🌱', '茉莉': '🌸', '玫瑰': '🌹',
    '仙人掌': '🌵', '向日葵': '🌻', '吊兰': '🎋',
    '芦荟': '🌾', '发财树': '🪴', '文竹': '🎍',
  }
  return map[name] || '🪴'
}

const statusTagType = (code) => {
  const m = { HEALTHY: 'success', YELLOW: 'warning', WITHERED: 'danger', BLOOMING: '', DORMANT: 'info' }
  return m[code] || 'info'
}

const statusIcon = (code) => {
  const m = { HEALTHY: 'CircleCheck', YELLOW: 'Warning', WITHERED: 'CircleClose', BLOOMING: 'Star', DORMANT: 'Moon' }
  return m[code] || 'InfoFilled'
}

async function load() {
  loading.value = true
  error.value = null
  try {
    const res = searchQuery.value
      ? await searchPlants(searchQuery.value)
      : await fetchPlants(statusFilter.value || undefined)
    plants.value = res.data
  } catch { error.value = '加载失败' } finally { loading.value = false }
}

async function loadOptions() {
  try {
    const [vRes, sRes] = await Promise.all([fetchVarieties(), fetchDictItems('PLANT_STATUS')])
    varieties.value = vRes.data
    statusOptions.value = sRes.data
  } catch { /* ignore */ }
}

function openCreate() {
  dialogTitle.value = '新增植物'
  form.value = { id: null, name: '', variety: null, status: null, plantDate: '', location: '', remark: '' }
  dialogVisible.value = true
}

function openEdit(row) {
  dialogTitle.value = '编辑植物'
  form.value = {
    id: row.id, name: row.name, variety: row.variety, status: row.status,
    plantDate: row.plantDate || '', location: row.location || '', remark: row.remark || '',
  }
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.name}」吗？关联的养护记录和提醒也会被删除。`, '确认删除', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    await deletePlant(row.id)
    ElMessage.success('已删除')
    await load()
  } catch { /* cancelled */ }
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    const payload = {
      name: form.value.name,
      variety: form.value.variety ? { id: form.value.variety.id || form.value.variety } : null,
      status: form.value.status ? { id: form.value.status.id || form.value.status } : null,
      plantDate: form.value.plantDate || null,
      location: form.value.location || null,
      remark: form.value.remark || null,
    }
    if (form.value.id) {
      await updatePlant(form.value.id, payload)
      ElMessage.success('已更新')
    } else {
      await createPlant(payload)
      ElMessage.success('已创建')
    }
    dialogVisible.value = false
    await load()
  } catch { ElMessage.error('操作失败') } finally { submitting.value = false }
}

onMounted(() => { load(); loadOptions() })
</script>

<template>
  <div class="plants-page">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input v-model="searchQuery" placeholder="搜索植物..." clearable :prefix-icon="Search" style="width: 220px" @clear="load" @keyup.enter="load">
          <template #append><el-button @click="load">搜索</el-button></template>
        </el-input>
        <el-select v-model="statusFilter" placeholder="按状态筛选" clearable style="width: 160px" @change="load">
          <el-option v-for="s in statusOptions" :key="s.itemCode" :label="s.itemName" :value="s.itemCode" />
        </el-select>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增植物</el-button>
    </div>

    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
    </div>
    <div v-else-if="error" class="state-box error">
      <p>{{ error }}</p><el-button @click="load">重试</el-button>
    </div>
    <div v-else-if="plants.length === 0" class="state-box">
      <el-icon :size="40"><Sunny /></el-icon>
      <p>还没有植物，去添加第一株吧 🌱</p>
      <el-button type="primary" @click="openCreate">添加植物</el-button>
    </div>

    <div v-else class="plant-card-grid">
      <div v-for="plant in plants" :key="plant.id" class="plant-card" @click="router.push(`/plants/${plant.id}`)">
        <!-- Card header with icon -->
        <div class="card-header">
          <div class="plant-avatar">{{ varietyEmoji(plant.variety?.name) }}</div>
          <div class="card-header-info">
            <h3 class="plant-name">{{ plant.name }}</h3>
            <span class="plant-variety">
              <el-icon :size="13"><Collection /></el-icon>
              {{ plant.variety?.name || '未知品种' }}
            </span>
          </div>
          <div class="card-header-actions" @click.stop>
            <el-button text :icon="Edit" size="small" @click="openEdit(plant)" />
            <el-button text type="danger" :icon="Delete" size="small" @click="handleDelete(plant)" />
          </div>
        </div>

        <!-- Card body: meta -->
        <div class="card-meta">
          <div class="meta-row">
            <span class="meta-item">
              <el-icon :size="14"><Location /></el-icon>
              {{ plant.location || '未设置位置' }}
            </span>
            <span class="meta-item">
              <el-icon :size="14"><Calendar /></el-icon>
              {{ plant.plantDate || '未设置日期' }}
            </span>
          </div>
        </div>

        <!-- Card footer: status -->
        <div class="card-footer">
          <el-tag
            :type="statusTagType(plant.status?.itemCode)"
            effect="plain"
            size="small"
          >
            <el-icon :size="12" style="margin-right: 4px">
              <component :is="statusIcon(plant.status?.itemCode)" />
            </el-icon>
            {{ plant.status?.itemName || '未知状态' }}
          </el-tag>
          <span v-if="plant.remark" class="card-remark">{{ plant.remark }}</span>
        </div>
      </div>
    </div>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="植物名称" prop="name">
          <el-input v-model="form.name" placeholder="给植物起个名字" />
        </el-form-item>
        <el-form-item label="品种">
          <el-select v-model="form.variety" placeholder="选择品种" value-key="id" style="width: 100%">
            <el-option v-for="v in varieties" :key="v.id" :label="v.name" :value="v" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="选择状态" value-key="id" style="width: 100%">
            <el-option v-for="s in statusOptions" :key="s.id" :label="s.itemName" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="种植日期">
          <el-date-picker v-model="form.plantDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="所在位置">
          <el-input v-model="form.location" placeholder="如：南阳台、客厅" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息..." />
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
.toolbar {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 20px; gap: 12px; flex-wrap: wrap;
}
.toolbar-left { display: flex; gap: 10px; flex-wrap: wrap; }

.state-box {
  display: flex; flex-direction: column; align-items: center;
  gap: 12px; padding: 100px 0; color: var(--color-muted);
}
.state-box.error { color: var(--color-danger); }

.plant-card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.plant-card {
  background: var(--color-bg);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  padding: 20px;
  cursor: pointer;
  transition: box-shadow 0.2s ease, transform 0.15s ease;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.plant-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

/* Card header */
.card-header {
  display: flex;
  align-items: center;
  gap: 14px;
}

.plant-avatar {
  width: 48px; height: 48px;
  border-radius: var(--radius-md);
  background: var(--color-primary-light);
  display: flex;
  align-items: center; justify-content: center;
  font-size: 24px; line-height: 1; flex-shrink: 0;
}

.card-header-info {
  flex: 1;
  min-width: 0;
}

.plant-name {
  font-size: 16px; font-weight: 700;
  color: var(--color-ink);
  letter-spacing: -0.01em;
  margin: 0 0 2px;
}

.plant-variety {
  display: flex; align-items: center; gap: 4px;
  font-size: 13px; color: var(--color-muted);
}

.card-header-actions {
  display: flex; flex-shrink: 0;
}

/* Card meta */
.card-meta {
  border-top: 1px solid var(--color-border-light);
  border-bottom: 1px solid var(--color-border-light);
  padding: 10px 0;
}

.meta-row {
  display: flex; gap: 18px; flex-wrap: wrap;
}

.meta-item {
  display: flex; align-items: center; gap: 5px;
  font-size: 13px; color: var(--color-ink-soft);
}

/* Card footer */
.card-footer {
  display: flex; align-items: center; gap: 10px;
}

.card-remark {
  font-size: 12px; color: var(--color-muted);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
  flex: 1;
}
</style>
