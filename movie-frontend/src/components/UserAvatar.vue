<template>
  <div class="avatar-container">
    <el-upload
      class="avatar-uploader"
      :show-file-list="false"
      :auto-upload="false"
      :on-change="handleChange"
      accept="image/*"
    >
      <img v-if="avatar || localAvatar" :src="avatar || localAvatar" class="avatar" />
      <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
    </el-upload>
    <div class="upload-tip" v-if="!avatar && !localAvatar">点击上传头像</div>
    <el-button v-if="localAvatar" type="primary" size="small" @click="handleUpload" :loading="loading" style="margin-top: 10px">
      保存头像
    </el-button>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getUserInfo, uploadUserAvatar } from '../api'

const props = defineProps({
  modelValue: String
})

const emit = defineEmits(['update:modelValue'])

const avatar = ref('')
const localAvatar = ref('')
const loading = ref(false)
const tempFile = ref(null)

onMounted(async () => {
  avatar.value = props.modelValue || ''
})

watch(() => props.modelValue, (val) => {
  avatar.value = val || ''
})

const handleChange = (file) => {
  const isImage = file.raw.type.startsWith('image/')
  const isLt2M = file.raw.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return
  }

  tempFile.value = file.raw
  localAvatar.value = URL.createObjectURL(file.raw)
}

const handleUpload = async () => {
  if (!tempFile.value) {
    ElMessage.warning('请选择图片')
    return
  }

  loading.value = true
  try {
    const formData = new FormData()
    formData.append('file', tempFile.value)
    
    const res = await uploadUserAvatar(formData)
    if (res.success) {
      ElMessage.success('头像上传成功')
      avatar.value = res.url
      localAvatar.value = ''
      tempFile.value = null
      emit('update:modelValue', res.url)
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
}

.avatar-uploader {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px dashed rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  background: rgba(255, 255, 255, 0.02);
  position: relative;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  animation: avatarPulse 4s ease-in-out infinite;
}

@keyframes avatarPulse {
  0%, 100% {
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  }
  50% {
    box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
  }
}

.avatar-uploader::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.1));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-uploader:hover {
  border-color: rgba(102, 126, 234, 0.8);
  transform: scale(1.05);
  background: rgba(102, 126, 234, 0.05);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.4);
}

.avatar-uploader:hover::before {
  opacity: 1;
}

.avatar-uploader .avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.avatar-uploader:hover .avatar {
  transform: scale(1.1);
}

.avatar-uploader-icon {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.avatar-uploader:hover .avatar-uploader-icon {
  color: rgba(102, 126, 234, 0.8);
  transform: scale(1.1);
}

.upload-tip {
  margin-top: 18px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  font-weight: 600;
  text-align: center;
  animation: fadeInUp 0.5s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  font-weight: 700;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.5);
  transform: translateY(-2px);
}

:deep(.el-button--primary:active) {
  transform: translateY(0);
}

:deep(.el-button) {
  border: none;
}

:deep(.el-button--primary.is-loading) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
</style>
