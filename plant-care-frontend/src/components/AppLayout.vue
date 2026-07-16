<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const isCollapsed = ref(false)

const navItems = [
  { path: '/dashboard', title: '首页概览', icon: 'HomeFilled' },
  { path: '/plants', title: '我的植物', icon: 'Sunny' },
  { path: '/varieties', title: '品种管理', icon: 'Collection' },
  { path: '/care-logs', title: '养护记录', icon: 'Edit' },
  { path: '/reminders', title: '养护提醒', icon: 'Bell' },
]

const currentTitle = computed(() => {
  const matched = route.matched.filter(r => r.meta?.title)
  return matched.length ? matched[matched.length - 1].meta.title : ''
})

function navigate(path) {
  router.push(path)
}
</script>

<template>
  <div class="app-shell" :class="{ collapsed: isCollapsed }">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-brand" @click="router.push('/')">
        <span class="brand-icon">🪴</span>
        <transition name="fade">
          <span v-show="!isCollapsed" class="brand-text">阳台植物养护</span>
        </transition>
      </div>

      <nav class="sidebar-nav">
        <button
          v-for="item in navItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path || (item.path !== '/dashboard' && route.path.startsWith(item.path)) }"
          :title="item.title"
          @click="navigate(item.path)"
        >
          <el-icon class="nav-icon" :size="20">
            <component :is="item.icon" />
          </el-icon>
          <span v-show="!isCollapsed" class="nav-label">{{ item.title }}</span>
        </button>
      </nav>

      <div class="sidebar-footer">
        <button class="collapse-btn" @click="isCollapsed = !isCollapsed" :title="isCollapsed ? '展开菜单' : '收起菜单'">
          <el-icon :size="18">
            <DArrowLeft v-if="!isCollapsed" />
            <DArrowRight v-else />
          </el-icon>
        </button>
      </div>
    </aside>

    <!-- Main -->
    <div class="main-area">
      <header class="top-bar">
        <h1 class="page-title">{{ currentTitle }}</h1>
        <div class="top-bar-right">
          <button class="home-link" @click="router.push('/')" title="回到首页">🪴</button>
        </div>
      </header>
      <main class="content">
        <div class="content-inner">
          <slot />
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-page);
}

/* ---------- Sidebar ---------- */
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: var(--color-surface);
  border-right: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  z-index: 100;
  transition: width 0.2s ease;
  overflow: hidden;
}

.collapsed .sidebar {
  width: 64px;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
  cursor: pointer;
  user-select: none;
  flex-shrink: 0;
}

.brand-icon {
  font-size: 28px;
  flex-shrink: 0;
  line-height: 1;
}

.brand-text {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-ink);
  white-space: nowrap;
  letter-spacing: -0.01em;
}

/* Nav */
.sidebar-nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 8px 10px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 11px 12px;
  border: none;
  border-radius: var(--radius-md);
  background: transparent;
  color: var(--color-ink-soft);
  font-family: var(--font-sans);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
  text-align: left;
  white-space: nowrap;
}

.nav-item:hover {
  background: var(--color-surface-hover);
  color: var(--color-ink);
}

.nav-item.active {
  background: var(--color-primary-light);
  color: var(--color-primary);
}

.nav-icon {
  flex-shrink: 0;
}

.nav-label {
  overflow: hidden;
}

/* Sidebar footer */
.sidebar-footer {
  padding: 12px 10px;
  border-top: 1px solid var(--color-border-light);
  flex-shrink: 0;
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: 8px;
  border: none;
  border-radius: var(--radius-md);
  background: transparent;
  color: var(--color-muted);
  cursor: pointer;
  transition: all 0.15s ease;
}

.collapse-btn:hover {
  background: var(--color-surface-hover);
  color: var(--color-ink);
}

/* ---------- Main Area ---------- */
.main-area {
  flex: 1;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  min-width: 0;
  transition: margin-left 0.2s ease;
}

.collapsed .main-area {
  margin-left: 64px;
}

/* Top bar */
.top-bar {
  position: sticky;
  top: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 40px;
  background: oklch(1.000 0.000 0 / 0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border-light);
}

.page-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-ink);
  letter-spacing: -0.02em;
}

.home-link {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: var(--radius-md);
  background: var(--color-surface);
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s;
}

.home-link:hover {
  background: var(--color-surface-hover);
}

/* Content — centered, fills available space */
.content {
  flex: 1;
  padding: 32px 40px 48px;
  display: flex;
  justify-content: center;
}

.content-inner {
  width: 100%;
  max-width: 1100px;
}

/* Transitions */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* Responsive */
@media (max-width: 768px) {
  .sidebar {
    width: 64px;
  }
  .sidebar .brand-text,
  .sidebar .nav-label {
    display: none;
  }
  .main-area {
    margin-left: 64px;
  }
  .top-bar {
    padding: 14px 20px;
  }
  .content {
    padding: 20px 20px 40px;
  }
  .page-title {
    font-size: 17px;
  }
}
</style>
