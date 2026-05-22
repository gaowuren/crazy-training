<template>
  <section class="card nutrition-page">
    <h2>减脂菜单</h2>
    <p class="subtle-text">此页面默认按减脂目标计算热量与三大营养素。</p>
    <el-form inline>
      <el-form-item label="体重 (kg)">
        <el-input-number v-model="form.weight" :min="1" :step="0.5"/>
      </el-form-item>
      <el-form-item label="碳循环">
        <el-select v-model="form.dayType" style="width: 120px">
          <el-option label="高碳日" value="high"/>
          <el-option label="普通日" value="normal"/>
          <el-option label="低碳日" value="low"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="calculate">计算减脂方案</el-button>
      </el-form-item>
    </el-form>

    <div v-if="result" class="result-grid">
      <div class="card metric">BMR：{{ result.bmr }} kcal</div>
      <div class="card metric">减脂目标热量：{{ result.targetCalories }} kcal</div>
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
  dayType: "normal"
});

const result = ref(null);

async function calculate() {
  const res = await calcNutrition({
    weight: form.weight,
    goal: "cut",
    dayType: form.dayType
  });

  if (res.code === 0) {
    result.value = res.data;
  } else {
    ElMessage.error(res.message);
  }
}
</script>
