<template>
  <ContentWrap>
    <el-alert
      title="绑定抖音、小红书、视频号等平台账号，用于卡尔男士门店短视频与内容营销"
      type="info"
      :closable="false"
      class="mb-15px"
    />
    <el-form class="-mb-15px" :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="账号名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入账号名称" clearable class="!w-200px" />
      </el-form-item>
      <el-form-item label="平台" prop="platform">
        <el-select v-model="queryParams.platform" placeholder="请选择平台" clearable class="!w-160px">
          <el-option v-for="p in platforms" :key="p.value" :label="p.label" :value="p.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" />搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" />重置</el-button>
        <el-button type="primary" @click="openForm('create')" v-hasPermi="['social:account:create']">
          <Icon icon="ep:plus" class="mr-5px" />绑定账号
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="名称" align="center" prop="name" />
      <el-table-column label="平台" align="center" prop="platform" width="120">
        <template #default="scope">{{ platformLabel(scope.row.platform) }}</template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">有效</el-tag>
          <el-tag v-else-if="scope.row.status === 0" type="danger">失效</el-tag>
          <el-tag v-else type="info">未检测</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180" :formatter="dateFormatter" />
      <el-table-column label="操作" align="center" width="280">
        <template #default="scope">
          <el-button link type="primary" @click="openForm('update', scope.row.id)" v-hasPermi="['social:account:update']">编辑</el-button>
          <el-button link type="primary" @click="handleLogin(scope.row)" v-hasPermi="['social:account:login']">扫码登录</el-button>
          <el-button link type="primary" @click="handleCheck(scope.row.id)" v-hasPermi="['social:account:check']">检测</el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)" v-hasPermi="['social:account:delete']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page="queryParams.pageNo" v-model:limit="queryParams.pageSize" @pagination="getList" />
  </ContentWrap>

  <AccountForm ref="formRef" @success="getList" />

  <Dialog v-model="loginDialogVisible" title="扫码登录" width="400px">
    <div class="text-center">
      <p class="mb-10px text-gray-500">{{ loginMessage }}</p>
      <img v-if="qrcodeDataUrl" :src="qrcodeDataUrl" alt="登录二维码" style="width: 260px" />
      <el-empty v-else description="正在获取二维码..." />
    </div>
  </Dialog>
</template>

<script lang="ts" setup>
import { dateFormatter } from '@/utils/formatTime'
import * as AccountApi from '@/api/social/account'
import AccountForm from './AccountForm.vue'

defineOptions({ name: 'SocialAccount' })

const message = useMessage()
const { t } = useI18n()

const platforms = [
  { label: '抖音', value: 'douyin' },
  { label: '快手', value: 'kuaishou' },
  { label: '小红书', value: 'xiaohongshu' },
  { label: 'B站', value: 'bilibili' },
  { label: '视频号', value: 'tencent' },
  { label: 'YouTube', value: 'youtube' }
]

const platformLabel = (code: string) => platforms.find((p) => p.value === code)?.label || code

const loading = ref(true)
const total = ref(0)
const list = ref([])
const queryParams = reactive({ pageNo: 1, pageSize: 10, name: null, platform: null, status: null })
const queryFormRef = ref()
const formRef = ref()

const loginDialogVisible = ref(false)
const qrcodeDataUrl = ref('')
const loginMessage = ref('请使用手机 APP 扫描二维码登录')
let loginTimer: any = null

const getList = async () => {
  loading.value = true
  try {
    const data = await AccountApi.getAccountPage(queryParams)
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

const openForm = (type: string, id?: number) => formRef.value.open(type, id)

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await AccountApi.deleteAccount(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleCheck = async (id: number) => {
  const valid = await AccountApi.checkAccount(id)
  message.success(valid ? '账号有效' : '账号已失效，请重新登录')
  await getList()
}

const handleLogin = async (row: any) => {
  loginDialogVisible.value = true
  qrcodeDataUrl.value = ''
  loginMessage.value = '正在启动浏览器，请稍候...'
  clearInterval(loginTimer)

  const { sessionId } = await AccountApi.startLogin(row.id)
  loginTimer = setInterval(async () => {
    const status = await AccountApi.getLoginStatus(row.id, sessionId)
    if (status.qrcodeDataUrl) qrcodeDataUrl.value = status.qrcodeDataUrl
    if (status.status === 'success') {
      clearInterval(loginTimer)
      loginMessage.value = '登录成功！'
      message.success('登录成功')
      loginDialogVisible.value = false
      await getList()
    } else if (status.status === 'failed') {
      clearInterval(loginTimer)
      loginMessage.value = status.message || '登录失败'
      message.error(loginMessage.value)
    } else {
      loginMessage.value = status.message || '请扫描二维码登录'
    }
  }, 2000)
}

onUnmounted(() => clearInterval(loginTimer))

getList()
</script>
