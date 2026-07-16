<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchPlant, updatePlant, deletePlant, fetchCareLogs, createCareLog, deleteCareLog, fetchDictItems, fetchVarieties } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const plantId = Number(route.params.id)

const plant = ref(null)
const logs = ref([])
const careTypeOptions = ref([])
const varieties = ref([])
const statusOptions = ref([])
const loading = ref(true)
const error = ref(null)

// --- Add care log ---
const showAddLog = ref(false)
const logForm = ref({ careType: null, careDate: '', detail: '' })
const submittingLog = ref(false)

// --- Edit plant dialog ---
const editVisible = ref(false)
const editForm = ref({ name: '', variety: null, status: null, plantDate: '', location: '', remark: '' })
const editFormRef = ref(null)
const submittingEdit = ref(false)
const editRules = { name: [{ required: true, message: '请输入植物名称', trigger: 'blur' }] }

function statusTagType(code) {
  const map = { HEALTHY: 'success', YELLOW: 'warning', WITHERED: 'danger', BLOOMING: '', DORMANT: 'info' }
  return map[code] || 'info'
}

async function load() {
  loading.value = true
  error.value = null
  try {
    const [plantRes, logsRes, typesRes, varietiesRes, statusRes] = await Promise.all([
      fetchPlant(plantId),
      fetchCareLogs(plantId),
      fetchDictItems('CARE_TYPE'),
      fetchVarieties(),
      fetchDictItems('PLANT_STATUS'),
    ])
    plant.value = plantRes.data
    logs.value = logsRes.data
    careTypeOptions.value = typesRes.data
    varieties.value = varietiesRes.data
    statusOptions.value = statusRes.data
  } catch {
    error.value = '植物不存在或加载失败'
  } finally {
    loading.value = false
  }
}

