<template>
  <div class="page" v-loading="loading">
    <el-card v-if="detail">
      <template #header>
        <div class="card-header">
          <span>询价详情 - {{ detail.rfqNo }}</span>
          <div>
            <el-button v-if="detail.status === 'SENT' && userStore.isSeller()"
                       type="primary" @click="$router.push(`/rfq/${detail.id}/quote/create`)">
              立即报价
            </el-button>
            <el-popconfirm v-if="detail.status === 'SENT' && userStore.isBuyer()"
                           title="确定取消该询价?" @confirm="handleCancel">
              <template #reference>
                <el-button type="danger">取消询价</el-button>
              </template>
            </el-popconfirm>
            <el-button @click="$router.back()">返回</el-button>
          </div>
        </div>
      </template>

      <!-- Info sections -->
      <el-descriptions :column="2" border>
        <el-descriptions-item label="询价单编号">{{ detail.rfqNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <StatusTag :status="detail.status" :name="detail.statusName" />
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="需求方">{{ detail.buyerCompanyName }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detail.buyerContactName }} {{ detail.buyerContactPhone }}</el-descriptions-item>
        <el-descriptions-item label="商品">{{ detail.productName }} ({{ detail.productCode }})</el-descriptions-item>
        <el-descriptions-item label="规格">{{ detail.specification }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detail.quantity }} {{ detail.unit }}</el-descriptions-item>
        <el-descriptions-item label="报价方式">{{ detail.pricingMethodName }}<span v-if="detail.referenceMarket"> ({{ detail.referenceMarket }})</span></el-descriptions-item>
        <el-descriptions-item label="结算方式">{{ detail.settlementMethodName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式">{{ detail.paymentMethodName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交货地址">
          {{ detail.deliveryProvince }}{{ detail.deliveryCity }}{{ detail.deliveryDistrict }} {{ detail.deliveryAddress }}
        </el-descriptions-item>
        <el-descriptions-item label="交货截止">{{ detail.deliveryDeadline || '-' }}</el-descriptions-item>
        <el-descriptions-item label="有效期">{{ detail.validUntil }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createdTime }}</el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- Recipients -->
      <el-divider content-position="left">收件供应商</el-divider>
      <el-table :data="detail.recipients" border size="small">
        <el-table-column prop="supplierCompanyName" label="供应商" />
        <el-table-column label="已查看" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.viewed ? 'success' : 'info'" size="small">
              {{ row.viewed ? '已查看' : '未查看' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewedTime" label="查看时间" width="170" />
      </el-table>

      <!-- Attachments -->
      <template v-if="detail.attachments?.length">
        <el-divider content-position="left">
          <el-icon><Paperclip /></el-icon> 附件 ({{ detail.attachments.length }})
        </el-divider>
        <div class="attachment-list">
          <div v-for="a in detail.attachments" :key="a.id" class="attachment-item">
            <div class="att-icon">
              <el-icon :size="24" :color="getFileColor(a.fileName)">
                <component :is="getFileIcon(a.fileName)" />
              </el-icon>
            </div>
            <div class="att-info">
              <span class="att-name">{{ a.fileName }}</span>
              <span class="att-size">{{ formatSize(a.fileSize) }}</span>
            </div>
            <div class="att-actions">
              <el-button size="small" type="primary" plain @click="previewFile(a)">
                <el-icon><View /></el-icon> 预览
              </el-button>
              <el-button size="small" type="success" plain @click="downloadFile(a)">
                <el-icon><Download /></el-icon> 下载
              </el-button>
            </div>
          </div>
        </div>
      </template>

      <!-- Image Preview Dialog -->
      <el-dialog v-model="previewVisible" title="预览" width="80%" destroy-on-close>
        <div style="text-align:center">
          <img v-if="isImage" :src="previewUrl" style="max-width:100%;max-height:70vh" />
          <iframe v-else-if="isPdf" :src="previewUrl" style="width:100%;height:70vh;border:none" />
          <div v-else style="padding:40px;color:#909399">
            <el-icon :size="60"><Document /></el-icon>
            <p>不支持在线预览，请下载后查看</p>
            <el-button type="primary" @click="downloadCurrent">下载文件</el-button>
          </div>
        </div>
      </el-dialog>

      <!-- Quotes -->
      <template v-if="userStore.isBuyer()">
        <el-divider content-position="left">
          <span>收到的报价 ({{ detail.quotes?.length || 0 }})</span>
        </el-divider>
        <el-table v-if="detail.quotes?.length" :data="detail.quotes" border stripe>
          <el-table-column prop="quoteNo" label="报价编号" width="170" />
          <el-table-column prop="supplierCompanyName" label="供应商" width="180" />
          <el-table-column prop="unitPrice" label="单价" width="120" sortable />
          <el-table-column prop="totalPrice" label="总价" width="140" sortable />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="报价时间" width="170" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 'SENT'" size="small" type="success"
                         @click="handleAccept(row)">接受</el-button>
              <el-button v-if="row.status === 'SENT'" size="small" type="danger"
                         @click="handleReject(row)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无报价" />
      </template>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRfqDetail, cancelRfq } from '@/api/rfq'
import { acceptQuote, rejectQuote } from '@/api/quote'
import axios from 'axios'
import { useUserStore } from '@/stores/user'
import StatusTag from '@/components/rfq/StatusTag.vue'
import type { RfqDetailVO } from '@/types'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const detail = ref<RfqDetailVO>()

async function loadData() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const { data: res } = await getRfqDetail(id)
    detail.value = res.data
  } finally { loading.value = false }
}

