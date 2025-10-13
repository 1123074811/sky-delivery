<template>
  <div>
    <!-- 前台专用菜单，添加front-menu类避免与后台菜单样式冲突 -->
    <el-menu
        :default-active="1"
        class="el-menu-demo front-menu"
        mode="horizontal"
    >
      <el-menu-item index="1">系统首页</el-menu-item>
      <el-menu-item index="2" @click="router.push('/manager/home')">前往后台</el-menu-item>
    </el-menu>

    <div style="margin-bottom: 20px">
      <el-carousel height="400px">
<!--        <el-carousel-item v-for="item in data.carouselData" :key="item">-->
<!--          <img :src="item" alt="" style="height: 300px; width: 100%">-->
<!--        </el-carousel-item>-->
        <el-carousel-item v-for="item in data.introductionData" :key="item">
          <img @click="navTo('/front/introductionDetail?id=' + item.id)" :src="item.img" alt="" style="cursor: pointer; height: 300px; width: 100%">
        </el-carousel-item>
      </el-carousel>
    </div>

    <div style="width: 80%; margin: 20px auto">
      <div style="font-size: 20px; border-left: 5px solid #2fbd67; padding-left: 10px; height: 30px; line-height: 30px">旅游攻略</div>
      <div style="margin-top: 20px; display: flex; grid-gap: 20px" v-for="item in data.introductionData">
        <div style="flex: 1">
          <img @click="navTo('/front/introductionDetail?id=' + item.id)" :src="item.img" alt="" style="width: 100%; height: 220px; display: block; border-radius: 5px ; cursor:pointer" >
        </div>
        <div style="flex: 3">
          <div @click="navTo('/front/introductionDetail?id=' + item.id)" style="font-size: 20px; font-weight: bold ; cursor: pointer">{{ item.title }}</div>
          <div @click="navTo('/front/introductionDetail?id=' + item.id)" style="margin-top: 10px; cursor: pointer ; font-size: 15px; color: #666666; line-height: 25px; height: 125px; text-align: justify" class="line5">{{ item.description }}</div>
          <div style="display: flex; align-items: center; margin-top: 10px; grid-gap: 10px">
            <img :src="item.userAvatar" alt="" style="width: 30px; height: 30px; border-radius: 50%">
            <div style="font-size: 15px">{{ item.userName }}</div>
            <div style="color: #666666">{{ item.time }}</div>
          </div>
        </div>
      </div>
    </div>

    <div style="width: 80%; margin: 20px auto">
      <div style="font-size: 20px; border-left: 5px solid #2fbd67; padding-left: 10px; height: 30px; line-height: 30px">旅游攻略</div>
      <div style="margin-top: 20px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.introductionData" style="margin-bottom: 20px">
            <img :src="item.img" alt="" style="width: 100%; height: 250px; border-radius: 5px">
            <div style="font-size: 17px; font-weight: bold; margin-top: 10px">{{ item.title }}</div>
            <div style="display: flex; align-items: center; margin-top: 10px; grid-gap: 10px">
              <img :src="item.userAvatar" alt="" style="width: 30px; height: 30px; border-radius: 50%">
              <div style="font-size: 15px">{{ item.userName }}</div>
              <div style="color: #666666">{{ item.time }}</div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";
import router from "@/router/index.js";
import lun1 from '@/assets/imgs/lun-1.jpg';
import lun2 from '@/assets/imgs/lun-2.jpg';
import lun3 from '@/assets/imgs/lun-3.jpg';

const data = reactive({
  user: JSON.parse(localStorage.getItem("user") || "{}"),
  introductionData: [],
  carouselData: [lun1, lun2, lun3]
})

const loadIntroduction = () => {
  request.get('/introduction/selectAll').then(res => {
    if (res.code === '200') {
      data.introductionData = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadIntroduction()

const logout = () => {
  localStorage.removeItem('user')
  location.href = '/login'
}

const navTo = (url) => {
  location.href = url
}
</script>

<style>
.line5 {
  word-break: break-all;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 5; /* 超出几行省略 */
  overflow: hidden;
}

/* 前台菜单专用样式，确保与后台菜单样式隔离 */
.front-menu {
  background-color: #ffffff !important;
  border-bottom: 1px solid #e6e6e6 !important;
  margin-bottom: 20px;
}

.front-menu .el-menu-item {
  color: #303133 !important;
  font-size: 16px;
}

.front-menu .el-menu-item.is-active {
  color: #2fbd67 !important;
  border-bottom: 2px solid #2fbd67 !important;
}

/* 确保样式优先级高于后台菜单 */
:deep(.front-menu) {
  all: initial !important;
  box-sizing: border-box !important;
}

:deep(.front-menu .el-menu-item) {
  all: unset !important;
  display: inline-block !important;
  padding: 0 20px !important;
  height: 60px !important;
  line-height: 60px !important;
  color: #303133 !important;
  cursor: pointer !important;
  font-size: 16px !important;
}

:deep(.front-menu .el-menu-item:hover) {
  color: #2fbd67 !important;
}

:deep(.front-menu .el-menu-item.is-active) {
  color: #2fbd67 !important;
  border-bottom: 2px solid #2fbd67 !important;
}
</style>

