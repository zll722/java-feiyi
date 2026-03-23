<template>
  <div class="culture-map-page">
    <!-- 页面标题 -->
    <div class="page-hero">
      <div class="hero-content">
        <h1 class="hero-title">聊城非遗文化地图</h1>
        <p class="hero-desc">探寻聊城大地上的非物质文化遗产，感受千年技艺的传承脉络</p>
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
            <el-option label="传统美术" value="传统美术" />
            <el-option label="传统音乐" value="传统音乐" />
            <el-option label="传统舞蹈" value="传统舞蹈" />
            <el-option label="传统医药" value="传统医药" />
            <el-option label="传统戏曲" value="传统戏曲" />
            <el-option label="传统体育、游艺与杂技" value="传统体育、游艺与杂技" />
            <el-option label="曲艺" value="曲艺" />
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
  { label: '东昌府区', value: '聊城市东昌府区' },
  { label: '临清市',   value: '聊城市临清市' },
  { label: '东阿县',   value: '聊城市东阿县' },
  { label: '冠县',     value: '聊城市冠县' },
  { label: '阳谷县',   value: '聊城市阳谷县' },
  { label: '高唐县',   value: '聊城市高唐县' },
  { label: '莘县',     value: '聊城市莘县' },
  { label: '茌平区',   value: '聊城市茌平区' },
]

const categoryColors: Record<string, string> = {
  '传统技艺':         '#e6562e',
  '传统美术':         '#e91e8c',
  '传统音乐':         '#6c5ce7',
  '传统舞蹈':         '#00b894',
  '传统医药':         '#00cec9',
  '传统戏曲':         '#e84393',
  '传统体育、游艺与杂技': '#f39c12',
  '曲艺':             '#0984e3',
}

