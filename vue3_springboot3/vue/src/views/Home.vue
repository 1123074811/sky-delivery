<template>
  <div>
    <div class="card">你好同学！欢迎您使用本系统，祝您毕业顺利！</div>
    <div class="card" style="margin-top: 10px; width: 56%" v-if="data.user.role === 'USER'">
      <div style="font-size: 18px; margin-bottom: 20px">系统公告</div>
      <el-collapse>
        <el-collapse-item :timestamp="item.time" v-for="item in data.noticeData" :title="item.title" :name="item.id">
          <div style="margin-bottom: 10px">
            {{ item.content }}
          </div>
          <div style="text-align: right; font-size: 12px">
            {{item.time}}
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>
    <div v-else>
      <div style="display: flex; margin-top: 10px ;grid-gap: 10px">
        <div class="card" style="width: 50%; height: 400px" id="pie"></div>
        <div class="card" style="width: 50%; height: 400px" id="bar"></div>
      </div>
      <div style="display: flex; margin-top: 10px">
        <div class="card" style="width: 100%; height: 400px" id="line"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {onMounted, reactive} from 'vue';
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import * as echarts from "echarts";

const data = reactive({
  user: JSON.parse(localStorage.getItem('user') || '{}'),
  noticeData:[],
});

const loadNotice = () => {
  request.get('/notice/selectAll').then(res => {
    if (res.code === '200') {
      data.noticeData = res.data
      if (data.noticeData.length > 4){
        data.noticeData = data.noticeData.slice(0,4)
      }
    }else{
      ElMessage.error(res.message)
    }
  })
}

const loadPie = () => {
  request.get('/echarts/pie').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById('pie');
      let myChart = echarts.init(chartDom);
      pieOption.series[0].data = res.data
      myChart.setOption(pieOption)
    }else{
      ElMessage.error(res.message)
    }
  })
}

const loadBar = () => {
  request.get('/echarts/bar').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById('bar');
      let myChart = echarts.init(chartDom);
      barOption.xAxis.data = res.data.xAxis
      barOption.series[0].data = res.data.yAxis
      myChart.setOption(barOption)
    }else{
      ElMessage.error(res.message)
    }
  })
}

const loadLine = () => {
  request.get('/echarts/line').then(res => {
    if (res.code === '200') {
      let chartDom = document.getElementById('line');
      let myChart = echarts.init(chartDom);
      lineOption.xAxis.data = res.data.xAxis
      lineOption.series[0].data = res.data.yAxis
      myChart.setOption(lineOption)
    }else{
      ElMessage.error(res.message)
    }
  })
}

onMounted(() => {     //onMounted钩子函数： 挂载完成之后执行
    loadPie()
    loadBar()
    loadLine()
})


// 饼图配置
let pieOption = {
  tooltip: {
    trigger: 'item',
    // 提示框也显示百分比
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    top: '5%',
    left: 'center'
  },
  series: [
    {
      name: '访问来源',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '60%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true, // 显示标签
        position: 'outside', // 标签位置在扇区外部
        // 格式化标签为 名称 + 百分比
        formatter: '{b}: {d}%'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 18,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: true // 显示标签连接线
      },
      data: []
    }
  ]
};

//柱状图
let barOption = {
  title: {
    text: '不同用户发布帖子Top5',
    subtext:'统计维度：用户昵称',
    left: 'center'
  },
  grid:{
    top: '30%',
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    name:'攻略分类',
    axisLabel: {
      show: true,
      interval: 0,
      inside: false,
      margin: 6,
    },
  },
  yAxis: {
    type: 'value',
    name:'攻略数量'
  },
  tooltip: {
    trigger: 'item'
  },
  series: [
    {
      data: [120, 200, 150, 80, 70, 110, 130],
      type: 'bar',
      itemStyle: {
        normal:{
          color: function () {
            return '#'+Math.floor(Math.random() * (256 *256 * 256 - 1)).toString(16);
          }
        }
      },
    }
  ]
};

// 折线图
let lineOption = {
  // 标题
  title: {
    text: '近七天发帖活跃度', // 主标题
    subtext: '统计维度：近七天发帖数', // 副标题
    left: 'center', // 标题居中
    textStyle: {
      fontSize: 16, // 主标题字体大小
      fontWeight: 'bold' // 主标题字体加粗
    },
    subtextStyle: {
      fontSize: 12, // 副标题字体大小
      color: '#666' // 副标题字体颜色
    }
  },
  // 提示框
  tooltip: {
    trigger: 'axis', // 触发类型为坐标轴，显示该坐标轴上所有数据
    axisPointer: {
      type: 'cross', // 指示器类型为十字准星
      label: {
        backgroundColor: '#6a7985' // 提示框背景色
      }
    }
  },
  // 图例
  legend: {
    data: ['数据趋势'], // 图例名称
    left: 'left' // 图例位置
  },
  xAxis: {
    type: 'category',
    data: [],
    axisLabel: {
      color: '#333', // x轴标签文字颜色
      fontSize: 12 // x轴标签文字大小
    },
    axisLine: {
      lineStyle: {
        color: '#ccc' // x轴轴线颜色
      }
    }
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      color: '#333', // y轴标签文字颜色
      fontSize: 12 // y轴标签文字大小
    },
    axisLine: {
      lineStyle: {
        color: '#ccc' // y轴轴线颜色
      }
    },
    splitLine: {
      lineStyle: {
        color: ['#eee'] // y轴分割线颜色
      }
    }
  },
  series: [
    {
      name: '数据趋势', // 系列名称，与图例对应
      data: [],
      type: 'line',
      smooth: true, // 折线平滑
      lineStyle: {
        color: '#4895ef', // 折线颜色
        width: 2 // 折线宽度
      },
      itemStyle: {
        color: '#4895ef', // 折点颜色
        borderColor: '#fff', // 折点边框颜色
        borderWidth: 2 // 折点边框宽度
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          {
            offset: 0,
            color: 'rgba(72, 149, 239, 0.3)'
          },
          {
            offset: 1,
            color: 'rgba(72, 149, 239, 0)'
          }
        ]) // 折线图下方的填充色，渐变效果
      }
    }
  ],
  color: ['#4895ef'], // 系列颜色
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '20%',
    containLabel: true
  }
};

loadNotice()
</script>