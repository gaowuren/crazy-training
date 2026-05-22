<template>
  <section class="card nutrition-page">
    <h2>热量计算</h2>
    <el-form inline>
      <el-form-item label="体重 (kg)">
        <el-input-number v-model="form.weight" :min="1" :step="0.5"/>
      </el-form-item>
      <el-form-item label="目标">
        <el-select v-model="form.goal" style="width: 120px">
          <el-option label="增肌" value="gain"/>
          <el-option label="减脂" value="cut"/>
        </el-select>
      </el-form-item>
      <el-form-item label="碳循环">
        <el-select v-model="form.dayType" style="width: 120px">
          <el-option label="高碳日" value="high"/>
          <el-option label="普通日" value="normal"/>
          <el-option label="低碳日" value="low"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="calculate">计算</el-button>
      </el-form-item>
    </el-form>

    <div v-if="result" class="result-grid">
      <div class="card metric">BMR：{{ result.bmr }} kcal</div>
      <div class="card metric">建议热量：{{ result.targetCalories }} kcal</div>
      <div class="card metric">蛋白质：{{ result.protein }} g</div>
      <div class="card metric">碳水：{{ result.carbs }} g</div>
      <div class="card metric">脂肪：{{ result.fat }} g</div>
    </div>
  </section>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {calcNutrition} from "../api/nutrition";

const form = reactive({
  weight: 70,
  goal: "gain",
  dayType: "normal"
});
const result = ref(null);

async function calculate() {
  const res = await calcNutrition(form);
  if (res.code === 0) {
    result.value = res.data;
  } else {
    ElMessage.error(res.message);
  }
}
</script>
