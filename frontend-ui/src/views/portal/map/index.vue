<template>
  <div class="culture-map-page">
    <!-- 页面标题 -->
    <div class="page-hero">
      <div class="hero-content">
        <h1 class="hero-title">齐鲁非遗文化地图</h1>
        <p class="hero-desc">探寻山东大地上的非物质文化遗产，感受千年技艺的传承脉络</p>
      </div>
    </div>

    <div class="map-container">
      <!-- 左侧：筛选 + 项目列表 -->
      <div class="sidebar">
        <div class="filter-box">
          <el-input
            v-model="keyword"
            placeholder="搜索项目名称..."
            :prefix-icon="Search"
            clearable
            @input="filterList"
          />
          <el-select v-model="selectedCity" placeholder="筛选城市" clearable @change="filterList" style="margin-top:10px;width:100%">
            <el-option v-for="c in cities" :key="c.value" :label="c.label" :value="c.value" />
          </el-select>
          <el-select v-model="selectedType" placeholder="筛选类别" clearable @change="filterList" style="margin-top:10px;width:100%">
            <el-option label="传统技艺" value="传统技艺" />
            <el-option label="传统音乐" value="传统音乐" />
            <el-option label="传统舞蹈" value="传统舞蹈" />
            <el-option label="民间文学" value="民间文学" />
            <el-option label="传统戏剧" value="传统戏剧" />
            <el-option label="民俗" value="民俗" />
          </el-select>
        </div>

        <div class="list-header">
          共 <strong>{{ filteredProjects.length }}</strong> 处非遗项目
        </div>

        <div class="project-list">
          <div
            v-for="item in filteredProjects"
            :key="item.id"
            class="project-item"
            :class="{ active: selectedId === item.id }"
            @click="selectProject(item)"
          >
            <div class="item-icon" :style="{ background: getCategoryColor(item.type) }">
              {{ item.type.charAt(0) }}
            </div>
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-meta">
                <span class="type-badge" :style="{ background: getCategoryColor(item.type) }">{{ item.type }}</span>
                <span class="city-name">{{ item.city }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：地图 -->
      <div class="map-area">
        <div id="leaflet-map" ref="mapRef"></div>

        <!-- 详情卡片 -->
        <transition name="slide-up">
          <div class="detail-card" v-if="selectedProject">
            <div class="card-close" @click="closeDetail"><el-icon><Close /></el-icon></div>
            <span class="card-tag" :style="{ background: getCategoryColor(selectedProject.type) }">{{ selectedProject.type }}</span>
            <h3 class="card-title">{{ selectedProject.name }}</h3>
            <div class="card-info">
              <span><el-icon><Location /></el-icon> {{ selectedProject.city }}</span>
              <span v-if="selectedProject.level"><el-icon><Trophy /></el-icon> {{ selectedProject.level }}</span>
            </div>
            <p class="card-desc">{{ selectedProject.desc }}</p>
            <el-button type="primary" size="small" @click="goToSearch(selectedProject.name)">查看更多</el-button>
          </div>
        </transition>

        <!-- 图例 -->
        <div class="legend-box">
          <div class="legend-title">图例</div>
          <div v-for="(color, type) in categoryColors" :key="type" class="legend-item">
            <span class="legend-dot" :style="{ background: color }"></span>
            <span>{{ type }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Trophy, Close } from '@element-plus/icons-vue'

const router = useRouter()
const mapRef = ref<HTMLDivElement>()
const keyword = ref('')
const selectedCity = ref('')
const selectedType = ref('')
const selectedId = ref<number | null>(null)
const selectedProject = ref<any>(null)
let map: any = null
let markerLayer: any[] = []

const cities = [
  { label: '济南市', value: '济南市' }, { label: '青岛市', value: '青岛市' },
  { label: '淄博市', value: '淄博市' }, { label: '潍坊市', value: '潍坊市' },
  { label: '济宁市', value: '济宁市' }, { label: '泰安市', value: '泰安市' },
  { label: '临沂市', value: '临沂市' }, { label: '烟台市', value: '烟台市' },
  { label: '威海市', value: '威海市' }, { label: '菏泽市', value: '菏泽市' },
  { label: '枣庄市', value: '枣庄市' },
]

const categoryColors: Record<string, string> = {
  '传统技艺': '#e6562e',
  '传统音乐': '#6c5ce7',
  '传统舞蹈': '#00b894',
  '民间文学': '#f39c12',
  '传统戏剧': '#e84393',
  '民俗': '#0984e3',
}

const allProjects = ref([
  { id: 1,  name: '泰山皮影戏',      type: '传统戏剧', city: '泰安市', level: '国家级', lng: 117.13, lat: 36.19, desc: '泰山皮影戏是流传于泰安地区的传统戏剧形式，以牛皮雕刻而成的影人配合说唱表演，被誉为中国皮影戏的活化石。' },
  { id: 2,  name: '潍坊风筝制作技艺', type: '传统技艺', city: '潍坊市', level: '国家级', lng: 119.10, lat: 36.71, desc: '潍坊风筝有着两千余年的历史，制作工艺精湛，享誉海内外，潍坊也因此被称为"世界风筝都"。' },
  { id: 3,  name: '山东大鼓',         type: '传统音乐', city: '济南市', level: '国家级', lng: 117.12, lat: 36.65, desc: '山东大鼓是流传于山东北部的传统曲艺形式，以鼓板为主要伴奏乐器，历史悠久。' },
  { id: 4,  name: '吕剧',             type: '传统戏剧', city: '济南市', level: '国家级', lng: 117.00, lat: 36.57, desc: '吕剧是山东重要的地方戏曲剧种，起源于黄河三角洲地区，以流畅的唱腔和贴近生活的剧情著称。' },
  { id: 5,  name: '淄博陶瓷烧制技艺', type: '传统技艺', city: '淄博市', level: '国家级', lng: 118.05, lat: 36.81, desc: '淄博是山东重要的陶瓷产地，淄博陶瓷烧制技艺传承千年，融合了南北陶瓷工艺之精华。' },
  { id: 6,  name: '孔府菜烹饪技艺',   type: '民俗',     city: '济宁市', level: '国家级', lng: 116.59, lat: 35.60, desc: '曲阜孔府菜是中国历史最悠久、规格最高的官府菜，其烹饪技艺代表了儒家饮食文化精髓。' },
  { id: 7,  name: '胶州秧歌',         type: '传统舞蹈', city: '青岛市', level: '国家级', lng: 120.08, lat: 36.26, desc: '胶州秧歌以独特的"三弯九动十八态"表演风格著称，是民间舞蹈的典型代表。' },
  { id: 8,  name: '柳子戏',           type: '传统戏剧', city: '菏泽市', level: '国家级', lng: 115.46, lat: 35.23, desc: '柳子戏是山东古老的戏曲剧种之一，源于明代，曲调古朴悠扬，素有"弦索正声"之誉。' },
  { id: 9,  name: '山东琴书',         type: '传统音乐', city: '菏泽市', level: '国家级', lng: 115.60, lat: 35.10, desc: '山东琴书又名"小曲子"，是流行于山东各地的传统说唱艺术，以扬琴为主要伴奏乐器。' },
  { id: 10, name: '烟台剪纸',         type: '传统技艺', city: '烟台市', level: '省级',   lng: 121.39, lat: 37.52, desc: '烟台剪纸融合了胶东民间美术的传统，图案精美、寓意吉祥，是重要节日中不可缺少的民俗艺术。' },
  { id: 11, name: '临沂柳编技艺',     type: '传统技艺', city: '临沂市', level: '省级',   lng: 118.35, lat: 35.10, desc: '临沂柳编有两千多年的历史，以质地精良、造型美观著称，产品远销欧美等地。' },
  { id: 12, name: '威海渔灯节',       type: '民俗',     city: '威海市', level: '省级',   lng: 122.12, lat: 37.51, desc: '威海渔灯节是胶东沿海渔民的传统节日，渔民们以制作花灯等方式祈求平安丰收。' },
  { id: 13, name: '运河船工号子',     type: '民间文学', city: '枣庄市', level: '省级',   lng: 117.32, lat: 34.81, desc: '枣庄运河船工号子是大运河文化的重要组成部分，反映了历史上运河船工的劳动生活与精神。' },
  { id: 14, name: '泰山石敢当习俗',  type: '民俗',     city: '泰安市', level: '国家级', lng: 117.10, lat: 36.27, desc: '泰山石敢当是中国民间普遍流行的镇宅文化符号，起源于泰山地区，现已扩散至全国及海外。' },
])

const filteredProjects = ref([...allProjects.value])

const getCategoryColor = (type: string) => categoryColors[type] || '#666'

const filterList = () => {
  filteredProjects.value = allProjects.value.filter(p => {
    const matchKeyword = !keyword.value || p.name.includes(keyword.value)
    const matchCity = !selectedCity.value || p.city === selectedCity.value
    const matchType = !selectedType.value || p.type === selectedType.value
    return matchKeyword && matchCity && matchType
  })
  renderMarkers()
}

const selectProject = (item: any) => {
  selectedId.value = item.id
  selectedProject.value = item
  if (map) {
    map.setView([item.lat, item.lng], 11)
  }
}

const closeDetail = () => {
  selectedProject.value = null
  selectedId.value = null
}

const goToSearch = (name: string) => {
  router.push({ path: '/portal/projects', query: { keyword: name } })
}

// ========== Leaflet 地图 ==========
const loadLeaflet = (): Promise<void> => {
  return new Promise((resolve) => {
    if ((window as any).L) { resolve(); return }

    // 加载 CSS
    const link = document.createElement('link')
    link.rel = 'stylesheet'
    link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
    document.head.appendChild(link)

    // 加载 JS
    const script = document.createElement('script')
    script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
    script.onload = () => resolve()
    document.head.appendChild(script)
  })
}

const renderMarkers = () => {
  if (!map) return
  const L = (window as any).L

  // 清除旧 marker
  markerLayer.forEach(m => map.removeLayer(m))
  markerLayer = []

  filteredProjects.value.forEach(p => {
    const color = getCategoryColor(p.type)
    const icon = L.divIcon({
      className: '',
      html: `<div style="
        width:30px;height:30px;border-radius:50% 50% 50% 0;
        background:${color};transform:rotate(-45deg);
        border:2px solid rgba(255,255,255,0.8);
        box-shadow:0 2px 8px rgba(0,0,0,0.35);
        display:flex;align-items:center;justify-content:center;
      "><span style="
        transform:rotate(45deg);color:#fff;
        font-size:12px;font-weight:bold;display:block;
        width:100%;text-align:center;line-height:26px;
      ">${p.type.charAt(0)}</span></div>`,
      iconSize: [30, 30],
      iconAnchor: [15, 30],
    })
    const marker = L.marker([p.lat, p.lng], { icon, title: p.name })
    marker.on('click', () => selectProject(p))
    marker.addTo(map)
    markerLayer.push(marker)
  })
}

const initMap = async () => {
  await loadLeaflet()
  const L = (window as any).L

  map = L.map('leaflet-map', {
    center: [36.5, 118.2],
    zoom: 7,
    zoomControl: true,
  })

  // 使用 OpenStreetMap 图层（中文标注用 CartoDB）
  L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>',
    subdomains: 'abcd',
    maxZoom: 19
  }).addTo(map)

  renderMarkers()
}

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) { map.remove(); map = null }
})
</script>

