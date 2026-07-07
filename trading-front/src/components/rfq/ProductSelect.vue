<template>
  <el-select
    :model-value="modelValue"
    @update:model-value="emit('update:modelValue', $event)"
    placeholder="请选择商品"
    filterable
    remote
    :remote-method="searchProducts"
    :loading="loading"
    style="width:100%"
    value-key="id"
  >
    <el-option v-for="p in products" :key="p.id" :label="`${p.productName} (${p.productCode}) - ${p.specification || ''}`" :value="p.id" />
  </el-select>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getProductList } from '@/api/common'
import type { ProductInfo } from '@/types'

const props = defineProps<{ modelValue: number | null }>()
const emit = defineEmits(['update:modelValue'])

const loading = ref(false)
const products = ref<ProductInfo[]>([])

async function searchProducts(keyword: string) {
  loading.value = true
  try {
    const { data: res } = await getProductList(keyword)
    products.value = res.data || []
  } finally { loading.value = false }
}

onMounted(() => searchProducts(''))
</script>
