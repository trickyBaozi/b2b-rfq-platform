<template>
  <el-select
    :model-value="modelValue"
    @update:model-value="emit('update:modelValue', $event)"
    placeholder="请选择供应商"
    multiple
    filterable
    remote
    :remote-method="searchSuppliers"
    :loading="loading"
    style="width:100%"
    value-key="id"
  >
    <el-option v-for="s in suppliers" :key="s.id" :label="`${s.realName} - ${s.companyName}`" :value="s.id" />
  </el-select>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getSupplierUsers } from '@/api/common'

const props = defineProps<{ modelValue: number[] }>()
const emit = defineEmits(['update:modelValue'])

const loading = ref(false)
const suppliers = ref<any[]>([])

async function searchSuppliers(keyword: string) {
  loading.value = true
  try {
    const { data: res } = await getSupplierUsers(keyword)
    suppliers.value = res.data || []
  } finally { loading.value = false }
}

onMounted(() => searchSuppliers(''))
</script>
