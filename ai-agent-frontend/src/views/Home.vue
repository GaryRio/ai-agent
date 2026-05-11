<template>
  <div class="home">
    <!-- 背景动画效果 -->
    <div class="background">
      <div class="particle" v-for="i in 20" :key="i"
           :style="{ left: Math.random() * 100 + '%', animationDelay: Math.random() * 20 + 's' }">
      </div>
    </div>

    <header class="header">
      <div class="logo">
        <div class="logo-icon">⚡</div>
        <h1>AI Agent</h1>
      </div>
      <p class="subtitle">下一代智能对话体验</p>
      <div class="stats">
        <div class="stat">
          <span class="stat-number">2</span>
          <span class="stat-label">AI助手</span>
        </div>
        <div class="stat">
          <span class="stat-number">∞</span>
          <span class="stat-label">可能性</span>
        </div>
      </div>
      <!-- <div class="test-link">
        <router-link to="/test-sse" class="test-btn">
          <span class="btn-icon">🧪</span>
          测试连接
        </router-link>
      </div> -->
    </header>

    <div class="app-grid">
      <div class="app-card love-card" @click="goToApp('/love-app')">
        <div class="card-background">
          <div class="bg-gradient"></div>
          <div class="bg-pattern"></div>
        </div>
        <div class="card-content">
          <div class="app-icon">
            <span class="icon-emoji">💕</span>
            <div class="icon-glow"></div>
          </div>
          <h2>AI 恋爱大师</h2>
          <p>专业的恋爱咨询助手，为您提供贴心的情感建议</p>
          <div class="card-features">
            <span class="feature-tag">情感咨询</span>
            <span class="feature-tag">关系建议</span>
          </div>
        </div>
        <div class="card-hover-effect"></div>
      </div>

      <div class="app-card manus-card" @click="goToApp('/manus-app')">
        <div class="card-background">
          <div class="bg-gradient"></div>
          <div class="bg-pattern"></div>
        </div>
        <div class="card-content">
          <div class="app-icon">
            <span class="icon-emoji">🤖</span>
            <div class="icon-glow"></div>
          </div>
          <h2>AI 超级智能体</h2>
          <p>强大的AI助手，帮您解决各种复杂问题</p>
          <div class="card-features">
            <span class="feature-tag">多步骤推理</span>
            <span class="feature-tag">智能分析</span>
          </div>
        </div>
        <div class="card-hover-effect"></div>
      </div>
    </div>

    <footer class="footer">
      <p>&copy; 2025 AI Agent. 构建更智能的未来。</p>
    </footer>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'Home',
  setup() {
    const router = useRouter()

    const goToApp = (path) => {
      router.push(path)
    }

    return {
      goToApp
    }
  }
}
</script>

<style scoped>
.home {
  min-height: 100vh;
  background: #0a0a0a;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2rem;
}

/* 背景粒子动画 */
.background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: linear-gradient(45deg, #00d4ff, #0099cc);
  border-radius: 50%;
  animation: float 20s linear infinite;
  opacity: 0.6;
}

@keyframes float {
  0% {
    transform: translateY(100vh) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 0.6;
  }
  90% {
    opacity: 0.6;
  }
  100% {
    transform: translateY(-100px) rotate(360deg);
    opacity: 0;
  }
}