<style lang="scss" scoped>
.culture-map-page {
  min-height: 100vh;
  background: #f5f6fa;
}

.page-hero {
  background: linear-gradient(135deg, #7b1a1a 0%, #c0392b 50%, #d35400 100%);
  padding: 46px 0 36px;
  text-align: center;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background-image: radial-gradient(circle at 20% 50%, rgba(255,255,255,0.06) 0%, transparent 50%),
                      radial-gradient(circle at 80% 20%, rgba(255,255,255,0.04) 0%, transparent 40%);
  }

  .hero-content { position: relative; z-index: 1; }

  .hero-title {
    font-size: 34px;
    font-weight: 900;
    color: #fff;
    margin: 0 0 12px;
    letter-spacing: 5px;
    text-shadow: 0 2px 12px rgba(0,0,0,0.3);
  }

  .hero-desc {
    font-size: 15px;
    color: rgba(255,255,255,0.8);
    margin: 0;
    letter-spacing: 2px;
  }
}

.map-container {
  display: flex;
  height: calc(100vh - 194px);
  min-height: 580px;
  max-width: 1440px;
  margin: 20px auto;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 10px 50px rgba(0,0,0,0.14);
}

// ===== 左侧侧边栏 =====
.sidebar {
  width: 310px;
  flex-shrink: 0;
  background: #fff;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #eee;

  .filter-box {
    padding: 14px;
    background: #fafafa;
    border-bottom: 1px solid #f0f0f0;
  }

  .list-header {
    padding: 9px 14px;
    font-size: 13px;
    color: #888;
    background: #f7f8fa;
    border-bottom: 1px solid #eee;
    strong { color: #c0392b; font-size: 15px; }
  }

  .project-list {
    flex: 1;
    overflow-y: auto;

    &::-webkit-scrollbar { width: 4px; }
    &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }

    .project-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 12px 14px;
      cursor: pointer;
      border-bottom: 1px solid #f7f8fa;
      transition: background 0.15s;

      &:hover { background: #f9f0ee; }
      &.active {
        background: #fff5f3;
        border-left: 3px solid #c0392b;
      }

      .item-icon {
        width: 34px;
        height: 34px;
        border-radius: 50%;
        color: #fff;
        font-size: 13px;
        font-weight: bold;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .item-info {
        flex: 1;
        min-width: 0;

        .item-name {
          font-size: 14px;
          font-weight: 600;
          color: #333;
          margin-bottom: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .item-meta {
          display: flex;
          align-items: center;
          gap: 6px;

          .type-badge {
            padding: 1px 7px;
            border-radius: 10px;
            font-size: 11px;
            color: #fff;
          }

          .city-name {
            font-size: 12px;
            color: #aaa;
          }
        }
      }
    }
  }
}

// ===== 右侧地图 =====
.map-area {
  flex: 1;
  position: relative;
  min-width: 0;

  #leaflet-map {
    width: 100%;
    height: 100%;
    z-index: 1;
  }

  // 详情卡片
  .detail-card {
    position: absolute;
    bottom: 60px;
    left: 20px;
    width: 290px;
    background: #fff;
    border-radius: 12px;
    padding: 18px 20px;
    box-shadow: 0 8px 36px rgba(0,0,0,0.2);
    z-index: 500;

    .card-close {
      position: absolute;
      top: 12px;
      right: 14px;
      cursor: pointer;
      color: #bbb;
      font-size: 17px;
      line-height: 1;
      &:hover { color: #555; }
    }

    .card-tag {
      display: inline-block;
      padding: 2px 10px;
      border-radius: 20px;
      font-size: 11px;
      color: #fff;
      margin-bottom: 10px;
    }

    .card-title {
      font-size: 17px;
      font-weight: 700;
      color: #222;
      margin: 0 0 8px;
      line-height: 1.3;
    }

    .card-info {
      display: flex;
      gap: 14px;
      font-size: 13px;
      color: #777;
      margin-bottom: 10px;
      span { display: flex; align-items: center; gap: 4px; }
    }

    .card-desc {
      font-size: 13px;
      color: #888;
      line-height: 1.65;
      margin-bottom: 14px;
      display: -webkit-box;
      /* stylelint-disable-next-line property-no-vendor-prefix */
      -webkit-line-clamp: 3;
      line-clamp: 3;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
  }

  // 图例
  .legend-box {
    position: absolute;
    top: 14px;
    right: 14px;
    background: rgba(255,255,255,0.96);
    backdrop-filter: blur(6px);
    border-radius: 10px;
    padding: 12px 14px;
    box-shadow: 0 4px 16px rgba(0,0,0,0.1);
    z-index: 500;
    min-width: 110px;

    .legend-title {
      font-size: 12px;
      font-weight: bold;
      color: #555;
      margin-bottom: 8px;
      letter-spacing: 1px;
    }

    .legend-item {
      display: flex;
      align-items: center;
      gap: 7px;
      font-size: 12px;
      color: #555;
      margin-bottom: 5px;

      &:last-child { margin-bottom: 0; }

      .legend-dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        flex-shrink: 0;
      }
    }
  }
}

// 动画
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.28s ease;
}
.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(16px);
}
</style>
