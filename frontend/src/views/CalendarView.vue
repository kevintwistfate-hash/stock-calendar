<template>
  <div class="calendar-view">
    <header class="toolbar">
      <div class="left">
        <el-button-group>
          <el-button size="small" icon="el-icon-d-arrow-left" @click="shiftYear(-1)" title="上一年" />
          <el-button size="small" icon="el-icon-arrow-left" @click="shiftMonth(-1)" title="上一月" />
        </el-button-group>
      </div>
      <div class="title">
        <span class="year">{{ current.year }}</span>
        <span class="sep">年</span>
        <span class="month">{{ current.month }}</span>
        <span class="sep">月</span>
      </div>
      <div class="right">
        <el-button-group>
          <el-button size="small" icon="el-icon-arrow-right" @click="shiftMonth(1)" title="下一月" />
          <el-button size="small" icon="el-icon-d-arrow-right" @click="shiftYear(1)" title="下一年" />
        </el-button-group>
        <el-button class="today-btn" size="small" type="primary" plain @click="goToday">今天</el-button>
      </div>
    </header>

    <CalendarGrid
      :year="current.year"
      :month="current.month"
      :memos="memos"
      :loading="loading"
      @add="openForm"
      @view="openList"
    />

    <MemoListDialog
      :visible.sync="listDialog.visible"
      :date="listDialog.date"
      :memos="listDialog.memos"
      @add="openForm"
      @edit="openForm"
      @deleted="onChanged"
    />

    <MemoFormDialog
      :visible.sync="formDialog.visible"
      :date="formDialog.date"
      :record="formDialog.record"
      @saved="onChanged"
    />
  </div>
</template>

<script>
import CalendarGrid from '../components/CalendarGrid.vue'
import MemoListDialog from '../components/MemoListDialog.vue'
import MemoFormDialog from '../components/MemoFormDialog.vue'
import { listByMonth, listByDate } from '../api/stockMemo'

export default {
  name: 'CalendarView',
  components: { CalendarGrid, MemoListDialog, MemoFormDialog },
  data() {
    const now = new Date()
    return {
      current: { year: now.getFullYear(), month: now.getMonth() + 1 },
      memos: [],
      loading: false,
      listDialog: { visible: false, date: '', memos: [] },
      formDialog: { visible: false, date: '', record: null }
    }
  },
  mounted() {
    this.loadMonth()
  },
  methods: {
    async loadMonth() {
      this.loading = true
      try {
        const res = await listByMonth(this.current.year, this.current.month)
        this.memos = res.data || []
      } catch (e) {
        // 拦截器已提示
      } finally {
        this.loading = false
      }
    },
    shiftMonth(delta) {
      let { year, month } = this.current
      month += delta
      if (month < 1) { month = 12; year -= 1 }
      if (month > 12) { month = 1; year += 1 }
      this.current = { year, month }
      this.loadMonth()
    },
    shiftYear(delta) {
      this.current = { year: this.current.year + delta, month: this.current.month }
      this.loadMonth()
    },
    goToday() {
      const now = new Date()
      this.current = { year: now.getFullYear(), month: now.getMonth() + 1 }
      this.loadMonth()
    },
    async openList(dateStr) {
      try {
        const res = await listByDate(dateStr)
        this.listDialog = { visible: true, date: dateStr, memos: res.data || [] }
      } catch (e) { /* ignore */ }
    },
    openForm({ date, record }) {
      this.formDialog = {
        visible: true,
        date: date || (record && record.memoDate) || '',
        record: record || null
      }
    },
    async onChanged() {
      await this.loadMonth()
      if (this.listDialog.visible && this.listDialog.date) {
        try {
          const res = await listByDate(this.listDialog.date)
          this.listDialog.memos = res.data || []
        } catch (e) { /* ignore */ }
      }
    }
  }
}
</script>

<style scoped lang="scss">
.calendar-view {
  width: 100%;
  min-height: 100vh;
  padding: 16px;
  display: flex;
  flex-direction: column;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  gap: 8px;

  .title {
    flex: 1;
    text-align: center;
    font-size: 22px;
    font-weight: 600;
    color: #303133;

    .year { color: #409eff; margin-right: 2px; }
    .month { color: #409eff; margin: 0 2px; font-size: 26px; }
    .sep { font-size: 14px; color: #606266; margin: 0 2px; }
  }

  .right {
    display: flex;
    gap: 8px;
    align-items: center;
  }
}

@media (max-width: 768px) {
  .calendar-view { padding: 8px; }
  .toolbar {
    flex-wrap: wrap;
    .title {
      font-size: 18px;
      .month { font-size: 20px; }
    }
    .today-btn { padding: 6px 10px; }
  }
}
</style>
