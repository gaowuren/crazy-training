<template>
  <section class="card">
    <div class="page-header">
      <h2>数据统计</h2>
      <el-radio-group v-model="range" @change="loadData">
        <el-radio-button label="week">近7天</el-radio-button>
        <el-radio-button label="month">近30天</el-radio-button>
      </el-radio-group>
    </div>

    <div class="kpi-grid">
      <div class="card kpi-card">训练次数<span>{{ stats.workoutCount || 0 }}</span></div>
      <div class="card kpi-card">总组数<span>{{ stats.totalSets || 0 }}</span></div>
      <div class="card kpi-card">总容量(kg)<span>{{ formatNum(stats.totalVolume) }}</span></div>
    </div>

    <div class="chart-grid">
      <div class="card chart-card">
        <h3>部位组数分布</h3>
        <div ref="pieRef" class="chart-box"/>
      </div>
      <div class="card chart-card">
        <h3>训练趋势</h3>
        <div ref="lineRef" class="chart-box"/>
      </div>
    </div>
  </section>
</template>

<script setup>
import {nextTick, onMounted, ref} from "vue";
import * as echarts from "echarts";
import {getStatsOverview} from "../api/stats";

const range = ref("week");
const stats = ref({});
const pieRef = ref(null);
const lineRef = ref(null);
let pieChart;
let lineChart;

function formatNum(val) {
  if (val == null) return 0;
  return Number(val).toFixed(0);
}

function renderCharts(data) {
  const partData = Object.entries(data.bodyPartSets || {}).map(([name, value]) => ({name, value}));
  pieChart?.setOption({
    tooltip: {trigger: "item"},
    series: [{
      type: "pie",
      radius: ["40%", "70%"],
      data: partData.length ? partData : [{name: "暂无数据", value: 1}],
      label: {color: "#eaf0ff"}
    }]
  });

  const trend = data.trend || [];
  lineChart?.setOption({
    tooltip: {trigger: "axis"},
    legend: {data: ["组数", "容量"], textStyle: {color: "#ccc"}},
    xAxis: {type: "category", data: trend.map((t) => t.date), axisLabel: {color: "#aaa"}},
    yAxis: {type: "value", axisLabel: {color: "#aaa"}},
    series: [
      {name: "组数", type: "line", smooth: true, data: trend.map((t) => t.totalSets)},
      {name: "容量", type: "line", smooth: true, data: trend.map((t) => Number(t.totalVolume || 0))}
    ]
  });
}

async function loadData() {
  const res = await getStatsOverview(range.value);
  stats.value = res.data || {};
  await nextTick();
  if (!pieChart && pieRef.value) pieChart = echarts.init(pieRef.value);
  if (!lineChart && lineRef.value) lineChart = echarts.init(lineRef.value);
  renderCharts(stats.value);
}

onMounted(loadData);
</script>
