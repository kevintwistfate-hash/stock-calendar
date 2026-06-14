<template>
  <div class="calendar-grid" v-loading="loading">
    <div class="weekdays">
      <div v-for="(w, idx) in weekdays" :key="idx" class="weekday" :class="{ weekend: idx === 0 || idx === 6 }">
        {{ w }}
      </div>
    </div>
    <div class="days">
      <DayCell
        v-for="day in days"
        :key="day.dateStr"
        :day="day"
        :memos="memosByDate[day.dateStr] || []"
        :is-today="day.dateStr === todayStr"
        @add="$emit('add', { date: day.dateStr })"
        @view="$emit('view', day.dateStr)"
        @edit-record="record => $emit('add', { record })"
      />
    </div>
  </div>
</template>

<script>
import DayCell from './DayCell.vue'

function pad(n) { return n < 10 ? '0' + n : '' + n }
function fmt(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

export default {
  name: 'CalendarGrid',
  components: { DayCell },
  props: {
    year: { type: Number, required: true },
    month: { type: Number, required: true },
    memos: { type: Array, default: () => [] },
    loading: { type: Boolean, default: false }
  },
  data() {
    return {
      weekdays: ['日', '一', '二', '三', '四', '五', '六']
    }
  },
  computed: {
    todayStr() { return fmt(new Date()) },
    days() {
      const first = new Date(this.year, this.month - 1, 1)
      const startWeekday = first.getDay()
      const start = new Date(first)
      start.setDate(start.getDate() - startWeekday)

      const cells = []
      for (let i = 0; i < 42; i++) {
        const d = new Date(start)
        d.setDate(start.getDate() + i)
        cells.push({
          dateStr: fmt(d),
          day: d.getDate(),
          inMonth: d.getMonth() === this.month - 1,
          weekday: d.getDay()
        })
      }
      return cells
    },
    memosByDate() {
      const map = {}
      for (const m of this.memos) {
        if (!map[m.memoDate]) map[m.memoDate] = []
        map[m.memoDate].push(m)
      }
      return map
    }
  }
}
</script>

<style scoped lang="scss">
.calendar-grid {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}
.weekday {
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  &.weekend { color: #f56c6c; }
}

.days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  grid-auto-rows: minmax(150px, 1fr);
  flex: 1;
}

@media (max-width: 768px) {
  .weekday { padding: 6px 0; font-size: 12px; }
  .days { grid-auto-rows: minmax(120px, 1fr); }
}
</style>
