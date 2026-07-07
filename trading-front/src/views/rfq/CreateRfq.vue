<template>
  <div class="page">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑询价' : '创建询价' }}</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" size="default"
               style="max-width:800px">
        <!-- 基本信息 -->
        <el-divider content-position="left">基本信息</el-divider>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入询价标题" />
        </el-form-item>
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

        <!-- 价格条款 -->
        <el-divider content-position="left">价格条款</el-divider>
        <el-form-item label="报价方式" prop="pricingMethod">
          <el-radio-group v-model="form.pricingMethod">
            <el-radio value="FIXED_PRICE">固定价</el-radio>
            <el-radio value="PREMIUM_DISCOUNT">升贴水</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.pricingMethod === 'PREMIUM_DISCOUNT'" label="参考盘" prop="referenceMarket">
          <el-input v-model="form.referenceMarket" placeholder="如：上海有色网0#锌均价" />
        </el-form-item>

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

        <!-- 交货信息 -->
        <el-divider content-position="left">交货信息</el-divider>
        <el-form-item label="交货地址">
          <AddressPicker v-model="addressData" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="form.deliveryAddress" placeholder="详细地址" />
        </el-form-item>
        <el-form-item label="交货截止时间">
          <el-date-picker v-model="form.deliveryDeadline" type="datetime" placeholder="选择日期"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>

        <!-- 其他 -->
        <el-divider content-position="left">其他信息</el-divider>
        <el-form-item label="有效期" prop="validUntil">
          <el-date-picker v-model="form.validUntil" type="datetime" placeholder="选择日期"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="补充说明" />
        </el-form-item>

        <!-- 供应商 -->
        <el-divider content-position="left">收件方</el-divider>
        <el-form-item label="选择供应商" prop="supplierIds">
          <SupplierSelect v-model="form.supplierIds" />
        </el-form-item>

        <!-- 附件 -->
        <el-divider content-position="left">附件</el-divider>
        <el-form-item label="上传附件">
          <FileUpload v-model="form.attachmentIds" />
        </el-form-item>

        <el-form-item>
          <el-button size="large" :loading="submitting" @click="handleSubmit(false)">
            {{ isEdit ? '保存修改' : '保存草稿' }}
          </el-button>
          <el-button v-if="!isEdit" type="primary" size="large" :loading="submitting" @click="handleSubmit(true)">
            保存并发送
          </el-button>
          <el-button size="large" @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createRfq, updateRfq, getRfqDetail, sendRfq } from '@/api/rfq'
import ProductSelect from '@/components/rfq/ProductSelect.vue'
import SupplierSelect from '@/components/rfq/SupplierSelect.vue'
import AddressPicker from '@/components/rfq/AddressPicker.vue'
import FileUpload from '@/components/rfq/FileUpload.vue'
import type { FormInstance } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const isEdit = ref(false)
const editId = ref<number>()

const form = reactive<any>({
  title: '',
  productId: null,
  quantity: null,
  unit: '吨',
  pricingMethod: 'FIXED_PRICE',
  referenceMarket: '',
  settlementMethod: '',
  paymentMethod: '',
  deliveryAddress: '',
  deliveryDeadline: '',
  validUntil: '',
  description: '',
  supplierIds: [],
  attachmentIds: []
})

const addressData = reactive({ province: '', city: '', district: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
  pricingMethod: [{ required: true, message: '请选择报价方式', trigger: 'change' }],
  referenceMarket: [{
    validator: (_rule: any, value: string, cb: any) => {
      if (form.pricingMethod === 'PREMIUM_DISCOUNT' && !value) {
        cb(new Error('升贴水报价必须填写参考盘'))
      } else cb()
    }, trigger: 'blur'
  }],
  validUntil: [{ required: true, message: '请选择有效期', trigger: 'change' }],
  supplierIds: [{
    validator: (_rule: any, value: number[], cb: any) => {
      if (!value || value.length === 0) cb(new Error('请至少选择一个供应商'))
      else cb()
    }, trigger: 'change'
  }]
}

onMounted(async () => {
  const id = route.params.id
  if (id && route.path.includes('/edit')) {
    isEdit.value = true
    editId.value = Number(id)
    try {
      const { data: res } = await getRfqDetail(editId.value)
      const d = res.data
      Object.assign(form, {
        title: d.title,
        productId: d.productId,
        quantity: d.quantity,
        unit: d.unit,
        pricingMethod: d.pricingMethod,
        referenceMarket: d.referenceMarket,
        settlementMethod: d.settlementMethod,
        paymentMethod: d.paymentMethod,
        deliveryAddress: d.deliveryAddress,
        deliveryDeadline: d.deliveryDeadline,
        validUntil: d.validUntil,
        description: d.description,
        supplierIds: d.recipients?.map((r: any) => r.supplierId) || [],
        attachmentIds: d.attachments?.map((a: any) => a.id) || []
      })
      addressData.province = d.deliveryProvince || ''
      addressData.city = d.deliveryCity || ''
      addressData.district = d.deliveryDistrict || ''
    } catch { ElMessage.error('加载数据失败') }
  }
})

async function handleSubmit(andSend: boolean) {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  const payload = {
    ...form,
    deliveryProvince: addressData.province,
    deliveryCity: addressData.city,
    deliveryDistrict: addressData.district,
    deliveryDeadline: form.deliveryDeadline || undefined,
    validUntil: form.validUntil || undefined
  }

  submitting.value = true
  try {
    if (isEdit.value && editId.value) {
      await updateRfq(editId.value, payload)
      ElMessage.success('修改成功')
    } else {
      const { data: res } = await createRfq(payload)
      const rfqId = res.data.id
      if (andSend && rfqId) {
        await sendRfq(rfqId)
        ElMessage.success('询价单已保存并发送')
      } else {
        ElMessage.success('询价单已保存为草稿')
      }
    }
    router.push('/rfq/my')
  } catch {} finally { submitting.value = false }
}
</script>

<style scoped>
.page { max-width: 1000px; }
</style>
