<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的询价</span>
          <el-button type="primary" @click="$router.push('/rfq/create')">创建询价</el-button>
        </div>
      </template>

      <!-- Search -->
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="标题/编号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:130px">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发送" value="SENT" />
            <el-option label="已接受" value="ACCEPTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- Table -->
      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="rfqNo" label="编号" width="180" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="productName" label="商品" width="120" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unit" label="单位" width="60" />
        <el-table-column label="报价方式" width="90">
          <template #default="{ row }">{{ row.pricingMethodName }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <StatusTag :status="row.status" :name="row.statusName" />
          </template>
        </el-table-column>
        <el-table-column prop="quoteCount" label="报价数" width="80" align="center" />
        <el-table-column prop="createdTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="$router.push(`/rfq/${row.id}`)">详情</el-button>
            <template v-if="row.status === 'DRAFT'">
              <el-button size="small" type="warning" @click="$router.push(`/rfq/${row.id}/edit`)">编辑</el-button>
              <el-button size="small" type="success" @click="handleSend(row)">发送</el-button>
              <el-popconfirm title="确定删除?" @confirm="handleDelete(row)">
                <template #reference>
                  <el-button size="small" type="danger">删除</el-button>
                </template>
              </el-popconfirm>
            </template>
            <template v-if="row.status === 'SENT'">
              <el-popconfirm title="确定取消?" @confirm="handleCancel(row)">
                <template #reference>
                  <el-button size="small" type="danger">取消</el-button>
                </template>
              </el-popconfirm>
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
import { getMyRfqList, sendRfq, cancelRfq, deleteRfq } from '@/api/rfq'
import StatusTag from '@/components/rfq/StatusTag.vue'
import type { RfqListVO } from '@/types'

const loading = ref(false)
const list = ref<RfqListVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })

async function loadData() {
  loading.value = true
  try {
    const { data: res } = await getMyRfqList(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally { loading.value = false }
}

function search() { query.pageNum = 1; loadData() }
function reset() { query.keyword = ''; query.status = ''; search() }

async function handleSend(row: RfqListVO) {
  try {
    await sendRfq(row.id)
    ElMessage.success('发送成功')
    loadData()
  } catch {}
}

async function handleCancel(row: RfqListVO) {
  try {
    await cancelRfq(row.id)
    ElMessage.success('已取消')
    loadData()
  } catch {}
}

async function handleDelete(row: RfqListVO) {
  try {
    await deleteRfq(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch {}
}

onMounted(loadData)
</script>

<style scoped>
.page { max-width: 1400px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
