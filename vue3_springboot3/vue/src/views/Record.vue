<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 260px; margin-right: 5px" v-model="data.userName" placeholder="请输入借阅人查询" :prefix-icon="Search" clearable></el-input>   <!--clearable为删除输入框案件-->
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="warning" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" style="width: 100%" :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column prop="bookImg" label="图书封面">
          <template #default="scope">
            <el-image v-if="scope.row.bookImg" :src="scope.row.bookImg" :preview-src-list="[scope.row.bookImg]" :preview-telepo style="width: 40px; height: 40px; border-radius: 5px; display: block" />
          </template>
        </el-table-column>
        <el-table-column prop="bookName" label="图书名字" />
        <el-table-column prop="bookAuthor" label="图书作者" />
        <el-table-column prop="userName" label="借阅人" />
        <el-table-column prop="time" label="借阅时间" />
        <el-table-column prop="status" label="审核状态">
          <template v-slot="scope">
            <el-tag type="warning" v-if="scope.row.status === '待审核'">{{ scope.row.status }}</el-tag>
            <el-tag type="success" v-if="scope.row.status === '审核通过'">{{ scope.row.status }}</el-tag>
            <el-tag type="danger" v-if="scope.row.status === '审核拒绝'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="审核说明" />
        <el-table-column label="操作" width="200" v-if="data.user.role ==='ADMIN'">
          <template #default="scope" v-if="data.user.role === 'ADMIN'">
            <el-button :disabled="scope.row.status !== '待审核'" type="primary" @click="handleEdit(scope.row)">审核</el-button>
            <el-button :disabled="scope.row.status !== '待审核'" type="primary" icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
            <el-button :disabled="scope.row.status !== '待审核'" type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="data.formVisible" title="审核信息" width="30%" destroy-on-close>
      <el-form :model="data.form" ref="formRef" label-width="80px" style="padding: 20px 30px 10px 0px">
        <el-form-item prop="status" label="审核状态" v-if="data.user.role === 'ADMIN'">
          <el-radio-group v-model="data.form.status">
            <el-radio-button label="待审核" value="待审核" />
            <el-radio-button label="审核通过" value="审核通过" />
            <el-radio-button label="审核拒绝" value="审核拒绝" />
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="reason" label="审核说明" v-if="data.user.role === 'ADMIN' && data.form.status === '审核拒绝'">
          <el-input type="textarea" :rows="3" v-model="data.form.reason" autocomplete="off" placeholder="请输入拒绝说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </div>
      </template>
    </el-dialog>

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
import { reactive,ref } from 'vue';
import request from "@/utils/request.js";
import {Search} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox} from "element-plus";

const formRef = ref();

const data = reactive({
  user: JSON.parse(localStorage.getItem('user') || '{}'),
  form: {},
  title: null,
  userName: null,
  pageNum: 1,    //当前页默认值1
  pageSize: 5,   //每页显示的条数
  total: 0,      //总记录数
  tableData: [],  //表格数据
  formVisible: false,
});

const load = () =>{
  request.get('/record/selectPage', {
    params: {         //注意：一定要传递必要的分页参数，不然会报500错误
      userName: data.userName,
      content: data.content,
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

const reset = () =>{
  data.title = ''
  data.content = ''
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
      request.put('/record/update', data.form).then(res => {
        if (res.code === '200'){
          ElMessage.success("修改成功！")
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

const save = () =>{
    update()
}

const del = (id) => {
  ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/record/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.message)
      }
    })
  }).catch(err => {})
}

load()
</script>