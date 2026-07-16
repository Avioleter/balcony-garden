<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchDashboardData, completeReminder } from '../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(true)
const error = ref(null)
const plants = ref([])
const reminders = ref([])
const recentLogs = ref([])

const stats = computed(() => {
  const total = plants.value.length
  const healthy = plants.value.filter(p => p.status?.itemCode === 'HEALTHY').length
  const blooming = plants.value.filter(p => p.status?.itemCode === 'BLOOMING').length
  const pending = reminders.value.filter(r => !r.isCompleted).length
  return { total, healthy, blooming, pending }
})

const quickActions = [
  { label: '新增植物', icon: 'Plus', link: '/plants', color: 'green' },
  { label: '记录养护', icon: 'Edit', link: '/care-logs', color: 'accent' },
  { label: '新建提醒', icon: 'Bell', link: '/reminders', color: 'warn' },
]

function formatDate(dateStr) {
  if (!dateStr) return ''
  const [y, m, d] = dateStr.split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

async function loadData() {
  loading.value = true
  error.value = null
  try {
    const data = await fetchDashboardData()
    plants.value = data.plants
    reminders.value = data.reminders
    recentLogs.value = data.recentLogs
  } catch {
    error.value = '无法加载数据，请确认后端服务已启动'
  } finally {
    loading.value = false
  }
}

async function handleComplete(reminder) {
  try {
    await completeReminder(reminder.id)
    ElMessage.success('已完成')
    await loadData()
  } catch { ElMessage.error('操作失败') }
}

onMounted(loadData)
</script>

<template>
  <div class="dashboard">
    <div v-if="loading" class="state-box">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="state-box error">
      <el-icon :size="36"><WarningFilled /></el-icon>
      <p>{{ error }}</p>
      <el-button type="primary" @click="loadData">重新加载</el-button>
    </div>

    <template v-else>
      <!-- Welcome banner -->
      <section class="welcome-banner">
        <div class="welcome-text">
          <h1>早上好 ☀️</h1>
          <p>今天有 <strong>{{ stats.pending }}</strong> 条待办提醒，{{ stats.healthy }} 株植物状态良好</p>
        </div>
        <div class="welcome-illustration">
          <span class="illustration-plant">🪴</span>
          <span class="illustration-plant">🌿</span>
          <span class="illustration-plant">🌸</span>
        </div>
      </section>

      <!-- Quick actions + stats -->
      <div class="top-row">
        <section class="quick-actions">
          <button
            v-for="act in quickActions" :key="act.label"
            class="quick-btn" :class="act.color"
            @click="router.push(act.link)"
          >
            <el-icon :size="18"><component :is="act.icon" /></el-icon>
            <span>{{ act.label }}</span>
          </button>
        </section>

        <div class="mini-stats">
          <div class="mini-stat">
            <span class="mini-num green">{{ stats.total }}</span>
            <span class="mini-label">全部植物</span>
          </div>
          <div class="mini-stat">
            <span class="mini-num accent">{{ stats.blooming }}</span>
            <span class="mini-label">正在开花</span>
          </div>
          <div class="mini-stat">
            <span class="mini-num warn">{{ stats.pending }}</span>
            <span class="mini-label">待办提醒</span>
          </div>
        </div>
      </div>

      <!-- Two panels -->
      <div class="dash-grid">
        <section class="dash-panel reminders-panel">
          <div class="panel-header">
            <h2>🔔 待办提醒</h2>
            <el-button text type="primary" size="small" @click="router.push('/reminders')">查看全部</el-button>
          </div>

          <div v-if="reminders.filter(r => !r.isCompleted).length === 0" class="empty-hint">
            <p>暂无待办，一切井井有条 🎉</p>
          </div>

          <div v-else class="reminder-list">
            <div
              v-for="r in reminders.filter(r => !r.isCompleted).slice(0, 5)" :key="r.id"
              class="reminder-row"
            >
              <div class="reminder-info">
                <span class="reminder-plant">{{ r.plant?.name }}</span>
                <span class="reminder-type">{{ r.reminderType?.itemName }}</span>
                <span class="reminder-date">{{ formatDate(r.nextDate) }}</span>
              </div>
              <el-button size="small" type="primary" plain @click="handleComplete(r)">完成</el-button>
            </div>
          </div>
        </section>

        <section class="dash-panel logs-panel">
          <div class="panel-header">
            <h2>📝 最近养护</h2>
            <el-button text type="primary" size="small" @click="router.push('/care-logs')">查看全部</el-button>
          </div>

          <div v-if="recentLogs.length === 0" class="empty-hint">
            <p>还没有养护记录</p>
          </div>

          <div v-else class="log-list">
            <div v-for="log in recentLogs" :key="log.id" class="log-row">
              <span class="log-type-tag" :class="log.careType?.itemCode?.toLowerCase()">{{ log.careType?.itemName || '养护' }}</span>
              <span class="log-plant">{{ log.plant?.name }}</span>
              <span class="log-time">{{ formatDateTime(log.careDate) }}</span>
            </div>
          </div>
        </section>
      </div>
    </template>
  </div>
</template>

<style scoped>
.state-box {
  display: flex; flex-direction: column; align-items: center;
  gap: 12px; padding: 100px 0; color: var(--color-muted);
}
.state-box.error p { color: var(--color-danger); }

/* ===== Welcome Banner ===== */
.welcome-banner {
  display: flex; align-items: center; justify-content: space-between;
  padding: 28px 32px; margin-bottom: 24px;
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); gap: 20px;
}
.welcome-text h1 { font-size: 22px; font-weight: 700; color: var(--color-ink); margin-bottom: 6px; letter-spacing: -0.02em; }
.welcome-text p { font-size: 14px; color: var(--color-muted); }
.welcome-text strong { color: var(--color-primary); }
.welcome-illustration { display: flex; gap: 4px; font-size: 28px; flex-shrink: 0; }
.illustration-plant {
  display: inline-block;
  animation: plant-bounce 2s ease-in-out infinite;
}
.illustration-plant:nth-child(2) { animation-delay: 0.3s; }
.illustration-plant:nth-child(3) { animation-delay: 0.6s; }
@keyframes plant-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

