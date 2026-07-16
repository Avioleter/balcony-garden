<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchPlants, fetchReminders } from '../api'

const router = useRouter()
const stats = ref({ total: 0, pending: 0 })
const visible = ref(false)
const mouseX = ref(0)
const mouseY = ref(0)

function onMouseMove(e) {
  mouseX.value = (e.clientX / window.innerWidth - 0.5) * 20
  mouseY.value = (e.clientY / window.innerHeight - 0.5) * 20
}

onMounted(async () => {
  window.addEventListener('mousemove', onMouseMove)
  try {
    const [plantsRes, remindersRes] = await Promise.all([
      fetchPlants(), fetchReminders(),
    ])
    stats.value.total = plantsRes.data.length
    stats.value.pending = remindersRes.data.filter(r => !r.isCompleted).length
  } catch { /* */ }
  setTimeout(() => { visible.value = true }, 100)
})

onUnmounted(() => window.removeEventListener('mousemove', onMouseMove))
</script>

<template>
  <div class="landing" :class="{ visible }">
    <!-- Background layer -->
    <div class="bg-layer">
      <div class="bg-orb orb-1" :style="{ transform: `translate(${mouseX * 0.4}px, ${mouseY * 0.4}px)` }"></div>
      <div class="bg-orb orb-2" :style="{ transform: `translate(${mouseX * -0.3}px, ${mouseY * -0.3}px)` }"></div>
      <div class="bg-orb orb-3" :style="{ transform: `translate(${mouseX * 0.2}px, ${mouseY * -0.25}px)` }"></div>
      <div class="bg-orb orb-4"></div>
      <div class="bg-leaf leaf-1">🌿</div>
      <div class="bg-leaf leaf-2">🪴</div>
      <div class="bg-leaf leaf-3">🌸</div>
      <div class="bg-leaf leaf-4">🍃</div>
      <div class="bg-dot-grid"></div>
    </div>

    <!-- Hero -->
    <section class="hero">
      <div class="hero-badge">
        <span class="badge-dot"></span>阳台植物养护日志
      </div>
      <h1 class="hero-title">
        用心记录<br />每一株植物的<span class="hero-accent">成长</span>
      </h1>
      <p class="hero-desc">
        从浇水到施肥，从健康到开花。<br />一本轻量的园艺手账，让你的阳台四季常青。
      </p>
      <div class="hero-actions">
        <button class="cta-btn" @click="router.push('/dashboard')">
          开始使用
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M3 8h10M9 4l4 4-4 4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <button class="cta-btn secondary" @click="router.push('/plants')">查看植物</button>
      </div>
    </section>

    <!-- Stats -->
    <section class="stats-row">
      <div class="stat-item" v-motion :initial="{ opacity: 0, y: 20 }" :visible="{ opacity: 1, y: 0 }">
        <span class="stat-num">{{ stats.total }}</span>
        <span class="stat-text">株植物在养</span>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <span class="stat-num">{{ stats.pending }}</span>
        <span class="stat-text">条待办提醒</span>
      </div>
    </section>

    <!-- Features 2×2 -->
    <section class="features">
      <div
        v-for="(feat, i) in features"
        :key="feat.title"
        class="feature-card"
        :style="{ transitionDelay: `${0.08 * i}s` }"
        @click="router.push(feat.link)"
      >
        <div class="feature-icon-box">
          <span class="feature-emoji">{{ feat.emoji }}</span>
        </div>
        <div class="feature-body">
          <h3>{{ feat.title }}</h3>
          <p>{{ feat.desc }}</p>
        </div>
        <div class="feature-arrow">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
            <path d="M6 4l4 4-4 4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
      </div>
    </section>

    <footer class="landing-footer">
      <span>🪴 阳台植物养护日志 · 让每一株植物都被温柔对待</span>
    </footer>
  </div>
</template>

