<template>
  <div>
    <el-upload
      :auto-upload="true"
      :http-request="customUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-remove="handleRemove"
      :file-list="fileList"
      :before-upload="beforeUpload"
      list-type="text"
      multiple
      drag
      action="#"
    >
      <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
      <div class="el-upload__text">拖拽文件到此处或 <em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip">支持 jpg/png/pdf/doc/xlsx 等格式，单个文件不超过20MB</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadFile } from '@/api/file'

const props = defineProps<{ modelValue: number[] }>()
const emit = defineEmits(['update:modelValue'])

const fileList = ref<any[]>([])
const uploadedIds = ref<number[]>(Array.isArray(props.modelValue) ? [...props.modelValue] : [])

function beforeUpload(file: File) {
  const allowed = ['jpg', 'jpeg', 'png', 'gif', 'pdf', 'doc', 'docx', 'xls', 'xlsx', 'zip']
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  if (!allowed.includes(ext)) {
    ElMessage.error('不支持的文件格式: .' + ext + '，允许格式: ' + allowed.join(', '))
    return false
  }
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过20MB，当前文件: ' + (file.size / 1024 / 1024).toFixed(1) + 'MB')
    return false
  }
  return true
}

async function customUpload(options: any) {
  try {
    const { data: res } = await uploadFile(options.file, 'RFQ')
    if (res.code === 200 && res.data) {
      uploadedIds.value.push(res.data.id)
      emit('update:modelValue', [...uploadedIds.value])
      options.onSuccess(res.data, options.file)
    } else {
      options.onError(new Error(res.message || '上传失败'))
    }
  } catch (e: any) {
    ElMessage.error('文件上传失败: ' + (e?.message || '网络错误'))
    options.onError(e)
  }
}

function handleSuccess(response: any, file: any) {
  ElMessage.success(file.name + ' 上传成功')
  fileList.value.push({ name: file.name, uid: file.uid })
}

function handleError(err: any, file: any) {
  ElMessage.error(file.name + ' 上传失败')
}

function handleRemove(_file: any) {
  // Remove from uploaded IDs when file is removed from list
}
</script>