/* ===== Top Row ===== */
.top-row {
  display: grid; grid-template-columns: 1fr auto; gap: 20px; margin-bottom: 24px;
}

/* Quick actions */
.quick-actions { display: flex; gap: 10px; flex-wrap: wrap; }
.quick-btn {
  display: flex; align-items: center; gap: 8px;
  padding: 14px 20px; border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg); background: var(--color-bg);
  font-family: var(--font-sans); font-size: 14px; font-weight: 500;
  color: var(--color-ink); cursor: pointer;
  transition: all 0.2s ease;
}
.quick-btn:hover { box-shadow: var(--shadow-md); transform: translateY(-1px); }
.quick-btn.green:hover { border-color: var(--color-primary); color: var(--color-primary); }
.quick-btn.accent:hover { border-color: var(--color-accent); color: var(--color-accent); }
.quick-btn.warn:hover { border-color: var(--color-warning); color: var(--color-warning); }

/* Mini stats */
.mini-stats { display: flex; gap: 0; border: 1px solid var(--color-border-light); border-radius: var(--radius-lg); overflow: hidden; }
.mini-stat {
  display: flex; flex-direction: column; align-items: center; gap: 2px;
  padding: 14px 22px; background: var(--color-bg);
}
.mini-stat + .mini-stat { border-left: 1px solid var(--color-border-light); }
.mini-num { font-size: 22px; font-weight: 700; letter-spacing: -0.03em; line-height: 1; }
.mini-num.green { color: var(--color-primary); }
.mini-num.accent { color: var(--color-accent); }
.mini-num.warn { color: var(--color-warning); }
.mini-label { font-size: 11px; color: var(--color-muted); white-space: nowrap; }

/* ===== Panels ===== */
.dash-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
@media (max-width: 768px) { .dash-grid { grid-template-columns: 1fr; } }
@media (max-width: 640px) {
  .top-row { grid-template-columns: 1fr; }
  .mini-stats { width: 100%; }
  .mini-stat { flex: 1; }
}

.dash-panel {
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg); overflow: hidden;
}
.panel-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 20px; border-bottom: 1px solid var(--color-border-light);
}
.panel-header h2 { font-size: 14px; font-weight: 600; color: var(--color-ink); }
.empty-hint { text-align: center; padding: 36px 20px; color: var(--color-muted); font-size: 14px; }

/* Reminder rows */
.reminder-list { padding: 4px 0; }
.reminder-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 20px; transition: background 0.15s;
}
.reminder-row:hover { background: var(--color-surface-hover); }
.reminder-row + .reminder-row { border-top: 1px solid var(--color-border-light); }
.reminder-info { display: flex; align-items: center; gap: 10px; flex: 1; min-width: 0; }
.reminder-plant { font-weight: 600; font-size: 14px; color: var(--color-ink); }
.reminder-type {
  font-size: 12px; color: var(--color-muted);
  background: var(--color-surface); padding: 1px 8px; border-radius: var(--radius-sm);
}
.reminder-date { font-size: 12px; color: var(--color-muted); margin-left: auto; margin-right: 8px; white-space: nowrap; }

/* Log rows */
.log-list { padding: 4px 0; }
.log-row {
  display: flex; align-items: center; gap: 12px;
  padding: 11px 20px; transition: background 0.15s;
}
.log-row:hover { background: var(--color-surface-hover); }
.log-row + .log-row { border-top: 1px solid var(--color-border-light); }
.log-type-tag {
  font-size: 12px; font-weight: 600; color: var(--color-primary);
  background: var(--color-primary-light); padding: 2px 10px;
  border-radius: var(--radius-sm); flex-shrink: 0;
}
.log-plant { font-size: 14px; font-weight: 500; color: var(--color-ink); flex: 1; }
.log-time { font-size: 12px; color: var(--color-muted); flex-shrink: 0; }

@media (prefers-reduced-motion: reduce) {
  .illustration-plant { animation: none; }
}
</style>
