<template>
  <div
    class="day-cell"
    :class="{ 'out-of-month': !day.inMonth, 'is-today': isToday, weekend: day.weekday === 0 || day.weekday === 6 }"
  >
    <div class="cell-header">
      <span class="day-num" @click="$emit('view')">{{ day.day }}</span>
      <span class="add-btn" @click.stop="$emit('add')" title="新增备忘">
        <i class="el-icon-plus"></i>
      </span>
    </div>

    <div
      class="memo-list thin-scrollbar touch-scroll"
      v-if="memos.length > 0"
      @click.stop
    >
      <div
        v-for="m in memos"
        :key="m.id"
        class="memo-item"
        :class="m.operationType === 'BUY' ? 'op-buy' : 'op-sell'"
        @click="$emit('edit-record', m)"
        :title="buildTitle(m)"
      >
        <span class="op-tag">{{ m.operationType === 'BUY' ? '买' : '卖' }}</span>
        <span class="text">{{ buildLine(m) }}</span>
      </div>
    </div>
    <div class="empty" v-else @click="$emit('view')"></div>
  </div>
</template>

<script>
export default {
  name: 'DayCell',
  props: {
    day: { type: Object, required: true },
    memos: { type: Array, default: () => [] },
    isToday: { type: Boolean, default: false }
  },
  methods: {
    formatPrice(p) {
      if (p === null || p === undefined || p === '') return ''
      const n = Number(p)
      if (Number.isNaN(n)) return p
      return n.toFixed(2).replace(/\.?0+$/, '')
    },
    buildLine(m) {
      const parts = [m.stockName || m.stockCode || '未命名']
      if (m.stockCode && m.stockName) parts[0] = `${m.stockName}(${m.stockCode})`
      if (m.quantity != null) parts.push(`×${m.quantity}`)
      if (m.price != null) parts.push(`@${this.formatPrice(m.price)}`)
      return parts.join(' ')
    },
    buildTitle(m) {
      const op = m.operationType === 'BUY' ? '买入' : '卖出'
      const segs = [op, this.buildLine(m)]
      if (m.remark) segs.push(`/ ${m.remark}`)
      return segs.join(' ')
    }
  }
}
</script>

<style scoped lang="scss">
.day-cell {
  border-right: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  padding: 4px 6px;
  display: flex;
  flex-direction: column;
  background: #fff;
  position: relative;
  overflow: hidden;
  transition: background 0.15s;
  min-height: 0;

  &.out-of-month {
    background: #fafafa;
    .day-num { color: #c0c4cc; }
    .memo-item { opacity: 0.55; }
  }
  &.is-today {
    .day-num {
      background: #409eff;
      color: #fff;
      border-radius: 50%;
      width: 22px;
      height: 22px;
      line-height: 22px;
      text-align: center;
    }
  }
  &.weekend:not(.out-of-month) .day-num { color: #f56c6c; }
}

.cell-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
  flex-shrink: 0;

  .day-num {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    cursor: pointer;
    padding: 0 2px;
    user-select: none;
  }
  .add-btn {
    opacity: 0;
    transition: opacity 0.15s;
    cursor: pointer;
    color: #409eff;
    font-size: 14px;
    padding: 0 4px;
    line-height: 1;
  }
}
.day-cell:hover .add-btn { opacity: 1; }

.memo-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.memo-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  line-height: 18px;
  padding: 1px 4px;
  border-radius: 3px;
  cursor: pointer;
  background: #f4f4f5;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex-shrink: 0;

  .op-tag {
    display: inline-block;
    width: 16px;
    height: 16px;
    line-height: 16px;
    text-align: center;
    border-radius: 2px;
    color: #fff;
    font-size: 11px;
    flex-shrink: 0;
  }
  .text {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  &.op-buy {
    background: #fef0f0;
    color: #f56c6c;
    .op-tag { background: #f56c6c; }
  }
  &.op-sell {
    background: #f0f9eb;
    color: #67c23a;
    .op-tag { background: #67c23a; }
  }
  &:hover { filter: brightness(0.96); }
}

.empty {
  flex: 1;
  cursor: pointer;
}

@media (max-width: 768px) {
  .day-cell { padding: 2px 3px; }
  .cell-header {
    .day-num { font-size: 12px; }
    .add-btn { opacity: 1; font-size: 12px; }
  }
  .memo-item {
    font-size: 11px;
    line-height: 16px;
    padding: 0 3px;
    .op-tag { width: 14px; height: 14px; line-height: 14px; font-size: 10px; }
  }
}
</style>