async function handleCancel() {
  const id = Number(route.params.id)
  try { await cancelRfq(id); ElMessage.success('已取消'); loadData() } catch {}
}

async function handleAccept(quote: any) {
  try {
    await ElMessageBox.confirm('确定接受该报价? 接受后其他报价将自动拒绝。', '确认', { type: 'warning' })
    await acceptQuote(quote.id)
    ElMessage.success('报价已接受')
    loadData()
  } catch {}
}

async function handleReject(quote: any) {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝报价', { inputType: 'textarea' })
    await rejectQuote(quote.id, value || '')
    ElMessage.success('已拒绝')
    loadData()
  } catch {}
}

function formatSize(bytes: number): string {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1048576).toFixed(1) + ' MB'
}

function getFileIcon(fileName: string): string {
  const ext = (fileName || '').split('.').pop()?.toLowerCase() || ''
  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)) return 'PictureFilled'
  if (ext === 'pdf') return 'Document'
  if (['doc', 'docx'].includes(ext)) return 'Document'
  if (['xls', 'xlsx'].includes(ext)) return 'Grid'
  if (ext === 'zip') return 'FolderOpened'
  return 'Document'
}

function getFileColor(fileName: string): string {
  const ext = (fileName || '').split('.').pop()?.toLowerCase() || ''
  if (['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)) return '#e6a23c'
  if (ext === 'pdf') return '#f56c6c'
  if (['doc', 'docx'].includes(ext)) return '#409eff'
  if (['xls', 'xlsx'].includes(ext)) return '#67c23a'
  return '#909399'
}

// Preview
const previewVisible = ref(false)
const previewUrl = ref('')
const isImage = ref(false)
const isPdf = ref(false)
let currentPreviewId = 0

function getAuthHeaders() {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
}

async function previewFile(att: any) {
  currentPreviewId = att.id
  const ext = att.fileName?.split('.').pop()?.toLowerCase() || ''
  isImage.value = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp'].includes(ext)
  isPdf.value = ext === 'pdf'
  previewVisible.value = true

  // Fetch file with auth and create blob URL for preview
  try {
    const resp = await axios.get(`/api/v1/file/${att.id}/preview`, {
      headers: getAuthHeaders(),
      responseType: 'blob'
    })
    const blob = resp.data
    if (previewUrl.value && previewUrl.value.startsWith('blob:')) {
      URL.revokeObjectURL(previewUrl.value)
    }
    previewUrl.value = URL.createObjectURL(blob)
  } catch {
    previewUrl.value = ''
  }
}

async function downloadFile(att: any) {
  try {
    const resp = await axios.get(`/api/v1/file/${att.id}/download`, {
      headers: getAuthHeaders(),
      responseType: 'blob'
    })
    const blob = resp.data
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = att.fileName
    a.click()
    URL.revokeObjectURL(url)
  } catch {
    ElMessage.error('下载失败')
  }
}

function downloadCurrent() {
  if (currentPreviewId) {
    downloadFile({ id: currentPreviewId, fileName: 'file' })
  }
}

onMounted(loadData)
</script>

<style scoped>
.page { width: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }

.attachment-list { display: flex; flex-direction: column; gap: 8px; }
.attachment-item {
  display: flex; align-items: center; gap: 14px;
  padding: 12px 16px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  border: 1px solid var(--el-border-color-light);
  transition: box-shadow 0.2s, background 0.3s, border-color 0.3s;
}
.attachment-item:hover { box-shadow: 0 2px 8px var(--el-box-shadow-light); }
.att-icon {
  width: 44px; height: 44px; display: flex; align-items: center; justify-content: center;
  background: var(--el-fill-color);
  border-radius: 8px; flex-shrink: 0;
  transition: background 0.3s;
}
.att-info { flex: 1; min-width: 0; }
.att-name {
  display: block; font-weight: 500; font-size: 14px;
  color: var(--el-text-color-primary);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.att-size { font-size: 12px; color: var(--el-text-color-secondary); margin-top: 2px; }
.att-actions { display: flex; gap: 6px; flex-shrink: 0; }
</style>
