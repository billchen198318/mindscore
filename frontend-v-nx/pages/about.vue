<script setup lang="ts">
definePageMeta({ middleware: ["auth"] });

const capabilities = [
  {
    icon: "bi-graph-up-arrow",
    title: "KPI 績效指標",
    description: "逐期記錄量測值，比較目標與實績，從趨勢圖找出落差開始擴大的月份。",
  },
  {
    icon: "bi-bullseye",
    title: "OKR 目標與關鍵成果",
    description: "為團隊目標設定關鍵成果，定期更新進度，確認哪些成果還需要支援。",
  },
  {
    icon: "bi-diagram-3",
    title: "BSC 平衡計分卡",
    description: "依權重彙整各項指標的分數，查看每項指標對策略目標的影響。",
  },
];
</script>

<template>
  <main class="about-page">
    <section class="hero-card">
      <div class="hero-glow hero-glow-one"></div>
      <div class="hero-glow hero-glow-two"></div>

      <div class="hero-content">
        <img class="brand-logo" src="/img/mindscore-logo.svg" alt="MindScore">
        <div>
          <span class="eyebrow">OPEN SOURCE · PERFORMANCE MANAGEMENT</span>
          <h1>從績效落差，<br />找到下一步行動。</h1>
          <p>
            MindScore 是可自行部署的開源績效管理系統。團隊可以一起檢視目標達成情形，為改善工作指定負責人與期限，並追蹤執行進度。
          </p>
          <div class="brand-tags" aria-label="MindScore 核心特色">
            <span><i class="bi bi-check-circle-fill"></i> 績效評分</span>
            <span><i class="bi bi-check-circle-fill"></i> 風險洞察</span>
            <span><i class="bi bi-check-circle-fill"></i> 行動追蹤</span>
          </div>
        </div>
      </div>
    </section>

    <section class="capability-section">
      <div class="section-heading">
        <div>
          <span class="eyebrow text-primary">CORE FEATURES</span>
          <h2>三種檢視績效的方式</h2>
        </div>

      </div>

      <div class="capability-grid">
        <article
          v-for="(item, index) in capabilities"
          :key="item.title"
          class="capability-card"
        >
          <div class="capability-number">0{{ index + 1 }}</div>
          <div class="capability-icon">
            <i class="bi" :class="item.icon"></i>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.description }}</p>
        </article>
      </div>
    </section>

    <section class="project-card">
      <div class="project-icon"><i class="bi bi-github"></i></div>
      <div>
        <span class="eyebrow text-primary">PROJECT</span>
        <h2>開源專案與聯絡方式</h2>
        <p class="mb-0 project-links">
          <a href="https://github.com/billchen198318/mindscore/">GitHub 原始碼</a>
          <a href="mailto:chen.xin.nien@gmail.com">chen.xin.nien@gmail.com</a>
        </p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.about-page {
  --ms-blue: #2563eb;
  --ms-mint: #20c997;
  --ms-ink: #172033;
  --ms-muted: #64748b;
  padding: 0.5rem 0 2.5rem;
  color: var(--ms-ink);
}

.hero-card {
  position: relative;
  min-height: 25rem;
  padding: clamp(2.25rem, 6vw, 5rem);
  overflow: hidden;
  border-radius: 1.5rem;
  color: #fff;
  background:
    linear-gradient(120deg, rgba(13, 34, 73, 0.98), rgba(24, 76, 137, 0.93)),
    radial-gradient(circle at top right, var(--ms-mint), transparent 45%);
  box-shadow: 0 1.5rem 3.5rem rgba(30, 64, 175, 0.2);
}

.hero-card::after {
  position: absolute;
  right: -3rem;
  bottom: -7rem;
  width: 24rem;
  height: 24rem;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 50%;
  content: "";
}

.hero-content {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: auto minmax(0, 48rem);
  align-items: start;
  gap: clamp(1.5rem, 4vw, 3rem);
}

.brand-logo {
  display: block;
  width: clamp(10rem, 18vw, 14rem);
  height: auto;
}

.eyebrow {
  display: inline-block;
  margin-bottom: 0.8rem;
  color: #8fe8d0;
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.17em;
}

