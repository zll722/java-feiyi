<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import { ElConfigProvider } from 'element-plus'
// 引入中文包
// eslint-disable-next-line @typescript-eslint/ban-ts-comment
// @ts-ignore
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
</script>

<style>
/* 保证基础的 100vh 覆盖 */
#app {
  min-height: 100vh;
  margin: 0;
  padding: 0;
}
</style>