<script>
export const features = [
  { emoji: '🌿', title: '我的植物', desc: '记录每一株的状态、品种和位置，一目了然。', link: '/plants' },
  { emoji: '📝', title: '养护记录', desc: '浇水、施肥、修剪，每次养护随手记录。', link: '/care-logs' },
  { emoji: '🔔', title: '养护提醒', desc: '设置提醒日期，到时间就告诉你该做什么。', link: '/reminders' },
  { emoji: '📋', title: '品种管理', desc: '建立品种库，不同植物不同养护参数。', link: '/varieties' },
]
</script>

<style scoped>
.landing {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 24px;
  position: relative;
  overflow: hidden;
  opacity: 0;
  transform: translateY(12px);
  transition: opacity 0.6s ease, transform 0.6s ease;
  background: linear-gradient(175deg, oklch(0.992 0.004 150) 0%, oklch(0.970 0.010 155) 40%, oklch(0.980 0.006 150) 100%);
}

.landing.visible { opacity: 1; transform: translateY(0); }

/* ===== Background Layer ===== */
.bg-layer {
  position: absolute; inset: 0; pointer-events: none; z-index: 0; overflow: hidden;
}

/* Orbs */
.bg-orb {
  position: absolute; border-radius: 50%; filter: blur(80px);
  transition: transform 0.3s ease-out;
}
.orb-1 {
  width: 450px; height: 450px; background: oklch(0.62 0.15 145); opacity: 0.18;
  top: -100px; right: -120px; animation: orb-breathe 8s ease-in-out infinite;
}
.orb-2 {
  width: 350px; height: 350px; background: oklch(0.68 0.12 160); opacity: 0.15;
  bottom: 5%; left: -100px; animation: orb-breathe 10s ease-in-out infinite reverse;
}
.orb-3 {
  width: 280px; height: 280px; background: oklch(0.60 0.12 55); opacity: 0.13;
  top: 45%; right: 15%; animation: orb-breathe 12s ease-in-out infinite 2s;
}
.orb-4 {
  width: 220px; height: 220px; background: oklch(0.55 0.15 145); opacity: 0.10;
  top: 20%; left: 25%; animation: orb-breathe 9s ease-in-out infinite 4s;
}

@keyframes orb-breathe {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.12); }
}

/* Floating leaves */
.bg-leaf {
  position: absolute; opacity: 0.12; animation: leaf-drift 18s ease-in-out infinite;
}
.leaf-1 { top: 12%; left: 6%; font-size: 56px; animation-delay: 0s; }
.leaf-2 { top: 55%; right: 8%; font-size: 48px; animation-delay: -4s; }
.leaf-3 { bottom: 15%; left: 12%; font-size: 52px; animation-delay: -8s; }
.leaf-4 { top: 30%; right: 20%; font-size: 42px; animation-delay: -12s; }

@keyframes leaf-drift {
  0%, 100% { transform: translate(0, 0) rotate(0deg); opacity: 0.10; }
  25% { transform: translate(15px, -25px) rotate(8deg); opacity: 0.16; }
  50% { transform: translate(-10px, -15px) rotate(-4deg); opacity: 0.12; }
  75% { transform: translate(-20px, -35px) rotate(12deg); opacity: 0.18; }
}

/* Dot grid pattern */
.bg-dot-grid {
  position: absolute; inset: 0;
  background-image: radial-gradient(circle, oklch(0.55 0.15 145 / 0.10) 1px, transparent 1px);
  background-size: 32px 32px;
}

/* ===== Hero ===== */
.hero {
  display: flex; flex-direction: column; align-items: center; text-align: center;
  padding: 100px 0 60px; max-width: 640px; position: relative; z-index: 1;
}
.hero-badge {
  display: inline-flex; align-items: center; gap: 8px;
  font-size: 13px; font-weight: 500; color: var(--color-primary);
  background: var(--color-primary-light); padding: 6px 16px;
  border-radius: 999px; margin-bottom: 28px; letter-spacing: 0.01em;
}
.badge-dot { width: 6px; height: 6px; border-radius: 50%; background: var(--color-primary); animation: pulse-dot 2s ease-in-out infinite; }
@keyframes pulse-dot { 0%, 100% { opacity: 1; } 50% { opacity: 0.3; } }

