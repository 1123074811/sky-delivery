<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 260px; margin-right: 5px" v-model="data.username" placeholder="请输入账号查询" :prefix-icon="Search" clearable></el-input>   <!--clearable为删除输入框案件-->
      <el-input style="width: 260px; margin-right: 5px" v-model="data.name" placeholder="请输入名称查询" :prefix-icon="Search" clearable></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="warning" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
      <el-button type="danger" @click="deleteBatch">批量删除</el-button>
      <el-button type="info"  @click="exportData">导出</el-button>
      <el-upload
          style="display: inline-block;margin-left: 10px"
          action="http://localhost:9999/admin/import"
          :show-file-list="false"
          :on-success="handleImportSuccess"
      >
        <!--show-file-list="false"  不显示文件列表-->
        <el-button type="success">导入</el-button>
      </el-upload>
    </div>


<!--    弹窗-->
    <el-dialog v-model="data.formVisible" title="普通用户信息" width="30%" destroy-on-close>
      <el-form :model="data.form" ref="formRef" :rules="data.rules" label-width="80px" style="padding: 20px 30px 10px 0px">
        <el-form-item label="账号" prop="username" >
          <el-input v-model="data.form.username" autocomplete="off" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="data.form.email" autocomplete="off" placeholder="请输入邮箱"/>
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token : data.user.token}"
              :on-success="handleFileSuccess"
              list-type="picture"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </div>
      </template>
    </el-dialog>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" @selection-change="handleSelectionChange" style="width: 100%" :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column type="selection" width="55" />
        <el-table-column label="头像" width="100px">
          <template #default="scope">
            <el-image v-if="scope.row.avatar" :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" :preview-teleported="true" style="width: 40px; height: 40px; border-radius: 50%; display: block" />
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号"/>
        <el-table-column prop="name" label="姓名"/>
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="email" label="邮箱"/>
        <el-table-column label="操作"  width="100px">
          <template #default ="scope" >
            <el-button type="primary" icon="Edit"  @click="handleEdit(scope.row)"  circle></el-button>
            <el-button type="danger" icon="Delete" @click="del(scope.row.id)"  circle></el-button>
          </template>
        </el-table-column>>
      </el-table>
    </div>

    <div class="card">
      <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          layout="total, prev, pager, next,sizes,jumper"
          :page-sizes="[5, 10, 20]"
          :total="data.total"
          @current-change="load"
          @size-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive ,ref} from "vue";
import {ElMessageBox} from "element-plus";
import { Search } from "@element-plus/icons-vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('user') || '{}'),
  username: '',
  name: '',
  pageNum: 1,    //当前页默认值1
  pageSize: 5,   //每页显示的条数
  total: 0,      //总记录数
  tableData: [],  //表格数据
  formVisible: false,
  form: {},
  rules:{
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
    ],
    name: [
      { required: true, message: '请输入名称', trigger: 'blur' },
    ],
    phone: [
      { required: true, message: '请输入电话', trigger: 'blur' },
    ],
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
    ],
  },
  rows: [],
  ids: []
})

const formRef = ref()
const emit = defineEmits(['updateUser'])

const load = () =>{
  request.get('/admin/selectPage', {
    params: {         //注意：一定要传递必要的分页参数，不然会报500错误
      name: data.name,
      username: data.username,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    if (res.code === '200'){
      data.tableData = res.data.list
      data.total = res.data.total
    }
    else {
      ElMessage.error(res.message)
    }
  })
}

const handleAdd = () =>{
  data.form = {}
  data.formVisible = true
}

const add = () =>{
  formRef.value.validate((valid) => {
    if (valid){
      request.post('/admin/add', data.form).then(res => {
        if (res.code === '200'){
          ElMessage.success("新增成功！")
          data.formVisible = false
          load()
        }
        else {
          ElMessage.error(res.message)
        }
      })
    }
  })

}
const reset = () =>{
  data.username = ''
  data.name = ''
  load()
}

const handleEdit = (row) =>{
  data.formVisible = true
  //先转成字符串再转回json，深度拷贝
  data.form = JSON.parse(JSON.stringify(row))

}

const update = () =>{
  formRef.value.validate((valid) => {
    if (valid){
      request.put('/admin/update', data.form).then(res => {
        if (res.code === '200'){
          ElMessage.success("修改成功！")
          data.formVisible = false
          load()
          // 如果修改的是当前登录用户的信息，触发updateUser事件更新头像显示
          if (data.form.id === data.user.id) {
            localStorage.setItem('user', JSON.stringify({...data.user, avatar: data.form.avatar}))
            emit('updateUser')
          }
        }
        else {
          ElMessage.error(res.message)
        }
      })
    }
  })
}

const save = () =>{
  data.form.id ? update() : add()
}

const del = (id) => {
  ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/admin/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.message)
      }
    })
  }).catch(err => {})
}

const handleSelectionChange = (rows) =>{
  data.rows = rows
  data.ids = rows.map(item => item.id)   //map可以把对象的数组转换成一个纯数字的数组
}

const deleteBatch = () =>{
  if (data.rows.length === 0){
    ElMessage.warning('请选择要删除的记录')
  }
  else {
    ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(res => {
      request.post('/admin/deleteBatch', data.rows).then(res => {
        if (res.code === '200') {
          ElMessage.success('删除成功')
          load()
        }
      })
    })
  }
}

const exportData = () =>{
 let idsStr = data.ids.join(',')  //把数组转换成字符串 [1,2,3] -> "1,2,3"
  let url = `http://localhost:9999/admin/export?username=${data.username === null ? '' : data.username}`
      +`&name=${data.name ===null ? '' : data.name}`
      +`&ids=${idsStr}`
      +`&token=${data.user.token}`
  window.open(url)
  ElMessage.success('导出成功')
}

const handleImportSuccess = (res) =>{
  if (res.code === '200'){
    ElMessage.success('导入成功')
    load()
  }
  else {
    ElMessage.error(res.message)
  }
}

const handleFileSuccess = (res) =>{
  data.form.avatar = res.data
}

load()
</script>
