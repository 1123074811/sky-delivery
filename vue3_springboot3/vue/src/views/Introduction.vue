<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input style="width: 260px; margin-right: 5px" v-model="data.title" placeholder="请输入攻略标题查询" :prefix-icon="Search" clearable></el-input>   <!--clearable为删除输入框案件-->
        <el-button type="primary" @click="load">查询</el-button>
      <el-button type="warning" @click="reset">重置</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px" v-if="data.user.role ==='USER'">
      <el-button type="primary" @click="handleAdd" >新增</el-button>
    </div>
    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" @selection-change="handleSelectionChange" style="width: 100%" :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column label="攻略主图">
          <template #default="scope">
            <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" :preview-teleported="true" style="width: 40px; height: 40px; border-radius: 5px; display: block" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="攻略标题"/>
        <el-table-column prop="categoryTitle" label="攻略分类"/>
        <el-table-column prop="content" label="攻略内容">
          <template v-slot="scope">
            <el-button type="primary" @click="viewContent(scope.row.content)">点击查看</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="发布人"/>
        <el-table-column prop="time" label="发布时间"/>
        <el-table-column label="操作"  width="100px">
          <template #default ="scope" >
            <el-button type="primary" icon="Edit"  @click="handleEdit(scope.row)"  circle></el-button>
            <el-button type="danger" icon="Delete" @click="del(scope.row.id)"  circle></el-button>
          </template>
        </el-table-column>>
      </el-table>
    </div>

    <!--    弹窗-->
    <el-dialog v-model="data.formVisible" title="攻略信息" width="60%" destroy-on-close>
      <el-form :model="data.form" ref="formRef" :rules="data.rules" label-width="80px" style="padding: 20px 30px 10px 0px">
        <el-form-item label="攻略主图" prop="img">
          <el-upload
              action="http://localhost:9999/files/upload"
              :headers="{ token : data.user.token}"
              :on-success="handleFileSuccess"
              list-type="picture"
          >
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="攻略标题" prop="title" >
          <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入攻略标题" />
        </el-form-item>
        <el-form-item prop="categoryId" label="攻略分类">
          <el-select
              v-model="data.form.categoryId"
              placeholder="请选择攻略分类"
              style="width: 100%"
          >
            <el-option
                v-for="item in data.categoryData"
                :key="item.id"
                :label="item.title"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="攻略内容" prop="content" >
          <div style="border: 1px solid #ccc; width: 100%">
            <Toolbar
                style="border-bottom: 1px solid #ccc"
                :editor="editorRef"
                :mode="mode"
            />
            <Editor
                style="height: 500px; overflow-y: hidden;"
                v-model="data.form.content"
                :mode="mode"
                :defaultConfig="editorConfig"
                @onCreated="handleCreated"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="data.viewVisible" title="攻略内容" width="60%" destroy-on-close>
      <div v-html="data.form.content" style="padding: 0 20px"></div>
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
import '@wangeditor/editor/dist/css/style.css' // 引入 css
import { onBeforeUnmount, reactive, ref, shallowRef } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import request from "@/utils/request.js";
import {Search} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox} from "element-plus";

const formRef = ref();

const data = reactive({
  user: JSON.parse(localStorage.getItem('user') || '{}'),
  form: {},
  title: null,
  content: null,
  pageNum: 1,    //当前页默认值1
  pageSize: 5,   //每页显示的条数
  total: 0,      //总记录数
  tableData: [],  //表格数据
  formVisible: false,
  viewVisible: false,
  categoryData: [],
  rules:{
    img: [
      { required: true, message: '请上传攻略主图', trigger: 'blur' },
    ],
    title: [
      { required: true, message: '请输入攻略标题', trigger: 'blur' },
    ],
    categoryId: [
      { required: true, message: '请选择攻略分类', trigger: 'change' },
    ],
    content: [
      { required: true, message: '请输入攻略内容', trigger: 'blur' },
    ],
  }
});

/* wangEditor5 初始化开始 */
const editorRef = shallowRef() // 编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }
// 图片上传配置
editorConfig.MENU_CONF['uploadImage'] = {
  headers: {
    token: data.user.token,
  },
  server: 'http://localhost:9999/files/wang/upload', // 服务端图片上传接口
  fieldName: 'file' // 服务端图片上传接口参数
}
// 组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})
// 记录 editor 实例，重要！
const handleCreated = (editor) => {
  editorRef.value = editor
}
/* wangEditor5 初始化结束 */

const load = () =>{
  request.get('/introduction/selectPage', {
    params: {         //注意：一定要传递必要的分页参数，不然会报500错误
      title: data.title,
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

const handleAdd = () =>{
  data.form = {}
  data.formVisible = true
}

const add = () =>{
  formRef.value.validate((valid) => {
    if (valid){
      request.post('/introduction/add', data.form).then(res => {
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
      request.put('/introduction/update', data.form).then(res => {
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
    request.delete('/introduction/delete/' + id).then(res => {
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

const viewContent = (content) =>{
  data.form.content = content
  data.viewVisible = true
}

const loadCategory = () =>{
  request.get('/category/selectAll').then(res => {
    if (res.code === '200'){
      data.categoryData = res.data
    }
    else {
      ElMessage.error(res.message)
    }
  })
}

loadCategory()
load()
</script>