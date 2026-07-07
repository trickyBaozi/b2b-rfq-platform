<template>
  <div class="page">
    <el-card>
      <template #header><span>我的报价</span></template>

      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="报价类型">
          <el-select v-model="query.quoteType" placeholder="全部" clearable style="width:130px">
            <el-option label="询价响应报价" value="RFQ_RESPONSE" />
            <el-option label="主动报价" value="PROACTIVE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发送" value="SENT" />
            <el-option label="被接受" value="ACCEPTED" />
            <el-option label="被拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="quoteNo" label="报价编号" width="180" />
        <el-table-column label="类型" width="110">
          <template #default="{ row }">{{ row.quoteTypeName }}</template>
        </el-table-column>
        <el-table-column prop="rfqTitle" label="关联询价" min-width="180" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品" width="120" />
        <el-table-column prop="buyerCompanyName" label="需求方" width="180" />
        <el-table-column label="单价" width="110">
          <template #default="{ row }">{{ row.unitPrice?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="总价" width="130">
          <template #default="{ row }">{{ row.totalPrice?.toLocaleString() }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag :status="row.status" :name="row.statusName" />
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'DRAFT'">
              <el-button size="small" type="success" @click="handleSend(row)">发送</el-button>
              <el-popconfirm title="确定删除?" @confirm="handleDelete(row)">
                <template #reference>
                  <el-button size="small" type="danger">删除</el-button>
                </template>
              </el-popconfirm>
            </template>
            <template v-else>
              <span style="color:#909399">-</span>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total" :page-sizes="[10,20,50]"
        layout="total,sizes,prev,pager,next,jumper"
        @change="loadData" style="margin-top:16px;justify-content:flex-end" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyQuoteList, sendQuote, deleteQuote } from '@/api/quote'
import StatusTag from '@/components/rfq/StatusTag.vue'
import type { QuoteListVO } from '@/types'

const loading = ref(false)
const list = ref<QuoteListVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, quoteType: '', status: '' })

async function loadData() {
  loading.value = true
  try {
    const { data: res } = await getMyQuoteList(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function search() { query.pageNum = 1; loadData() }
function reset() { query.quoteType = ''; query.status = ''; search() }

async function handleSend(row: QuoteListVO) {
  try {
    await sendQuote(row.id)
    ElMessage.success('发送成功')
    loadData()
  } catch {}
}

async function handleDelete(row: QuoteListVO) {
  try {
    await deleteQuote(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch {}
}

onMounted(loadData)
</script>

<style scoped>
.page { max-width: 1400px; }
</style>
