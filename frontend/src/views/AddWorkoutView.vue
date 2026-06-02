<template>
  <section class="card">
    <h2>新增训练</h2>
    <div class="template-bar">
      <span>套用三分化模板：</span>
      <el-button size="small" @click="applyTemplate('push')">推日</el-button>
      <el-button size="small" @click="applyTemplate('pull')">拉日</el-button>
      <el-button size="small" @click="applyTemplate('legs')">腿日</el-button>
    </div>
    <el-form label-position="top">
      <div class="grid-two">
        <el-form-item label="训练日期">
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD"/>
        </el-form-item>
        <el-form-item label="训练名称">
          <el-input v-model="form.name" placeholder="如：胸部训练"/>
        </el-form-item>
      </div>
      <WorkoutItemsEditor v-model="form.items" :body-parts="bodyParts" :action-options-map="actionOptionsMap"/>
      <el-button type="primary" :loading="loading" @click="submit">保存训练</el-button>
    </el-form>
  </section>
</template>

<script setup>
import {onMounted, reactive, ref} from "vue";
import {useRoute} from "vue-router";
import {ElMessage} from "element-plus";
import {createWorkout} from "../api/workout";
import {getBodyParts} from "../api/bodyParts";
import {getExercisePresets} from "../api/exercisePresets";
import {getWorkoutTemplate} from "../api/workoutTemplates";
import WorkoutItemsEditor from "../components/WorkoutItemsEditor.vue";

const route = useRoute();
const loading = ref(false);
const bodyParts = ref([]);
const actionOptionsMap = ref({});
const form = reactive({
  date: new Date().toISOString().slice(0, 10),
  name: "",
  items: [
    {
      bodyPartCode: "",
      actionName: "",
      setDetails: [{reps: 12, weight: 40, restSeconds: 90}]
    }
  ]
});

async function loadActionMap() {
  const res = await getExercisePresets();
  const list = res.data || [];
  const map = {};
  list.forEach((item) => {
    if (!map[item.bodyPartCode]) map[item.bodyPartCode] = [];
    map[item.bodyPartCode].push(item.actionName);
  });
  actionOptionsMap.value = map;
}

async function applyTemplate(code) {
  const res = await getWorkoutTemplate(code);
  if (res.code !== 0) {
    ElMessage.error(res.message);
    return;
  }
  const tpl = res.data;
  form.name = tpl.name;
  form.items = tpl.items.map((item) => ({
    bodyPartCode: item.bodyPartCode,
    actionName: item.actionName,
    setDetails: item.setDetails.map((s) => ({...s}))
  }));
  ElMessage.success(`已套用${tpl.name}模板`);
}

async function submit() {
  try {
    loading.value = true;
    const payload = {
      date: form.date,
      name: form.name,
      items: form.items.map((item) => ({
        bodyPartCode: item.bodyPartCode,
        actionName: item.actionName,
        setDetails: item.setDetails
      }))
    };
    const res = await createWorkout(payload);
    if (res.code === 0) {
      ElMessage.success("保存成功");
      form.name = "";
    } else {
      ElMessage.error(res.message);
    }
  } catch (e) {
    ElMessage.error(e.message || "提交失败");
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  const partsRes = await getBodyParts();
  bodyParts.value = partsRes.data || [];
  await loadActionMap();
  if (bodyParts.value.length > 0) {
    form.items[0].bodyPartCode = bodyParts.value[0].code;
    form.items[0].actionName = (actionOptionsMap.value[form.items[0].bodyPartCode] || [])[0] || "";
  }
  const templateCode = route.query.template;
  if (templateCode) {
    await applyTemplate(String(templateCode));
  }
});
</script>
