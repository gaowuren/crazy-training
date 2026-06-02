<template>
  <section class="card">
    <h2>历史记录</h2>
    <el-table :data="list" stripe>
      <el-table-column prop="date" label="日期" width="150"/>
      <el-table-column prop="name" label="训练名称"/>
      <el-table-column prop="itemCount" label="项目数" width="100"/>
      <el-table-column label="操作" width="220">
        <template #default="{row}">
          <el-button size="small" @click="showDetail(row.id)">详情</el-button>
          <el-button size="small" type="danger" plain @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" title="训练详情" width="720px">
      <div v-if="detail">
        <p><strong>{{ detail.name }}</strong> / {{ detail.date }}</p>
        <div v-for="item in detail.items" :key="item.id" class="card detail-item">
          <h4>{{ item.actionName }}（{{ item.bodyPartName }}）</h4>
          <p>组数：{{ item.sets }}</p>
          <div v-for="(set, idx) in item.setDetails" :key="idx" class="set-line">
            第{{ idx + 1 }}组：{{ set.reps }}次 / {{ set.weight }}kg / 休息{{ set.restSeconds }}秒
          </div>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script setup>
import {onMounted, ref, watch} from "vue";
import {useRoute} from "vue-router";
import {ElMessage, ElMessageBox} from "element-plus";
import {deleteWorkout, getWorkoutDetail, getWorkoutHistory} from "../api/workout";

const route = useRoute();
const list = ref([]);
const detail = ref(null);
const detailVisible = ref(false);

async function loadData() {
  const res = await getWorkoutHistory();
  list.value = res.data || [];
}

async function showDetail(id) {
  const res = await getWorkoutDetail(id);
  if (res.code === 0) {
    detail.value = res.data;
    detailVisible.value = true;
  } else {
    ElMessage.error(res.message);
  }
}

async function remove(id) {
  await ElMessageBox.confirm("确认删除这条训练记录吗？", "提示", {type: "warning"});
  const res = await deleteWorkout(id);
  if (res.code === 0) {
    ElMessage.success("已删除");
    await loadData();
  } else {
    ElMessage.error(res.message);
  }
}

onMounted(async () => {
  await loadData();
  if (route.query.id) {
    await showDetail(Number(route.query.id));
  }
});

watch(() => route.query.id, async (id) => {
  if (id) await showDetail(Number(id));
});
</script>
