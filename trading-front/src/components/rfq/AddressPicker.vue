<template>
  <el-cascader
    :model-value="modelValue ? [modelValue.province, modelValue.city, modelValue.district] : []"
    :options="options"
    :props="{ value: 'label', label: 'label' }"
    placeholder="请选择省/市/区"
    clearable
    style="width:100%"
    @update:model-value="handleChange"
  />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const props = defineProps<{ modelValue: { province: string; city: string; district: string } }>()
const emit = defineEmits(['update:modelValue'])

const options = ref<any[]>([])

// Simplified city data (you can replace with real data API)
const cityData = [
  { label: '上海市', children: [{ label: '上海市', children: [{ label: '宝山区' }, { label: '浦东新区' }, { label: '嘉定区' }] }] },
  { label: '浙江省', children: [
    { label: '杭州市', children: [{ label: '余杭区' }, { label: '萧山区' }, { label: '西湖区' }] },
    { label: '宁波市', children: [{ label: '鄞州区' }, { label: '海曙区' }, { label: '北仑区' }] }
  ]},
  { label: '江苏省', children: [
    { label: '南京市', children: [{ label: '建邺区' }, { label: '鼓楼区' }, { label: '江宁区' }] },
    { label: '苏州市', children: [{ label: '工业园区' }, { label: '吴中区' }, { label: '相城区' }] }
  ]},
  { label: '广东省', children: [
    { label: '佛山市', children: [{ label: '南海区' }, { label: '顺德区' }, { label: '禅城区' }] },
    { label: '广州市', children: [{ label: '天河区' }, { label: '越秀区' }, { label: '番禺区' }] }
  ]}
]

function handleChange(val: string[]) {
  if (val && val.length === 3) {
    emit('update:modelValue', { province: val[0], city: val[1], district: val[2] })
  } else {
    emit('update:modelValue', { province: '', city: '', district: '' })
  }
}

onMounted(() => { options.value = cityData })
</script>
