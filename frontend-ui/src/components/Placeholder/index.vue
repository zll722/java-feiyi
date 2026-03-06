<template>
  <div class="placeholder-container">
    <el-empty :description="title + '功能，正在开发建设中...'" />
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const title = computed(() => route.meta.title ? (route.meta.title as string).split('-')[0].trim() : '此')
</script>

<style scoped>
.placeholder-container {
  padding: 50px 0;
  background: #fff;
  border-radius: 8px;
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
