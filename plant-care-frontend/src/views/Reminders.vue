<script setup>
import { ref, computed, onMounted } from 'vue'
import { fetchReminders, createReminder, completeReminder, deleteReminder, fetchPlants, fetchDictItems } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const error = ref(null)
const reminders = ref([])
const plants = ref([])
const careTypeOptions = ref([])
const showCompleted = ref(false)
const plantFilter = ref(null)

const dialogVisible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = ref({ plant: null, reminderType: null, nextDate: '', remark: '' })

function formatDate(dateStr) {
  if (!dateStr) return ''
  const [y, m, d] = dateStr.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

const filteredReminders = computed(() => {
  let list = reminders.value
  if (!showCompleted.value) list = list.filter(r => !r.isCompleted)
  if (plantFilter.value) list = list.filter(r => r.plant?.id === plantFilter.value)
  return list
})

const pendingCount = computed(() => reminders.value.filter(r => !r.isCompleted).length)
const completedCount = computed(() => reminders.value.filter(r => r.isCompleted).length)

async function load() {
  loading.value = true
  error.value = null
  try {
    // Always fetch all reminders so counts stay accurate regardless of tab
    const res = await fetchReminders(plantFilter.value || undefined, true)
    reminders.value = res.data
  } catch { error.value = '加载失败' } finally { loading.value = false }
}

async function loadOptions() {
  try {
    const [pRes, tRes] = await Promise.all([fetchPlants(), fetchDictItems('CARE_TYPE')])
    plants.value = pRes.data
    careTypeOptions.value = tRes.data
  } catch { /* ignore */ }
}

function openCreate() {
  form.value = { plant: null, reminderType: null, nextDate: '', remark: '' }
  dialogVisible.value = true
}

async function handleComplete(reminder) {
  try {
    await completeReminder(reminder.id)
    ElMessage.success('已完成')
    await load()
  } catch { ElMessage.error('操作失败') }
}

async function handleDelete(reminder) {
  try {
    await ElMessageBox.confirm('确定删除这条提醒吗？', '确认删除', {
      type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消',
    })
    await deleteReminder(reminder.id)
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
  if (!form.value.reminderType) { ElMessage.warning('请选择提醒类型'); return }
  if (!form.value.nextDate) { ElMessage.warning('请选择提醒日期'); return }
  submitting.value = true
  try {
    const payload = {
      plant: { id: extractId(form.value.plant) },
      reminderType: { id: extractId(form.value.reminderType) },
      nextDate: form.value.nextDate,
      remark: form.value.remark || null,
    }
    await createReminder(payload)
    ElMessage.success('提醒已创建')
    dialogVisible.value = false
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message || '创建失败'
    ElMessage.error(typeof msg === 'string' ? msg : '创建失败，请检查数据')
  } finally {
    submitting.value = false
  }
}

onMounted(() => { load(); loadOptions() })
</script>

<template>
  <div class="reminders-page">
    <div class="summary-bar">
      <div class="summary-item pending">
        <span class="summary-count">{{ pendingCount }}</span>
        <span class="summary-label">待完成</span>
      </div>
      <div class="summary-item done">
        <span class="summary-count">{{ completedCount }}</span>
        <span class="summary-label">已完成</span>
      </div>
    </div>

    <div class="toolbar">
      <div class="toolbar-left">
        <el-radio-group v-model="showCompleted" size="small" @change="load">
          <el-radio-button :value="false">待完成</el-radio-button>
          <el-radio-button :value="true">全部</el-radio-button>
        </el-radio-group>
        <el-select v-model="plantFilter" placeholder="按植物筛选" clearable style="width: 180px" @change="load">
          <el-option v-for="p in plants" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建提醒</el-button>
    </div>

    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
    </div>
    <div v-else-if="error" class="state-box error">
      <p>{{ error }}</p><el-button @click="load">重试</el-button>
    </div>
    <div v-else-if="filteredReminders.length === 0" class="state-box">
      <el-icon :size="40"><Bell /></el-icon>
      <p>{{ showCompleted ? '暂无提醒' : '暂无待办提醒 🎉' }}</p>
      <el-button v-if="!showCompleted" type="primary" @click="openCreate">创建提醒</el-button>
    </div>

    <div v-else class="reminder-cards">
      <div
        v-for="r in filteredReminders" :key="r.id"
        class="reminder-card"
        :class="{ completed: r.isCompleted }"
      >
        <div class="reminder-card-left">
          <div class="reminder-plant-avatar">
            <el-icon :size="18"><Bell /></el-icon>
          </div>
          <div class="reminder-card-info">
            <div class="reminder-card-top">
              <span class="reminder-plant-name">{{ r.plant?.name || '未知植物' }}</span>
              <span class="reminder-type-tag">{{ r.reminderType?.itemName }}</span>
            </div>
            <div class="reminder-card-bottom">
              <span class="reminder-date">
                <el-icon :size="14"><Calendar /></el-icon>
                {{ formatDate(r.nextDate) }}
              </span>
              <span v-if="r.remark" class="reminder-remark">{{ r.remark }}</span>
            </div>
          </div>
        </div>
        <div class="reminder-card-actions">
          <el-tag v-if="r.isCompleted" type="success" effect="plain" size="small">已完成</el-tag>
          <el-button v-else type="primary" size="small" @click="handleComplete(r)">标记完成</el-button>
          <el-button text type="danger" size="small" :icon="Delete" @click="handleDelete(r)" />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="新建提醒" width="460px" destroy-on-close>
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="植物" required>
          <el-select v-model="form.plant" placeholder="选择植物" value-key="id" style="width: 100%">
            <el-option v-for="p in plants" :key="p.id" :label="p.name" :value="p" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒类型" required>
          <el-select v-model="form.reminderType" placeholder="选择类型" value-key="id" style="width: 100%">
            <el-option v-for="t in careTypeOptions" :key="t.id" :label="t.itemName" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒日期" required>
          <el-date-picker v-model="form.nextDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="如：距上次浇水已3天" maxlength="255" show-word-limit />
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
.summary-bar { display: flex; gap: 16px; margin-bottom: 20px; }
.summary-item {
  display: flex; align-items: center; gap: 10px;
  padding: 14px 20px; border-radius: var(--radius-lg);
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  min-width: 130px;
}
.summary-count { font-size: 28px; font-weight: 700; letter-spacing: -0.03em; line-height: 1; }
.summary-item.pending .summary-count { color: var(--color-warning); }
.summary-item.done .summary-count { color: var(--color-success); }
.summary-label { font-size: 13px; color: var(--color-muted); }

.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.toolbar-left { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }

.state-box { display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 80px 0; color: var(--color-muted); }
.state-box.error { color: var(--color-danger); }

.reminder-cards { display: flex; flex-direction: column; gap: 8px; }

.reminder-card {
  display: flex; align-items: center; justify-content: space-between;
  padding: 16px 20px; background: var(--color-bg);
  border: 1px solid var(--color-border-light); border-radius: var(--radius-lg);
  transition: box-shadow 0.15s; gap: 16px;
}
.reminder-card:hover { box-shadow: var(--shadow-sm); }
.reminder-card.completed { opacity: 0.6; }

.reminder-card-left { display: flex; align-items: center; gap: 14px; flex: 1; min-width: 0; }
.reminder-plant-avatar {
  width: 40px; height: 40px; border-radius: var(--radius-md);
  background: var(--color-warning-light); color: var(--color-warning);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.reminder-card.completed .reminder-plant-avatar {
  background: var(--color-success-light); color: var(--color-success);
}
.reminder-card-info { display: flex; flex-direction: column; gap: 4px; min-width: 0; }
.reminder-card-top { display: flex; align-items: center; gap: 8px; }
.reminder-plant-name { font-size: 15px; font-weight: 600; color: var(--color-ink); }
.reminder-type-tag {
  font-size: 11px; font-weight: 600; color: var(--color-primary);
  background: var(--color-primary-light); padding: 1px 8px; border-radius: var(--radius-sm);
}
.reminder-card-bottom { display: flex; align-items: center; gap: 12px; }
.reminder-date { display: flex; align-items: center; gap: 4px; font-size: 13px; color: var(--color-ink-soft); }
.reminder-remark { font-size: 12px; color: var(--color-muted); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.reminder-card-actions { display: flex; align-items: center; gap: 8px; flex-shrink: 0; }

@media (max-width: 640px) {
  .reminder-card { flex-direction: column; align-items: flex-start; }
  .reminder-card-actions { align-self: flex-end; }
}
</style>