.header {
  text-align: center;
  color: white;
  margin-bottom: 4rem;
  position: relative;
  z-index: 2;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.logo-icon {
  font-size: 3rem;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.header h1 {
  font-size: 4rem;
  font-weight: 900;
  margin: 0;
  background: linear-gradient(45deg, #00d4ff, #0099cc, #ff6b6b);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradientShift 3s ease-in-out infinite;
  text-shadow: 0 0 30px rgba(0, 212, 255, 0.5);
}

@keyframes gradientShift {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.subtitle {
  font-size: 1.2rem;
  opacity: 0.8;
  margin-bottom: 2rem;
  color: #cccccc;
}

.stats {
  display: flex;
  gap: 2rem;
  justify-content: center;
  margin-bottom: 2rem;
}

.stat {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 2.5rem;
  font-weight: bold;
  color: #00d4ff;
  text-shadow: 0 0 20px rgba(0, 212, 255, 0.5);
}

.stat-label {
  font-size: 0.9rem;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.test-link {
  position: absolute;
  top: 1rem;
  right: 1rem;
}

.test-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: linear-gradient(45deg, #00d4ff, #0099cc);
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 25px;
  text-decoration: none;
  font-size: 0.9rem;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 212, 255, 0.3);
  border: 1px solid transparent;
}

.test-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 212, 255, 0.5);
  background: linear-gradient(45deg, #0099cc, #00d4ff);
}

.btn-icon {
  font-size: 1.1rem;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 2rem;
  max-width: 1000px;
  width: 100%;
  z-index: 2;
  position: relative;
}

.app-card {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s ease;
  min-height: 300px;
}

.love-card {
  background: linear-gradient(135deg, #ff6b6b, #ee5a24);
}

.manus-card {
  background: linear-gradient(135deg, #00d4ff, #0099cc);
}

.card-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.bg-gradient {
  width: 100%;
  height: 100%;
  background: inherit;
  opacity: 0.9;
}

.bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    radial-gradient(circle at 25% 25%, rgba(255,255,255,0.1) 2px, transparent 2px),
    radial-gradient(circle at 75% 75%, rgba(255,255,255,0.1) 2px, transparent 2px);
  background-size: 50px 50px;
  animation: patternMove 20s linear infinite;
}

@keyframes patternMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

.card-content {
  position: relative;
  z-index: 3;
  padding: 2rem;
  text-align: center;
  color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.app-icon {
  position: relative;
  margin-bottom: 1.5rem;
}

.icon-emoji {
  font-size: 4rem;
  display: block;
  filter: drop-shadow(0 0 10px rgba(255,255,255,0.5));
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255,255,255,0.3) 0%, transparent 70%);
  animation: glow 2s ease-in-out infinite alternate;
}

@keyframes glow {
  0% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  100% { transform: translate(-50%, -50%) scale(1.2); opacity: 1; }
}

.app-card h2 {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.app-card p {
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

.card-features {
  display: flex;
  gap: 0.5rem;
  justify-content: center;
  flex-wrap: wrap;
}

.feature-tag {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 15px;
  font-size: 0.8rem;
  font-weight: 500;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10px);
}

.card-hover-effect {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, transparent, rgba(255,255,255,0.1), transparent);
  transform: translateX(-100%);
  transition: transform 0.6s ease;
}

.app-card:hover .card-hover-effect {
  transform: translateX(100%);
}

.app-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
}

.footer {
  margin-top: 4rem;
  text-align: center;
  color: #666;
  font-size: 0.9rem;
  z-index: 2;
  position: relative;
}

.footer p {
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home {
    padding: 1rem;
  }

  .header h1 {
    font-size: 2.5rem;
  }

  .logo {
    flex-direction: column;
    gap: 0.5rem;
  }

  .logo-icon {
    font-size: 2rem;
  }

  .stats {
    flex-direction: column;
    gap: 1rem;
  }

  .stat-number {
    font-size: 2rem;
  }

  .app-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .app-card {
    min-height: 250px;
  }

  .card-content {
    padding: 1.5rem;
  }

  .icon-emoji {
    font-size: 3rem;
  }

  .app-card h2 {
    font-size: 1.5rem;
  }

  .test-link {
    position: relative;
    top: auto;
    right: auto;
    margin-bottom: 1rem;
  }
}

@media (max-width: 480px) {
  .header h1 {
    font-size: 2rem;
  }

  .subtitle {
    font-size: 1rem;
  }

  .app-card h2 {
    font-size: 1.3rem;
  }

  .app-card p {
    font-size: 0.9rem;
  }
}
</style>
