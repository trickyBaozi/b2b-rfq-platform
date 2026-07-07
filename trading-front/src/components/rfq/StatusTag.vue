<template>
  <el-tag :type="tagType" size="small">{{ displayName }}</el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  status: string
  name?: string
}>()

const displayName = computed(() => props.name || getStatusName(props.status))

const tagType = computed(() => {
  switch (props.status) {
    case 'DRAFT': return 'info'
    case 'SENT': return 'warning'
    case 'ACCEPTED': return 'success'
    case 'CANCELLED': case 'REJECTED': case 'EXPIRED': return 'danger'
    default: return 'info'
  }
})

function getStatusName(status: string): string {
  const map: Record<string, string> = {
    DRAFT: '草稿', SENT: '已发送', ACCEPTED: '已接受/被接受',
    CANCELLED: '已取消', EXPIRED: '已过期', REJECTED: '被拒绝'
  }
  return map[status] || status
}
</script>
