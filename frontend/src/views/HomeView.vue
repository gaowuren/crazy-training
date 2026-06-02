<template>
  <section>
    <div class="hero card">
      <h1>今日训练记录</h1>
      <p>记录今天的每一次努力，让进步可见。</p>
      <div class="hero-actions">
        <el-button type="primary" @click="$router.push('/add')">快速新增</el-button>
        <el-button @click="$router.push('/stats')">数据统计</el-button>
      </div>
    </div>

    <div class="kpi-grid">
      <div class="card kpi-card">今日训练<span>{{ todayStats.workoutCount || 0 }}</span></div>
      <div class="card kpi-card">今日组数<span>{{ todayStats.totalSets || 0 }}</span></div>
      <div class="card kpi-card">今日容量(kg)<span>{{ formatNum(todayStats.totalVolume) }}</span></div>
    </div>

    <div class="card">
      <h3>三分化快捷入口</h3>
      <div class="quick-links">
        <el-button @click="goTemplate('push')">推日模板</el-button>
        <el-button @click="goTemplate('pull')">拉日模板</el-button>
        <el-button @click="goTemplate('legs')">腿日模板</el-button>
        <el-button @click="$router.push('/exercises')">动作库</el-button>
      </div>
    </div>

    <div class="card">
      <h3>今日数据</h3>
      <el-empty v-if="todayList.length === 0" description="今天还没有训练记录"/>
      <el-space v-else direction="vertical" fill>
        <div v-for="record in todayList" :key="record.id" class="list-row">
          <span>{{ record.name }}</span>
          <el-tag>{{ record.date }}</el-tag>
        </div>
      </el-space>
    </div>

    <div class="card">
      <h3>最近训练</h3>
      <el-empty v-if="recentList.length === 0" description="暂无历史记录"/>
      <el-space v-else direction="vertical" fill>
        <div v-for="record in recentList" :key="record.id" class="list-row clickable" @click="goHistory(record.id)">
          <span>{{ record.name }}</span>
          <el-tag type="info">{{ record.date }} · {{ record.itemCount }}项</el-tag>
        </div>
      </el-space>
    </div>
  </section>
</template>

<script setup>
import {computed, onMounted, ref} from "vue";
import {useRouter} from "vue-router";
import {getStatsToday} from "../api/stats";
import {getWorkoutHistory} from "../api/workout";

const router = useRouter();
const history = ref([]);
const todayStats = ref({});
const today = new Date().toISOString().slice(0, 10);

const todayList = computed(() => history.value.filter((item) => item.date === today));
const recentList = computed(() => history.value.slice(0, 5));

function formatNum(val) {
  if (val == null) return 0;
  return Number(val).toFixed(0);
}

function goTemplate(code) {
  router.push({path: "/add", query: {template: code}});
}

function goHistory(id) {
  router.push({path: "/history", query: {id}});
}

onMounted(async () => {
  const [historyRes, todayRes] = await Promise.all([getWorkoutHistory(), getStatsToday()]);
  history.value = historyRes.data || [];
  todayStats.value = todayRes.data || {};
});
</script>
