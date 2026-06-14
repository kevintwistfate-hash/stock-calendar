<template>
  <el-dialog
    :title="record && record.id ? '编辑股票备忘' : '新增股票备忘'"
    :visible.sync="innerVisible"
    width="480px"
    :close-on-click-modal="false"
    append-to-body
    @open="onOpen"
  >
    <el-form
      ref="form"
      :model="form"
      :rules="rules"
      :label-position="isMobile ? 'top' : 'right'"
      label-width="80px"
      size="small"
    >
      <el-form-item label="日期" prop="memoDate">
        <el-date-picker
          v-model="form.memoDate"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="操作" prop="operationType">
        <el-radio-group v-model="form.operationType">
          <el-radio-button label="BUY">买入</el-radio-button>
          <el-radio-button label="SELL">卖出</el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="股票名称" prop="stockName">
        <el-input v-model.trim="form.stockName" placeholder="如 贵州茅台" maxlength="64" />
      </el-form-item>
      <el-form-item label="股票代码" prop="stockCode">
        <el-input v-model.trim="form.stockCode" placeholder="选填，如 600519" maxlength="16" clearable />
      </el-form-item>
      <el-form-item label="数量" prop="quantity">
        <el-input-number v-model="form.quantity" :min="1" :step="100" :precision="0" controls-position="right" placeholder="选填" style="width: 100%" />
      </el-form-item>
      <el-form-item label="价格" prop="price">
        <el-input-number v-model="form.price" :min="0.001" :step="0.1" :precision="3" controls-position="right" placeholder="选填" style="width: 100%" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="255" show-word-limit placeholder="可选" />
      </el-form-item>
    </el-form>

    <span slot="footer">
      <el-button size="small" @click="innerVisible = false">取消</el-button>
      <el-button size="small" type="primary" :loading="submitting" @click="submit">保存</el-button>
    </span>
  </el-dialog>
</template>

<script>
import { createMemo, updateMemo } from '../api/stockMemo'

const emptyForm = () => ({
  memoDate: '',
  stockCode: '',
  stockName: '',
  operationType: 'BUY',
  quantity: null,
  price: null,
  remark: ''
})

export default {
  name: 'MemoFormDialog',
  props: {
    visible: { type: Boolean, default: false },
    date: { type: String, default: '' },
    record: { type: Object, default: null }
  },
  data() {
    return {
      form: emptyForm(),
      submitting: false,
      isMobile: window.innerWidth < 768,
      rules: {
        memoDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
        operationType: [{ required: true, message: '请选择操作类型', trigger: 'change' }],
        stockName: [
          { required: true, message: '请输入股票名称', trigger: 'blur' },
          { max: 64, message: '长度不超过 64', trigger: 'blur' }
        ],
        stockCode: [
          { max: 16, message: '长度不超过 16', trigger: 'blur' }
        ],
        quantity: [
          {
            validator: (rule, value, cb) => {
              if (value === null || value === undefined || value === '') return cb()
              if (!Number.isInteger(value) || value < 1) return cb(new Error('数量必须为正整数'))
              cb()
            },
            trigger: 'change'
          }
        ],
        price: [
          {
            validator: (rule, value, cb) => {
              if (value === null || value === undefined || value === '') return cb()
              if (Number(value) <= 0) return cb(new Error('价格必须大于 0'))
              cb()
            },
            trigger: 'change'
          }
        ]
      }
    }
  },
  computed: {
    innerVisible: {
      get() { return this.visible },
      set(v) { this.$emit('update:visible', v) }
    }
  },
  mounted() {
    window.addEventListener('resize', this.onResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.onResize)
  },
  methods: {
    onResize() { this.isMobile = window.innerWidth < 768 },
    onOpen() {
      if (this.record && this.record.id) {
        this.form = {
          id: this.record.id,
          memoDate: this.record.memoDate,
          stockCode: this.record.stockCode || '',
          stockName: this.record.stockName || '',
          operationType: this.record.operationType,
          quantity: this.record.quantity == null ? null : this.record.quantity,
          price: this.record.price == null ? null : Number(this.record.price),
          remark: this.record.remark || ''
        }
      } else {
        this.form = { ...emptyForm(), memoDate: this.date || new Date().toISOString().slice(0, 10) }
      }
      this.$nextTick(() => {
        if (this.$refs.form) this.$refs.form.clearValidate()
      })
    },
    submit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.submitting = true
        try {
          const payload = { ...this.form }
          if (this.form.id) {
            await updateMemo(this.form.id, payload)
            this.$message.success('修改成功')
          } else {
            await createMemo(payload)
            this.$message.success('添加成功')
          }
          this.innerVisible = false
          this.$emit('saved')
        } catch (e) {
          // 拦截器已提示
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style scoped lang="scss">
@media (max-width: 768px) {
  ::v-deep .el-form-item { margin-bottom: 14px; }
  ::v-deep .el-button { min-height: 36px; }
}
</style>