.hero-card h1 {
  max-width: 46rem;
  margin-bottom: 1.25rem;
  font-size: clamp(2.25rem, 5vw, 4.25rem);
  font-weight: 800;
  line-height: 1.12;
  letter-spacing: -0.045em;
}

.hero-card p {
  max-width: 42rem;
  margin-bottom: 1.75rem;
  color: rgba(255, 255, 255, 0.78);
  font-size: 1.05rem;
  line-height: 1.85;
}

.brand-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.7rem;
}

.brand-tags span {
  padding: 0.55rem 0.9rem;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  font-size: 0.88rem;
}

.brand-tags i {
  margin-right: 0.35rem;
  color: #72dfc2;
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(4px);
}

.hero-glow-one {
  top: -8rem;
  right: 5%;
  width: 20rem;
  height: 20rem;
  background: rgba(32, 201, 151, 0.18);
}

.hero-glow-two {
  bottom: -9rem;
  left: 18%;
  width: 18rem;
  height: 18rem;
  background: rgba(59, 130, 246, 0.2);
}

.capability-section {
  padding: clamp(3rem, 6vw, 5rem) 0;
}

.section-heading {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(18rem, 0.85fr);
  align-items: end;
  gap: 2rem;
  margin-bottom: 2rem;
}

.section-heading h2,
.project-card h2 {
  margin: 0;
  font-size: clamp(1.65rem, 3vw, 2.4rem);
  font-weight: 750;
  line-height: 1.25;
  letter-spacing: -0.025em;
}

.section-heading p,
.project-card p,
.capability-card p {
  color: var(--ms-muted);
  line-height: 1.75;
}

.capability-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1rem;
}

.capability-card {
  position: relative;
  min-height: 15rem;
  padding: 1.75rem;
  overflow: hidden;
  border: 1px solid #e2e8f0;
  border-radius: 1.15rem;
  background: #fff;
  box-shadow: 0 0.75rem 2rem rgba(15, 23, 42, 0.055);
  transition: transform 180ms ease, box-shadow 180ms ease, border-color 180ms ease;
}

.capability-card:hover {
  transform: translateY(-4px);
  border-color: rgba(37, 99, 235, 0.35);
  box-shadow: 0 1.25rem 2.5rem rgba(37, 99, 235, 0.11);
}

.capability-number {
  position: absolute;
  top: 1.2rem;
  right: 1.4rem;
  color: #e2e8f0;
  font-size: 2.4rem;
  font-weight: 800;
}

.capability-icon,
.project-icon {
  display: grid;
  width: 3rem;
  height: 3rem;
  margin-bottom: 1.4rem;
  place-items: center;
  border-radius: 0.85rem;
  color: var(--ms-blue);
  background: linear-gradient(135deg, #eaf2ff, #e7fff8);
  font-size: 1.35rem;
}

.capability-card h3 {
  margin-bottom: 0.7rem;
  font-size: 1.15rem;
  font-weight: 750;
}

.capability-card p {
  margin: 0;
  font-size: 0.94rem;
}

.project-card {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 1.4rem;
  align-items: start;
  padding: clamp(1.75rem, 4vw, 3rem);
  border: 1px solid #dbeafe;
  border-radius: 1.25rem;
  background: linear-gradient(135deg, #f8fbff, #f0fdfa);
}

.project-icon {
  width: 3.5rem;
  height: 3.5rem;
  margin: 0;
  color: #fff;
  background: linear-gradient(135deg, var(--ms-blue), var(--ms-mint));
}

.project-card h2 {
  margin-bottom: 0.75rem;
}

.project-links {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem 1.5rem;
  overflow-wrap: anywhere;
}

@media (max-width: 991.98px) {
  .hero-content,
  .section-heading,
  .capability-grid {
    grid-template-columns: 1fr;
  }

  .hero-card {
    min-height: auto;
    border-radius: 1.1rem;
  }

  .brand-logo {
    width: 11rem;
  }

  .section-heading {
    gap: 0.75rem;
  }

  .project-card {
    grid-template-columns: 1fr;
  }
}
</style>
