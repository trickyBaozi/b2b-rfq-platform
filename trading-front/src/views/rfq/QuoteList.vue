<template>
  <div class="page">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>报价列表</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>

      <el-table :data="quotes" border stripe>
        <el-table-column prop="quoteNo" label="报价编号" width="170" />
        <el-table-column prop="supplierCompanyName" label="供应商" width="180" />
        <el-table-column prop="unitPrice" label="单价" width="120" sortable>
          <template #default="{ row }">{{ row.unitPrice?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="140" sortable>
          <template #default="{ row }">{{ row.totalPrice?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="报价方式" width="90">
          <template #default="{ row }">{{ row.pricingMethod === 'FIXED_PRICE' ? '固定价' : '升贴水' }}</template>
        </el-table-column>
        <el-table-column label="结算" width="90">
          <template #default="{ row }">{{ row.settlementMethodName || '-' }}</template>
        </el-table-column>
        <el-table-column label="付款" width="90">
          <template #default="{ row }">{{ row.paymentMethodName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="deliveryTime" label="交货时间" width="170" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag :status="row.status" :name="row.statusName" />
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="报价时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'SENT'" size="small" type="success"
                       @click="$emit('accept', row)">接受</el-button>
            <el-button v-if="row.status === 'SENT'" size="small" type="danger"
                       @click="$emit('reject', row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && quotes.length === 0" description="暂无报价" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getQuotesForRfq } from '@/api/rfq'
import StatusTag from '@/components/rfq/StatusTag.vue'
import type { QuoteListVO } from '@/types'

const route = useRoute()
const loading = ref(false)
const quotes = ref<QuoteListVO[]>([])

onMounted(async () => {
  loading.value = true
  try {
    const rfqId = Number(route.params.rfqId)
    const { data: res } = await getQuotesForRfq(rfqId)
    quotes.value = res.data || []
  } finally { loading.value = false }
})
</script>

<style scoped>
.page { max-width: 1400px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
