<template>
  <section>
    <div class="hero card">
      <h1>今日训练记录</h1>
      <p>记录今天的每一次努力，让进步可见。</p>
      <el-button type="primary" @click="$router.push('/add')">快速新增</el-button>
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
  </section>
</template>

<script setup>
import {computed, onMounted, ref} from "vue";
import {getWorkoutHistory} from "../api/workout";

const history = ref([]);
const today = new Date().toISOString().slice(0, 10);

const todayList = computed(() => history.value.filter((item) => item.date === today));

onMounted(async () => {
  const res = await getWorkoutHistory();
  history.value = res.data || [];
});
</script>
