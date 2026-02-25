<template>
  <div class="page-container">
    <div class="card">
      <div class="page-header">
        <h2>{{ isEdit ? '编辑文章' : '新建文章' }}</h2>
        <a-button @click="$router.back()">返回</a-button>
      </div>
      <a-form :model="form" layout="vertical" @finish="handleSubmit">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="标题" name="title" :rules="[{ required: true, message: '请输入标题' }]">
              <a-input v-model:value="form.title" placeholder="请输入文章标题" size="large" />
            </a-form-item>
            <a-form-item label="摘要" name="summary">
              <a-textarea v-model:value="form.summary" :rows="3" placeholder="请输入文章摘要" />
            </a-form-item>
            <a-form-item label="内容" name="content" :rules="[{ required: true, message: '请输入内容' }]">
              <a-textarea v-model:value="form.content" :rows="16" placeholder="请输入文章内容 (支持 Markdown)" />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="分类" name="categoryId" :rules="[{ required: true, message: '请选择分类' }]">
              <a-select v-model:value="form.categoryId" placeholder="选择分类">
                <a-select-option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="标签">
              <a-select v-model:value="form.tagIds" mode="multiple" placeholder="选择标签">
                <a-select-option v-for="t in tags" :key="t.id" :value="t.id">{{ t.name }}</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="封面图片">
              <a-input v-model:value="form.coverImage" placeholder="图片URL" />
            </a-form-item>
            <a-form-item label="状态">
              <a-radio-group v-model:value="form.status">
                <a-radio :value="0">草稿</a-radio>
                <a-radio :value="1">发布</a-radio>
              </a-radio-group>
            </a-form-item>
            <a-form-item>
              <a-button type="primary" html-type="submit" :loading="submitting" block size="large">
                {{ isEdit ? '更新' : '发布' }}
              </a-button>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getArticle, createArticle, updateArticle, getCategories, getTags } from '../api'
import { message } from 'ant-design-vue'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)
const categories = ref([])
const tags = ref([])

const form = reactive({
  title: '', summary: '', content: '', categoryId: null,
  coverImage: '', status: 0, tagIds: []
})

const fetchMeta = async () => {
  const [catRes, tagRes] = await Promise.all([getCategories(), getTags()])
  categories.value = catRes.data
  tags.value = tagRes.data
}

const fetchArticle = async () => {
  if (!route.params.id) return
  const res = await getArticle(route.params.id)
  Object.assign(form, {
    title: res.data.title,
    summary: res.data.summary,
    content: res.data.content,
    categoryId: res.data.categoryId,
    coverImage: res.data.coverImage,
    status: res.data.status,
    tagIds: res.data.tagIds || []
  })
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateArticle(route.params.id, form)
      message.success('更新成功')
    } else {
      await createArticle(form)
      message.success('创建成功')
    }
    router.push('/articles')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await fetchMeta()
  await fetchArticle()
})
</script>
