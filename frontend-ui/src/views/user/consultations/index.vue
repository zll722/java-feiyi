<template>
  <div class="my-consultations" v-loading="loading">
    <div class="page-header">
      <h3 class="title">我的咨询</h3>
      <span class="sub-title">查看您向传承人提交的咨询问题及回复</span>
    </div>

    <el-empty
      v-if="!loading && list.length === 0"
      description="暂无咨询记录，快去传承人主页提问吧"
    >
      <el-button type="primary" @click="$router.push('/portal/inheritors')">浏览传承人</el-button>
    </el-empty>

    <div v-else class="consultation-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="consultation-card"
        :class="{ answered: item.status === 'ANSWERED' }"
      >
        <!-- 头部：传承人信息 + 状态 -->
        <div class="card-header">
          <div class="inheritor-info">
            <el-icon class="icon-person"><User /></el-icon>
            <span class="inheritor-name">{{ item.inheritorName }}</span>
          </div>
          <div class="meta">
            <el-tag :type="getStatusType(item.status)" size="small">
              {{ getStatusText(item.status) }}
            </el-tag>
            <span class="time">{{ formatTime(item.createTime) }}</span>
          </div>
        </div>

        <!-- 提问内容 -->
        <div class="question-block">
          <div class="block-label">
            <el-icon><ChatDotRound /></el-icon>
            <span>我的提问</span>
          </div>
          <div class="block-content question-text">{{ item.question }}</div>
        </div>

        <!-- 回复内容（有回复才显示） -->
        <div class="answer-block" v-if="item.answer">
          <div class="block-label answer-label">
            <el-icon><ChatLineRound /></el-icon>
            <span>传承人回复</span>
            <span class="answer-time" v-if="item.answerTime">（{{ formatTime(item.answerTime) }}）</span>
          </div>
          <div class="block-content answer-text">{{ item.answer }}</div>
        </div>

        <!-- 等待回复提示 -->
        <div class="pending-tip" v-else>
          <el-icon><Clock /></el-icon>
          <span>传承人尚未回复，请耐心等待...</span>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-box" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { User, ChatDotRound, ChatLineRound, Clock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = 10

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/api/user/consultations/mine', {
      params: { current: currentPage.value, size: pageSize }
    })
    list.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    list.value = []
  } finally {
    loading.value = false
  }
}

const getStatusText = (status: string) =>
  ({ PENDING: '待回复', ANSWERED: '已回复', CLOSED: '已关闭' }[status] || '未知')

const getStatusType = (status: string): any =>
  ({ PENDING: 'warning', ANSWERED: 'success', CLOSED: 'info' }[status] || 'info')

const formatTime = (time: string) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

onMounted(() => loadData())
</script>

<style lang="scss" scoped>
.my-consultations {
  .page-header {
    margin-bottom: 24px;
    .title {
      font-size: 18px;
      font-weight: bold;
      color: #333;
      margin: 0 0 6px;
      border-left: 4px solid #409eff;
      padding-left: 10px;
    }
    .sub-title { font-size: 13px; color: #999; }
  }

  .consultation-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .consultation-card {
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 18px 20px;
    background: #fafafa;
    transition: box-shadow 0.2s;

    &:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.06); }

    &.answered {
      border-left: 4px solid #67c23a;
      background: #f0f9eb;
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 14px;

      .inheritor-info {
        display: flex;
        align-items: center;
        gap: 6px;
        color: #555;
        font-weight: bold;
        .icon-person { color: #409eff; }
        .inheritor-name { font-size: 15px; }
      }

      .meta {
        display: flex;
        align-items: center;
        gap: 10px;
        .time { font-size: 12px; color: #aaa; }
      }
    }

    .block-label {
      display: flex;
      align-items: center;
      gap: 5px;
      font-size: 13px;
      font-weight: bold;
      color: #666;
      margin-bottom: 6px;

      &.answer-label { color: #67c23a; }
      .answer-time { font-weight: normal; color: #aaa; }
    }

    .question-block {
      margin-bottom: 12px;
    }

    .block-content {
      font-size: 14px;
      line-height: 1.7;
      padding: 10px 14px;
      border-radius: 6px;
    }

    .question-text {
      background: #fff;
      border: 1px solid #e4e7ed;
      color: #333;
    }

    .answer-text {
      background: #f0f9eb;
      border: 1px solid #b3e19d;
      color: #333;
    }

    .answer-block {
      margin-top: 4px;
    }

    .pending-tip {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      color: #e6a23c;
      margin-top: 6px;
      padding: 8px 12px;
      background: #fdf6ec;
      border-radius: 6px;
    }
  }

  .pagination-box {
    margin-top: 24px;
    display: flex;
    justify-content: center;
  }
}
</style>
