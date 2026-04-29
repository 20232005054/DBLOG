<template>
  <div class="comment-form">
    <h3 class="form-title">{{ replyTo ? `回复 @${replyTo.nickname}` : '发表评论' }}</h3>
    
    <el-form :model="form" :rules="rules" ref="formRef">
      <el-form-item prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          placeholder="说点什么吧..."
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <div class="form-actions">
        <el-button v-if="replyTo" @click="$emit('cancel')">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ loading ? '提交中...' : '提交评论' }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  replyTo: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['submit', 'cancel'])

const formRef = ref(null)
const form = reactive({
  content: ''
})

const rules = {
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' },
    { min: 1, max: 500, message: '评论内容长度在 1 到 500 个字符', trigger: 'blur' }
  ]
}

const handleSubmit = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      emit('submit', {
        content: form.content,
        parentId: props.replyTo?.id || null
      })
      // 提交成功后清空表单
      form.content = ''
    } else {
      ElMessage.warning('请填写完整的评论内容')
    }
  })
}

// 暴露重置方法
defineExpose({
  reset: () => {
    form.content = ''
    formRef.value?.resetFields()
  }
})
</script>

<style scoped lang="scss">
.comment-form {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 30px;

  .form-title {
    margin: 0 0 15px;
    font-size: 16px;
    color: #303133;
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }
}

// 暗黑模式
:global(.dark) .comment-form {
  background-color: #2d2d2d;

  .form-title {
    color: #e0e0e0;
  }
}
</style>
