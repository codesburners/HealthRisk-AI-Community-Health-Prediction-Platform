# React Frontend - HealthRisk AI Intelligence Hub

A high-performance, interactive intelligence hub built with React, Vite, and Tailwind CSS to replace the previous static UI.

## 🚀 Getting Started

### Prerequisites
- **Node.js 18+** installed
- **NPM** (comes with Node.js)
- **Backend Running:** Ensure the Spring Boot application is running on port `8080`.

### Installation
```bash
cd frontend
npm install
```

### Running in Development
```bash
npm run dev
```
**Access at:** `http://localhost:5173`

---

## ✨ Features

### 1. **Neural Map Interface**
- Interactive Leaflet-based map with high-contrast dark mode.
- Regional clusters with state-specific color coding.
- Dynamic flying transitions when selecting nodes.

### 2. **Real-time Intelligence Hub**
- **Composite Risk Quotient:** Fusion of rule-based scores and ML predictions.
- **Neural Probability Analysis:** Real-time breakdown of Outbreak Probability, Environmental Stress, and Network Vulnerability.
- **RL (Reinforcement Learning) Strategy:** Displays optimized distribution strategies calculated by the backend.

### 3. **Resource Optimization**
- Real-time tracking of medical resources (Ambulances, Clinics, Vaccines, Relief Units).
- Data-driven allocation based on current risk factors.

### 4. **Sentinel Sidebar**
- Filterable list of all districts across South Indian states.
- Live system alerts for critical data events and risk escalations.

---

## 🛠 Tech Stack
- **Framework:** React 18
- **Build Tool:** Vite
- **Styling:** Tailwind CSS + Framer Motion
- **Icons:** Lucide React
- **Maps:** Leaflet + React Leaflet
- **HTTP Client:** Axios

---

## ⚙️ Configuration
The frontend automatically proxies API calls to `http://localhost:8080` via `vite.config.js`.

To change the backend URL:
1. Open `frontend/vite.config.js`
2. Update the `target` in the `proxy` settings.

---

## 🎨 Design System
- **Colors:** Deep Space Dark (#030712), Indigo Primary (#6366f1), Emerald Success, Rose Danger.
- **Aesthetics:** Glassmorphism, blurred panels, and subtle micro-animations for a premium "Sentinel Hub" feel.

---

**Ready to monitor!** Launch the app to begin the neural health assessment. 🚀
