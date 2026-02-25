<template>
  <div class="write-page">
    <div class="write-header">
      <h2>{{ isEdit ? '编辑文章' : '写文章' }}</h2>
    </div>
    <div class="write-form card">
      <a-form :model="form" layout="vertical">
        <a-form-item label="标题" required>
          <a-input v-model:value="form.title" placeholder="请输入文章标题" size="large" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="分类" required>
              <a-select v-model:value="form.categoryId" placeholder="选择分类" size="large">
                <a-select-option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="标签">
              <a-select v-model:value="form.tagIds" mode="multiple" placeholder="选择标签" size="large">
                <a-select-option v-for="t in tags" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="封面图片URL">
          <a-input v-model:value="form.coverImage" placeholder="https://..." />
        </a-form-item>
        <a-form-item label="摘要">
          <a-textarea v-model:value="form.summary" :rows="2" placeholder="文章摘要（选填，不填则自动截取）" />
        </a-form-item>
        <a-form-item label="正文（支持 Markdown）" required>
          <a-textarea v-model:value="form.content" :rows="16" placeholder="使用 Markdown 编写文章内容..." />
        </a-form-item>
        <a-form-item label="状态">
          <a-radio-group v-model:value="form.status">
            <a-radio :value="1">发布</a-radio>
            <a-radio :value="0">草稿</a-radio>
          </a-radio-group>
        </a-form-item>
        <div class="write-actions">
          <a-button @click="$router.back()">取消</a-button>
          <a-button type="primary" :loading="submitting" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '发布文章' }}
          </a-button>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticle, createArticle, updateArticle, getCategories, getTags } from '../api'
import { message } from 'ant-design-vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const categories = ref([])
const tags = ref([])
const submitting = ref(false)

const form = reactive({
  title: '',
  categoryId: undefined,
  tagIds: [],
  coverImage: '',
  summary: '',
  content: '',
  status: 1
})

const handleSubmit = async () => {
  if (!form.title?.trim()) { message.warning('请输入标题'); return }
  if (!form.categoryId) { message.warning('请选择分类'); return }
  if (!form.content?.trim()) { message.warning('请输入文章内容'); return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateArticle(route.params.id, form)
      message.success('文章已更新')
    } else {
      await createArticle(form)
      message.success('文章已发布')
    }
    router.push('/')
  } finally { submitting.value = false }
}

onMounted(async () => {
  const [catRes, tagRes] = await Promise.all([getCategories(), getTags()])
  categories.value = catRes.data
  tags.value = tagRes.data
  if (isEdit.value) {
    const res = await getArticle(route.params.id)
    form.title = res.data.title
    form.categoryId = res.data.categoryId
    form.tagIds = res.data.tagIds || []
    form.coverImage = res.data.coverImage
    form.summary = res.data.summary
    form.content = res.data.content
    form.status = res.data.status
  }
})
</script>

<style lang="scss" scoped>
.write-page { max-width: 900px; margin: 0 auto; }
.write-header {
  margin-bottom: 20px;
  h2 { font-size: 22px; font-weight: 700; color: #1e293b; }
}
.write-form { padding: 32px; }
.write-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}
</style>