.hero-title {
  font-size: clamp(2.5rem, 5vw, 3.75rem); font-weight: 700;
  color: var(--color-ink); line-height: 1.15; letter-spacing: -0.03em; margin-bottom: 20px;
}
.hero-accent {
  color: var(--color-primary);
  background: linear-gradient(135deg, var(--color-primary), oklch(0.50 0.18 155));
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  background-clip: text;
}
.hero-desc {
  font-size: 1.0625rem; color: var(--color-muted); line-height: 1.7; margin-bottom: 36px;
}
.hero-actions { display: flex; gap: 12px; flex-wrap: wrap; justify-content: center; }
.cta-btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 13px 30px; border: none; border-radius: 999px;
  font-family: var(--font-sans); font-size: 15px; font-weight: 600;
  cursor: pointer; transition: all 0.25s ease;
  background: var(--color-ink); color: #fff;
}
.cta-btn:hover { transform: translateY(-2px); box-shadow: 0 12px 32px rgba(0, 0, 0, 0.18); }
.cta-btn.secondary {
  background: var(--color-bg); color: var(--color-ink); border: 1px solid var(--color-border);
}
.cta-btn.secondary:hover { background: var(--color-surface-hover); box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06); }

/* ===== Stats ===== */
.stats-row {
  display: flex; align-items: center; gap: 40px; padding: 36px 56px;
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); margin-bottom: 60px;
  position: relative; z-index: 1; box-shadow: var(--shadow-sm);
  backdrop-filter: blur(8px);
}
.stat-item { display: flex; flex-direction: column; align-items: center; gap: 4px; }
.stat-num { font-size: 2.5rem; font-weight: 700; color: var(--color-ink); letter-spacing: -0.04em; line-height: 1; }
.stat-text { font-size: 13px; color: var(--color-muted); }
.stat-divider { width: 1px; height: 40px; background: var(--color-border-light); }

/* ===== Features ===== */
.features {
  display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px;
  width: 100%; max-width: 700px; margin-bottom: 80px;
  position: relative; z-index: 1;
}
.feature-card {
  display: flex; align-items: center; gap: 16px;
  padding: 24px 24px 24px 20px;
  background: var(--color-bg); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  opacity: 0; transform: translateY(16px);
  position: relative; overflow: hidden;
}
.feature-card::before {
  content: ''; position: absolute; inset: 0;
  background: linear-gradient(135deg, var(--color-primary-light), transparent);
  opacity: 0; transition: opacity 0.3s ease;
}
.feature-card:hover::before { opacity: 1; }
.landing.visible .feature-card { opacity: 1; transform: translateY(0); }
.feature-card:hover {
  box-shadow: var(--shadow-md); transform: translateY(-3px);
  border-color: var(--color-primary-light);
}
.feature-icon-box {
  width: 52px; height: 52px; border-radius: var(--radius-lg);
  background: var(--color-primary-soft);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; transition: transform 0.3s ease;
}
.feature-card:hover .feature-icon-box { transform: scale(1.1); }
.feature-emoji { font-size: 26px; line-height: 1; }
.feature-body { flex: 1; min-width: 0; }
.feature-body h3 { font-size: 15px; font-weight: 600; color: var(--color-ink); margin-bottom: 3px; }
.feature-body p { font-size: 13px; color: var(--color-muted); line-height: 1.5; }
.feature-arrow {
  color: var(--color-muted); opacity: 0; transform: translateX(-8px);
  transition: all 0.3s ease; flex-shrink: 0;
}
.feature-card:hover .feature-arrow { opacity: 1; transform: translateX(0); color: var(--color-primary); }

/* ===== Footer ===== */
.landing-footer { padding: 32px 0; font-size: 13px; color: var(--color-muted); position: relative; z-index: 1; }

@media (prefers-reduced-motion: reduce) {
  .landing, .landing.visible .feature-card { opacity: 1; transform: none; transition: none; }
  .bg-orb, .bg-leaf, .badge-dot { animation: none; }
}
@media (max-width: 640px) {
  .hero { padding: 60px 0 40px; }
  .hero-title { font-size: 2rem; }
  .stats-row { padding: 24px 28px; gap: 24px; }
  .features { grid-template-columns: 1fr; max-width: 400px; }
}
</style>
