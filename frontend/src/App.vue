<template>
  <div id="app">
    <CalendarView />
  </div>
</template>

<script>
import CalendarView from './views/CalendarView.vue'

export default {
  name: 'App',
  components: { CalendarView }
}
</script>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  background: #f5f7fa;
  color: #303133;
}
* { box-sizing: border-box; }
</style>