const allProjects = ref([
  { id: 1,  name: '东昌葫芦雕刻',          type: '传统美术',         city: '聊城市东昌府区', level: '国家级', lng: 115.984, lat: 36.448, desc: '起源于宋代，以当地葫芦为原料，融合刀刻、火绘、镂空等技法，题材涵盖戏曲人物、水浒故事，风格精巧细腻、粗犷淳朴并存，是北方民间工艺代表。' },
  { id: 2,  name: '临清贡砖烧制技艺',      type: '传统技艺',         city: '聊城市临清市',   level: '国家级', lng: 115.723, lat: 36.857, desc: '明清时期专供宫廷建筑的核心建材工艺，需经20余道古法工序，砖体坚硬清脆。该技艺至今仍在修缮故宫、天坛等皇家工程中被沿用。' },
  { id: 3,  name: '东阿阿胶制作技艺',      type: '传统医药',         city: '聊城市东阿县',   level: '国家级', lng: 116.248, lat: 36.334, desc: '拥有2500余年历史，以黑驴皮、阿井水为核心原料，经50余道传统工序熬制而成。与人参、鹿茸并称"中药三宝"，是国家级非遗传统医药类项目。' },
  { id: 4,  name: '冠县郎庄面塑',          type: '传统美术',         city: '聊城市冠县',     level: '国家级', lng: 115.478, lat: 36.481, desc: '俗称"面老虎"，源于明代山西移民。采用熟面粉加天然颜料揉制，手工捏塑而成。造型浑圆饱满、色彩大红大绿，既可食用亦可观赏。' },
  { id: 5,  name: '东昌府木版年画',        type: '传统美术',         city: '聊城市东昌府区', level: '国家级', lng: 115.978, lat: 36.462, desc: '北方木版年画的重要流派。构图饱满、色彩对比强烈，题材多取材于民间传说、戏曲故事和吉祥瑞兆，常用于春节张贴。' },
  { id: 6,  name: '冠县查拳',              type: '传统体育、游艺与杂技', city: '聊城市冠县', level: '国家级', lng: 115.465, lat: 36.492, desc: '中国著名传统武术流派，被誉为"武林活拳"。起源于唐代，动作舒展大方、节奏明快、攻防兼备，素有"南拳北腿山东查"的美誉。' },
  { id: 7,  name: '临清驾鼓',              type: '传统音乐',         city: '聊城市临清市',   level: '国家级', lng: 115.710, lat: 36.843, desc: '原名"羯鼓"，是回族世代相传的民间锣鼓艺术。鼓手身背特制大鼓，手持鼓槌边敲边舞，鼓点激昂多变、气势磅礴，多用于庆典、庙会等盛大场合。' },
  { id: 8,  name: '阳谷木雕',              type: '传统技艺',         city: '聊城市阳谷县',   level: '省级',   lng: 115.791, lat: 36.114, desc: '融合齐鲁文化与水浒文化，以文人木雕为主流。题材广泛，涵盖圣贤人物、山水景观及水浒英雄，工艺精细，具有极高的美学与史料收藏价值。' },
  { id: 9,  name: '高唐落子舞',            type: '传统舞蹈',         city: '聊城市高唐县',   level: '省级',   lng: 116.181, lat: 36.858, desc: '起于清代乾隆年间的民间舞蹈。道具为一根系有铜钱和彩穗的竹竿，舞者手持舞动，伴随清脆铃声，舞姿活泼明快、刚柔并济。' },
  { id: 10, name: '临清时调',              type: '传统音乐',         city: '聊城市临清市',   level: '省级',   lng: 115.730, lat: 36.870, desc: '沿运河传入的民间小调，又称"丝弦"。曲调优美流畅、兼具南北方音乐韵味，主要由三弦、扬琴等丝竹乐器伴奏，是运河文化交融的活态见证。' },
  { id: 11, name: '茌平剪纸',              type: '传统美术',         city: '聊城市茌平区',   level: '省级',   lng: 116.256, lat: 36.579, desc: '中国民间艺术之乡代表项目。风格粗犷传神、"粗中有细"，题材涵盖花鸟鱼虫、戏曲人物及吉祥图案，多用于节日窗花、婚丧嫁娶等民俗场合。' },
  { id: 12, name: '阳谷十八酒坊酿造技艺', type: '传统技艺',         city: '聊城市阳谷县',   level: '省级',   lng: 115.800, lat: 36.125, desc: '老白干香型白酒的核心传统工艺。核心特色为"地缸发酵"，即酒醅埋入地下陶缸发酵，保证酒体纯净无杂，酿出的酒质醇厚烈净。' },
  { id: 13, name: '聊城八角鼓',            type: '曲艺',             city: '聊城市东昌府区', level: '省级',   lng: 115.968, lat: 36.440, desc: '以八角鼓为击节乐器的传统曲艺。原为满族八旗文化，后融入山东地方特色衍变而成。曲调丰富、语言幽默风趣，是聊城运河文化的活化石。' },
  { id: 14, name: '东阿黄河夯号',          type: '传统音乐',         city: '聊城市东阿县',   level: '省级',   lng: 116.240, lat: 36.320, desc: '源于古代修筑黄河大堤的劳动号子。采用"一人领唱，众人和唱"的形式，节奏铿锵有力、粗犷豪放，是黄河儿女治黄精神的见证。' },
  { id: 15, name: '东昌毛笔制作技艺',      type: '传统技艺',         city: '聊城市东昌府区', level: '省级',   lng: 115.990, lat: 36.455, desc: '历史悠久的传统文房工艺。制作需经选料、梳毛、结头、装杆、刻字等上百道手工工序，讲究"尖、齐、圆、健"，是书画创作的传统利器。' },
  { id: 16, name: '莘县温庄火狮',          type: '传统舞蹈',         city: '聊城市莘县',     level: '市级',   lng: 115.671, lat: 36.232, desc: '起源于民间祭祀求雨习俗。狮身由草纸细捻编织，表演时点燃全身火捻，只见点点火星组成狮子轮廓而隐去身形，火光冲天，寓意求雨纳福。' },
  { id: 17, name: '茌平马戏',              type: '传统体育、游艺与杂技', city: '聊城市茌平区', level: '市级', lng: 116.270, lat: 36.590, desc: '聊城杂技马戏的发源地之一。融合了驯兽、杂技、魔术、气功等多种元素，技艺精湛惊险，对中国近代马戏艺术发展影响深远。' },
  { id: 18, name: '阳谷寿张秧歌',          type: '传统舞蹈',         city: '聊城市阳谷县',   level: '市级',   lng: 115.783, lat: 36.100, desc: '融入水浒文化的民间广场舞蹈。表演队伍由伞头、鼓子、棒槌、花鼓等角色组成，动作粗犷豪放，是当地春节、庙会游行中不可或缺的民俗表演。' },
  { id: 19, name: '莘县花箧鼓舞',          type: '传统舞蹈',         city: '聊城市莘县',     level: '市级',   lng: 115.660, lat: 36.245, desc: '以"花箧"（一种鼓形道具）为主要表演工具的舞蹈。舞者边敲击花箧边舞蹈，节奏鲜明、风格朴实，表达对五谷丰登的期盼。' },
  { id: 20, name: '冠县蛤蟆嗡',            type: '传统戏曲',         city: '聊城市冠县',     level: '市级',   lng: 115.455, lat: 36.474, desc: '稀有地方戏曲剧种。因其独特的伴奏乐器"嗡子"演奏音色酷似蛤蟆叫声而得名。剧目多反映民间生活，唱腔质朴流畅，极具鲁西地域特色。' },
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
    center: [36.45, 115.98],
    zoom: 10,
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