// --- Delete plant ---
async function handleDeletePlant() {
  try {
    await ElMessageBox.confirm('确定删除这株植物吗？关联数据将被级联删除。', '确认删除', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    await deletePlant(plantId)
    ElMessage.success('已删除')
    router.replace('/plants')
  } catch { /* cancelled */ }
}

// --- Edit plant ---
function openEdit() {
  editForm.value = {
    name: plant.value.name,
    variety: plant.value.variety,
    status: plant.value.status,
    plantDate: plant.value.plantDate || '',
    location: plant.value.location || '',
    remark: plant.value.remark || '',
  }
  editVisible.value = true
}

async function handleEdit() {
  if (!editFormRef.value) return
  try { await editFormRef.value.validate() } catch { return }
  submittingEdit.value = true
  try {
    const payload = {
      name: editForm.value.name,
      variety: editForm.value.variety ? { id: editForm.value.variety.id || editForm.value.variety } : null,
      status: editForm.value.status ? { id: editForm.value.status.id || editForm.value.status } : null,
      plantDate: editForm.value.plantDate || null,
      location: editForm.value.location || null,
      remark: editForm.value.remark || null,
    }
    await updatePlant(plantId, payload)
    ElMessage.success('已更新')
    editVisible.value = false
    await load()
  } catch {
    ElMessage.error('更新失败')
  } finally {
    submittingEdit.value = false
  }
}

// --- Add care log ---
function openAddLog() {
  const now = new Date()
  logForm.value = { careType: null, careDate: now.toISOString().slice(0, 16), detail: '' }
  showAddLog.value = true
}

async function handleAddLog() {
  if (!logForm.value.careType) { ElMessage.warning('请选择养护类型'); return }
  if (!logForm.value.careDate) { ElMessage.warning('请选择养护时间'); return }
  submittingLog.value = true
  try {
    await createCareLog({
      plant: { id: plantId },
      careType: { id: logForm.value.careType.id || logForm.value.careType },
      careDate: logForm.value.careDate,
      detail: logForm.value.detail || null,
    })
    ElMessage.success('养护记录已添加')
    showAddLog.value = false
    await load()
  } catch { ElMessage.error('添加失败') } finally { submittingLog.value = false }
}

async function handleDeleteLog(logId) {
  try {
    await ElMessageBox.confirm('确定删除这条养护记录吗？', '确认删除', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    await deleteCareLog(logId)
    ElMessage.success('已删除')
    await load()
  } catch { /* cancelled */ }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

function formatDate(dateStr) {
  if (!dateStr) return '—'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

onMounted(load)
</script>

<template>
  <div class="detail-page">
    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
    </div>

    <div v-else-if="error" class="state-box error">
      <p>{{ error }}</p>
      <el-button @click="router.push('/plants')">返回列表</el-button>
    </div>

    <template v-else-if="plant">
      <button class="back-btn" @click="router.push('/plants')">
        <el-icon :size="16"><ArrowLeft /></el-icon>
        返回植物列表
      </button>

      <!-- Plant hero -->
      <div class="plant-hero">
        <div class="plant-hero-avatar">{{ plant.name?.charAt(0) }}</div>
        <div class="plant-hero-info">
          <div class="plant-hero-header">
            <h1>{{ plant.name }}</h1>
            <el-tag :type="statusTagType(plant.status?.itemCode)" effect="plain">
              {{ plant.status?.itemName || '未知状态' }}
            </el-tag>
          </div>
          <div class="plant-hero-meta">
            <span class="meta-item">
              <el-icon :size="15"><Collection /></el-icon>
              {{ plant.variety?.name || '未知品种' }}
            </span>
            <span v-if="plant.location" class="meta-item">
              <el-icon :size="15"><Location /></el-icon>
              {{ plant.location }}
            </span>
            <span v-if="plant.plantDate" class="meta-item">
              <el-icon :size="15"><Calendar /></el-icon>
              种植于 {{ formatDate(plant.plantDate) }}
            </span>
          </div>
          <div v-if="plant.variety" class="plant-variety-info">
            <span v-if="plant.variety.waterCycle" class="variety-tag">
              💧 浇水：每 {{ plant.variety.waterCycle }} 天
            </span>
            <span v-if="plant.variety.fertilizerCycle" class="variety-tag">
              🌿 施肥：每 {{ plant.variety.fertilizerCycle }} 天
            </span>
          </div>
          <p v-if="plant.remark" class="plant-remark">{{ plant.remark }}</p>
        </div>
        <div class="plant-hero-actions">
          <el-button :icon="Edit" @click="openEdit">编辑植物</el-button>
          <el-button type="danger" :icon="Delete" plain @click="handleDeletePlant">删除</el-button>
        </div>
      </div>

      <!-- Care Logs -->
      <section class="logs-section">
        <div class="section-header">
          <h2>
            <el-icon :size="18"><Edit /></el-icon>
            养护记录
            <span class="count-badge">{{ logs.length }}</span>
          </h2>
          <el-button type="primary" :icon="Plus" @click="openAddLog">新增记录</el-button>
        </div>

        <div v-if="showAddLog" class="add-log-card">
          <div class="add-log-form">
            <el-select v-model="logForm.careType" placeholder="养护类型" value-key="id" style="width: 160px">
              <el-option v-for="t in careTypeOptions" :key="t.id" :label="t.itemName" :value="t" />
            </el-select>
            <el-date-picker v-model="logForm.careDate" type="datetime" placeholder="养护时间" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 200px" />
            <el-input v-model="logForm.detail" placeholder="详情（可选）" style="flex: 1; min-width: 160px" />
            <el-button type="primary" :loading="submittingLog" @click="handleAddLog">保存</el-button>
            <el-button @click="showAddLog = false">取消</el-button>
          </div>
        </div>

        <div v-if="logs.length === 0" class="empty-state">
          <p>📝 暂无养护记录</p>
          <span>点击上方按钮添加第一条记录</span>
        </div>

        <div v-else class="log-timeline">
          <div v-for="log in logs" :key="log.id" class="log-item">
            <div class="log-dot"></div>
            <div class="log-body">
              <div class="log-header">
                <span class="log-type">{{ log.careType?.itemName || '养护' }}</span>
                <span class="log-time">{{ formatDateTime(log.careDate) }}</span>
              </div>
              <p v-if="log.detail" class="log-detail">{{ log.detail }}</p>
              <button class="log-delete" @click="handleDeleteLog(log.id)">
                <el-icon :size="14"><Delete /></el-icon>
              </button>
            </div>
          </div>
        </div>
      </section>
    </template>

    <!-- Edit dialog -->
    <el-dialog v-model="editVisible" title="编辑植物" width="500px" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="植物名称" prop="name">
          <el-input v-model="editForm.name" placeholder="给植物起个名字" />
        </el-form-item>
        <el-form-item label="品种">
          <el-select v-model="editForm.variety" placeholder="选择品种" value-key="id" style="width: 100%">
            <el-option v-for="v in varieties" :key="v.id" :label="v.name" :value="v" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" placeholder="选择状态" value-key="id" style="width: 100%">
            <el-option v-for="s in statusOptions" :key="s.id" :label="s.itemName" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="种植日期">
          <el-date-picker v-model="editForm.plantDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="所在位置">
          <el-input v-model="editForm.location" placeholder="如：南阳台、客厅" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="editForm.remark" type="textarea" :rows="2" placeholder="备注信息..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingEdit" @click="handleEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail-page { /* fills content-inner */ }

.state-box {
  display: flex; flex-direction: column; align-items: center;
  gap: 12px; padding: 80px 0; color: var(--color-muted);
}
.state-box.error { color: var(--color-danger); }

.back-btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 0; margin-bottom: 20px; border: none; background: none;
  color: var(--color-muted); font-size: 13px; font-family: var(--font-sans);
  cursor: pointer; transition: color 0.15s;
}
.back-btn:hover { color: var(--color-primary); }

.plant-hero {
  display: flex; gap: 20px; padding: 24px;
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg); margin-bottom: 28px;
}

.plant-hero-avatar {
  width: 64px; height: 64px; border-radius: var(--radius-lg);
  background: var(--color-primary-light); color: var(--color-primary);
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 26px; flex-shrink: 0;
}

.plant-hero-info { flex: 1; min-width: 0; }
.plant-hero-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.plant-hero-header h1 { font-size: 22px; font-weight: 700; color: var(--color-ink); letter-spacing: -0.02em; }
.plant-hero-meta { display: flex; flex-wrap: wrap; gap: 14px; margin-bottom: 8px; }
.meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: var(--color-ink-soft); }
.plant-variety-info { display: flex; gap: 12px; margin-bottom: 8px; }
.variety-tag {
  font-size: 12px; color: var(--color-primary); background: var(--color-primary-light);
  padding: 2px 10px; border-radius: var(--radius-sm); font-weight: 500;
}
.plant-remark { font-size: 13px; color: var(--color-muted); font-style: italic; margin-top: 4px; }
.plant-hero-actions { display: flex; flex-direction: column; gap: 8px; flex-shrink: 0; }

@media (max-width: 640px) {
  .plant-hero { flex-direction: column; }
  .plant-hero-actions { flex-direction: row; }
}

.logs-section {
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg); overflow: hidden;
}
.section-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 20px; border-bottom: 1px solid var(--color-border-light);
}
.section-header h2 { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 600; color: var(--color-ink); }
.count-badge {
  font-size: 12px; font-weight: 500; color: var(--color-muted);
  background: var(--color-surface); padding: 1px 8px; border-radius: 999px;
}
.add-log-card { padding: 16px 20px; background: var(--color-primary-soft); border-bottom: 1px solid var(--color-border-light); }
.add-log-form { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.empty-state { display: flex; flex-direction: column; align-items: center; padding: 40px 20px; color: var(--color-muted); }
.empty-state p { font-size: 15px; color: var(--color-ink-soft); margin-bottom: 4px; }

.log-timeline { padding: 8px 0; }
.log-item { display: flex; padding: 0 20px; position: relative; }
.log-item:first-child .log-dot { margin-top: 20px; }
.log-dot {
  width: 10px; height: 10px; border-radius: 50%; background: var(--color-primary);
  border: 2px solid var(--color-bg); box-shadow: 0 0 0 2px var(--color-primary-light);
  flex-shrink: 0; margin-top: 18px; position: relative; z-index: 1;
}
.log-item:not(:last-child) .log-dot::after {
  content: ''; position: absolute; left: 3px; top: 12px;
  width: 2px; height: calc(100% + 8px); background: var(--color-border-light);
}
.log-body { flex: 1; padding: 12px 0 12px 16px; position: relative; }
.log-body:hover .log-delete { opacity: 1; }
.log-header { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; }
.log-type { font-size: 14px; font-weight: 600; color: var(--color-primary); }
.log-time { font-size: 12px; color: var(--color-muted); }
.log-detail { font-size: 13px; color: var(--color-ink-soft); line-height: 1.5; }
.log-delete {
  position: absolute; right: 0; top: 12px; opacity: 0;
  display: flex; align-items: center; justify-content: center;
  width: 28px; height: 28px; border: none; border-radius: var(--radius-sm);
  background: var(--color-danger-light); color: var(--color-danger);
  cursor: pointer; transition: opacity 0.15s;
}
</style>
