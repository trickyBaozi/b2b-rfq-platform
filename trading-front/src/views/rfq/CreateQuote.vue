<template>
  <div class="page">
    <el-card>
      <template #header>
        <span>{{ isProactive ? '主动报价' : (rfqTitle ? '报价 - ' + rfqTitle : '报价') }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width:800px">
        <!-- 报价类型 -->
        <template v-if="isProactive">
          <el-divider content-position="left">报价对象</el-divider>
          <el-form-item label="需求方" prop="buyerId">
            <el-select v-model="form.buyerId" placeholder="请选择需求方" filterable style="width:100%">
              <el-option v-for="c in buyerList" :key="c.id" :label="`${c.realName} - ${c.companyName}`" :value="c.id" />
            </el-select>
          </el-form-item>
        </template>
        <template v-else>
          <el-form-item label="询价单">
            <el-input :model-value="rfqTitle" disabled />
          </el-form-item>
        </template>

        <!-- 商品与价格 -->
        <el-divider content-position="left">商品与价格</el-divider>
        <el-form-item label="商品" prop="productId">
          <ProductSelect v-model="form.productId" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="0.0001" :precision="4" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="如：吨" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="报价方式" prop="pricingMethod">
          <el-radio-group v-model="form.pricingMethod">
            <el-radio value="FIXED_PRICE">固定价</el-radio>
            <el-radio value="PREMIUM_DISCOUNT">升贴水</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="单价" prop="unitPrice">
          <el-input-number v-model="form.unitPrice" :min="0.01" :precision="2" style="width:200px" />
          <span style="margin-left:8px;color:#909399">总价: {{ totalPrice.toLocaleString() }}</span>
        </el-form-item>

        <template v-if="form.pricingMethod === 'PREMIUM_DISCOUNT'">
          <el-form-item label="参考盘" prop="referenceMarket">
            <el-input v-model="form.referenceMarket" placeholder="如：上海有色网0#锌均价" />
          </el-form-item>
          <el-row>
            <el-col :span="12">
              <el-form-item label="参考盘价格">
                <el-input-number v-model="form.referencePrice" :min="0" :precision="2" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="升贴水金额">
                <el-input-number v-model="form.premiumDiscount" :precision="2" style="width:100%" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <!-- 交易条件 -->
        <el-divider content-position="left">交易条件</el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="结算方式">
              <el-select v-model="form.settlementMethod" placeholder="请选择" clearable style="width:100%">
                <el-option label="现款" value="CASH" />
                <el-option label="赊销30天" value="CREDIT_30" />
                <el-option label="赊销60天" value="CREDIT_60" />
                <el-option label="承兑汇票" value="ACCEPTANCE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="付款方式">
              <el-select v-model="form.paymentMethod" placeholder="请选择" clearable style="width:100%">
                <el-option label="电汇预付" value="TT_ADVANCE" />
                <el-option label="款到交单" value="TT_AGAINST_DOCS" />
                <el-option label="即期信用证" value="LC_SIGHT" />
                <el-option label="90天信用证" value="LC_90" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="交货时间">
          <el-date-picker v-model="form.deliveryTime" type="datetime" placeholder="选择日期"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>

        <!-- 其他 -->
        <el-divider content-position="left">其他信息</el-divider>
        <el-form-item label="有效期" prop="validUntil">
          <el-date-picker v-model="form.validUntil" type="datetime" placeholder="选择日期"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="附件">
          <FileUpload v-model="form.attachmentIds" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
            提交报价
          </el-button>
          <el-button size="large" @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createQuoteForRfq, createProactiveQuote } from '@/api/quote'
import { getRfqDetail } from '@/api/rfq'
import { getBuyerUsers } from '@/api/common'
import ProductSelect from '@/components/rfq/ProductSelect.vue'
import FileUpload from '@/components/rfq/FileUpload.vue'
import type { FormInstance } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const buyerList = ref<any[]>([])

const rfqId = route.params.rfqId ? Number(route.params.rfqId) : null
const isProactive = route.path.includes('/proactive/')
const rfqTitle = ref('')

const form = reactive<any>({
  buyerId: null,
  productId: null,
  quantity: null,
  unit: '吨',
  unitPrice: null,
  pricingMethod: 'FIXED_PRICE',
  premiumDiscount: null,
  referenceMarket: '',
  referencePrice: null,
  settlementMethod: '',
  paymentMethod: '',
  deliveryTime: '',
  validUntil: '',
  description: '',
  attachmentIds: []
})

const totalPrice = computed(() => {
  if (!form.quantity || !form.unitPrice) return 0
  return form.quantity * form.unitPrice
})

const rules = {
  buyerId: isProactive ? [{ required: true, message: '请选择需求方', trigger: 'change' }] : [],
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  unitPrice: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  pricingMethod: [{ required: true, message: '请选择报价方式', trigger: 'change' }],
  referenceMarket: [{
    validator: (_rule: any, value: string, cb: any) => {
      if (form.pricingMethod === 'PREMIUM_DISCOUNT' && !value) {
        cb(new Error('升贴水报价必须填写参考盘'))
      } else cb()
    }, trigger: 'blur'
  }],
  validUntil: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

onMounted(async () => {
  if (isProactive) {
    const { data } = await getBuyerUsers()
    buyerList.value = data.data || []
  }
  if (rfqId) {
    try {
      const { data: res } = await getRfqDetail(rfqId)
      const d = res.data
      rfqTitle.value = d.title
      form.productId = d.productId
      form.quantity = d.quantity
      form.unit = d.unit
      form.pricingMethod = d.pricingMethod
      form.referenceMarket = d.referenceMarket || ''
    } catch { ElMessage.error('加载询价信息失败') }
  }
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  const payload = {
    ...form,
    buyerId: isProactive ? form.buyerId : undefined,
    deliveryTime: form.deliveryTime || undefined,
    validUntil: form.validUntil || undefined
  }

  submitting.value = true
  try {
    if (isProactive) {
      await createProactiveQuote(payload)
    } else {
      await createQuoteForRfq(rfqId!, payload)
    }
    ElMessage.success('报价提交成功')
    router.push('/quote/my')
  } catch {} finally { submitting.value = false }
}
</script>

<style scoped>
.page { max-width: 1000px; }
</style>
