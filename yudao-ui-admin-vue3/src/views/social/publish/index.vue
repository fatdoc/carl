<template>
  <ContentWrap>
    <el-alert
      title="上传门店作品视频，一键发布至已绑定的社交媒体平台，助力卡尔男士品牌曝光与获客"
      type="info"
      :closable="false"
      class="mb-15px"
    />
    <el-form class="-mb-15px" :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable class="!w-200px" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable class="!w-140px">
          <el-option label="待发布" :value="0" />
          <el-option label="发布中" :value="1" />
          <el-option label="成功" :value="2" />
          <el-option label="失败" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button type="primary" @click="openForm" v-hasPermi="['social:publish:create']">
          <Icon icon="ep:plus" class="mr-5px" />发布作品
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="标题" align="center" prop="title" min-width="160" />
      <el-table-column label="平台" align="center" prop="platform" width="100" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 2" type="success">成功</el-tag>
          <el-tag v-else-if="scope.row.status === 3" type="danger">失败</el-tag>
          <el-tag v-else-if="scope.row.status === 1" type="warning">发布中</el-tag>
          <el-tag v-else type="info">待发布</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="错误信息" align="center" prop="errorMsg" min-width="160" show-overflow-tooltip />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" :formatter="dateFormatter" />
      <el-table-column label="操作" align="center" width="120">
        <template #default="scope">
          <el-button link type="primary" @click="handleSync(scope.row.id)" v-hasPermi="['social:publish:query']">刷新状态</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <Dialog v-model="formVisible" title="发布门店作品" width="600px">
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px" v-loading="formLoading">
      <el-form-item label="发布账号" prop="accountId">
        <el-select v-model="formData.accountId" placeholder="请选择已登录的社媒账号" class="!w-full">
          <el-option v-for="a in accountList" :key="a.id" :label="`${a.name} (${a.platform})`" :value="a.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="formData.title" placeholder="请输入视频标题" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" type="textarea" placeholder="请输入视频描述" />
      </el-form-item>
      <el-form-item label="标签" prop="tags">
        <el-input v-model="formData.tags" placeholder="多个标签用逗号分隔" />
      </el-form-item>
      <el-form-item label="视频文件" prop="fileUrl">
        <UploadFile v-model="formData.fileUrl" :limit="1" :file-type="['mp4', 'mov', 'avi']" :file-size="100" />
      </el-form-item>
      <el-form-item label="定时发布" prop="scheduleTime">
        <el-date-picker v-model="formData.scheduleTime" type="datetime" placeholder="留空则立即发布" value-format="YYYY-MM-DD HH:mm:ss" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" :loading="formLoading" @click="submitForm">发 布</el-button>
      <el-button @click="formVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import { UploadFile } from '@/components/UploadFile'
import * as PublishApi from '@/api/social/publish'
import * as AccountApi from '@/api/social/account'

defineOptions({ name: 'SocialPublish' })

const message = useMessage()

const loading = ref(true)
const total = ref(0)
const list = ref([])
const queryParams = reactive({ pageNo: 1, pageSize: 10, title: null, status: null })
const queryFormRef = ref()

const formVisible = ref(false)
const formLoading = ref(false)
const formRef = ref()
const accountList = ref<any[]>([])
const formData = ref({ accountId: undefined, title: '', description: '', tags: '', fileUrl: '', scheduleTime: undefined })
const rules = reactive({
  accountId: [{ required: true, message: '请选择账号', trigger: 'change' }],
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  fileUrl: [{ required: true, message: '请上传视频', trigger: 'change' }]
})

const getList = async () => {
  loading.value = true
  try {
    const data = await PublishApi.getTaskPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const openForm = async () => {
  formVisible.value = true
  formData.value = { accountId: undefined, title: '', description: '', tags: '', fileUrl: '', scheduleTime: undefined }
  accountList.value = await AccountApi.getAccountList()
}

const submitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return
  formLoading.value = true
  try {
    await PublishApi.createTask(formData.value)
    message.success('发布任务已创建')
    formVisible.value = false
    await getList()
  } finally {
    formLoading.value = false
  }
}

const handleSync = async (id: number) => {
  await PublishApi.syncTaskStatus(id)
  message.success('状态已刷新')
  await getList()
}

getList()
</script>
