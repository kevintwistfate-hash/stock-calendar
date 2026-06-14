<template>
  <el-dialog
    :title="`${date} 股票备忘`"
    :visible.sync="innerVisible"
    width="600px"
    :close-on-click-modal="false"
    append-to-body
  >
    <div class="dialog-toolbar">
      <span class="count">共 {{ memos.length }} 条</span>
      <el-button type="primary" size="small" icon="el-icon-plus" @click="onAdd">新增</el-button>
    </div>

    <div class="memo-table">
      <el-table :data="memos" size="small" empty-text="暂无记录" stripe>
        <el-table-column label="操作" width="68">
          <template slot-scope="{ row }">
            <el-tag :type="row.operationType === 'BUY' ? 'danger' : 'success'" size="mini">
              {{ row.operationType === 'BUY' ? '买入' : '卖出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="名称" prop="stockName" min-width="100" show-overflow-tooltip />
        <el-table-column label="代码" prop="stockCode" width="90" show-overflow-tooltip>
          <template slot-scope="{ row }">{{ row.stockCode || '—' }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="quantity" width="70" align="right">
          <template slot-scope="{ row }">{{ row.quantity == null ? '—' : row.quantity }}</template>
        </el-table-column>
        <el-table-column label="价格" width="84" align="right">
          <template slot-scope="{ row }">{{ row.price == null ? '—' : formatPrice(row.price) }}</template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="100" show-overflow-tooltip />
        <el-table-column label="" width="110" align="center" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="mini" @click="onEdit(row)">编辑</el-button>
            <el-button type="text" size="mini" style="color:#f56c6c" @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <span slot="footer">
      <el-button size="small" @click="innerVisible = false">关闭</el-button>
    </span>
  </el-dialog>
</template>

<script>
import { deleteMemo } from '../api/stockMemo'

export default {
  name: 'MemoListDialog',
  props: {
    visible: { type: Boolean, default: false },
    date: { type: String, default: '' },
    memos: { type: Array, default: () => [] }
  },
  computed: {
    innerVisible: {
      get() { return this.visible },
      set(v) { this.$emit('update:visible', v) }
    }
  },
  methods: {
    formatPrice(p) {
      if (p === null || p === undefined) return ''
      const n = Number(p)
      return Number.isNaN(n) ? p : n.toFixed(3)
    },
    onAdd() {
      this.$emit('add', { date: this.date })
    },
    onEdit(row) {
      this.$emit('edit', { record: row })
    },
    onDelete(row) {
      this.$confirm(`确认删除该 ${row.operationType === 'BUY' ? '买入' : '卖出'} ${row.stockName || row.stockCode || ''} 记录？`, '提示', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        await deleteMemo(row.id)
        this.$message.success('删除成功')
        this.$emit('deleted')
      }).catch(() => {})
    }
  }
}
</script>

<style scoped lang="scss">
.dialog-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  .count { color: #909399; font-size: 13px; }
}
.memo-table {
  max-height: 60vh;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .memo-table { max-height: 55vh; }
}
</style>
