<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 260px; margin-right: 5px" v-model="data.name" placeholder="请输入图书名字查询" :prefix-icon="Search" clearable></el-input>   <!--clearable为删除输入框案件-->
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="warning" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-button type="primary" @click="handleAdd">新增</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" @selection-change="handleSelectionChange" style="width: 100%" :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column label="图书封面" width="100px">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" :preview-teleported="true" style="width: 40px; height: 40px; border-radius: 5px; display: block" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="图书名字"/>
        <el-table-column prop="price" label="图书价格"/>
        <el-table-column prop="author" label="图书作者"/>
        <el-table-column prop="num" label="剩余数量"/>
        <el-table-column label="操作"  width="100px">
            <template #default="scope" v-if="data.user.role === 'ADMIN'">
              <el-button type="primary" icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
              <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
            </template>
            <template #default="scope" v-if="data.user.role === 'USER'">
              <el-button type="primary" @click="borrow(scope.row)">借阅</el-button>
            </template>
        </el-table-column>>
      </el-table>
    </div>

    <!--    弹窗-->
    <el-dialog v-model="data.formVisible" name="图书信息" width="30%" destroy-on-close>
      <el-form :model="data.form" ref="formRef" :rules="data.rules" label-width="80px" style="padding: 20px 30px 10px 0px">
        <el-form-item label="图书封面" prop="img">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token : data.user.token}"
              :on-success="handleFileSuccess"
              list-type="picture"
          >
            <el-button type="primary">上传图书封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="图书名字" prop="name" >
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入图书名字" />
        </el-form-item>
        <el-form-item label="图书价格" prop="price" >
          <el-input v-model="data.form.price" autocomplete="off" placeholder="请输入图书价格" />
        </el-form-item>
        <el-form-item label="图书作者" prop="author" >
          <el-input v-model="data.form.author" autocomplete="off" placeholder="请输入图书作者" />
        </el-form-item>
        <el-form-item label="图书数量" prop="num" >
          <el-input v-model="data.form.num" autocomplete="off" placeholder="请输入图书数量" />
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
  pageNum: 1,    //当前页默认值1
  pageSize: 5,   //每页显示的条数
  total: 0,      //总记录数
  tableData: [],  //表格数据
  formVisible: false,
  rules:{
    img: [
      { required: true, message: '请上传图书封面', trigger: 'blur' },
    ],
    name: [
      { required: true, message: '请输入图书名字', trigger: 'blur' },
    ],
    author: [
      { required: true, message: '请输入图书作者', trigger: 'blur' },
    ],
    price: [
      { required: true, message: '请输入图书价格', trigger: 'blur' },
    ],
    num: [
      { required: true, message: '请输入图书数量', trigger: 'blur' },
    ],
  }
});

const load = () =>{
  request.get('/book/selectPage', {
    params: {         //注意：一定要传递必要的分页参数，不然会报500错误
      name: data.name,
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
      request.post('/book/add', data.form).then(res => {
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
      request.put('/book/update', data.form).then(res => {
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
  data.form.id ? update() : add()
}

const del = (id) => {
  ElMessageBox.confirm('删除后无法恢复，您确认删除吗？', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/book/delete/' + id).then(res => {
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

const handleFileSuccess = (res) =>{
  data.form.img = res.data
}

const borrow = (row) =>{
  request.post('/record/add', {
    bookId: row.id,
    userId: data.user.id
  }).then(res => {
    if (res.code === '200'){
      ElMessage.success("借阅成功！等待管理员审核")
      load()
    }
    else {
      ElMessage.error(res.message)
    }
  })

}

load()
</script>