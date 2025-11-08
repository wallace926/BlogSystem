<script setup>
import {ref,onMounted} from "vue"
import request from "../../utils/request"
import *as echarts from "echarts";

onMounted(() => {
  const chartDom = document.getElementById('main');
  const myChart = echarts.init(chartDom);
  const option={
    title: {
      text: 'Number of Blogs by Category',
      subtext: '',
      left: 'center'
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: 'Access From',
        type: 'pie',
        radius: '50%',
        data: [],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  };

  request.get("/blog/count").then(res => {
    option.series[0].data = res.data
    option && myChart.setOption(option);
  })
})



const users = ref([])
const loadUser = () => {
  request.get("/user").then(res => {
    users.value = res.data
  })
}
loadUser()

const blogs = ref([])
const loadBlog = () => {
  request.get("/blog").then(res => {
    blogs.value = res.data
  })
}
loadBlog()
</script>

<template>
  <div style="padding:10px;width:100%;display:flex;gap:20px">
    <el-card style="flex:1">
      Number of users：{{users.length}}
    </el-card>
    <el-card style="flex:1">
      Number of blogs：{{blogs.length}}
    </el-card>
  </div>
  <div style="width:100%;height:600px;margin-top: 50px" id="main">

  </div>
</template>

<style scoped lang="scss">

</style>