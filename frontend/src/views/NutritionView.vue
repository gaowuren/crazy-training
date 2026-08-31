<template>
  <section class="card nutrition-page">
    <h2>热量计算</h2>
    <el-form inline>
      <el-form-item label="体重 (kg)">
        <el-input-number v-model="form.weight" :min="1" :step="0.5"/>
      </el-form-item>
      <el-form-item label="身高 (cm)">
        <el-input-number v-model="form.height" :min="100" :max="250" :step="1"/>
      </el-form-item>
      <el-form-item label="年龄">
        <el-input-number v-model="form.age" :min="10" :max="100" :step="1"/>
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender" style="width: 100px">
          <el-option label="男" value="male"/>
          <el-option label="女" value="female"/>
        </el-select>
      </el-form-item>
      <el-form-item label="活动水平">
        <el-select v-model="form.activityLevel" style="width: 140px">
          <el-option label="久坐" value="sedentary"/>
          <el-option label="轻度" value="light"/>
          <el-option label="中等" value="moderate"/>
          <el-option label="高强度" value="active"/>
          <el-option label="极高" value="very_active"/>
        </el-select>
      </el-form-item>
      <el-form-item label="目标">
        <el-select v-model="form.goal" style="width: 120px">
          <el-option label="增肌" value="gain"/>
          <el-option label="减脂" value="cut"/>
        </el-select>
      </el-form-item>
      <el-form-item v-if="form.goal === 'cut'" label="碳循环">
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
      <div class="card metric">TDEE（维持）：{{ result.tdee }} kcal</div>
      <div class="card metric">建议热量：{{ result.targetCalories }} kcal</div>
      <div class="card metric">蛋白质：{{ result.protein }} g</div>
      <div class="card metric">碳水：{{ result.carbs }} g</div>
      <div class="card metric">脂肪：{{ result.fat }} g</div>
    </div>
    <p v-if="result" class="formula-hint">
      BMR 采用 Mifflin-St Jeor 公式估算；TDEE = BMR × 活动系数。
      <span v-if="form.goal === 'cut'">减脂可按碳循环日调整碳水。</span>
      <span v-else>增肌期不做碳循环，碳水按稳定盈余分配。</span>
    </p>
  </section>
</template>

<script setup>
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {calcNutrition} from "../api/nutrition";

const form = reactive({
  weight: 70,
  height: 175,
  age: 30,
  gender: "male",
  activityLevel: "moderate",
  goal: "gain",
  dayType: "normal"
});
const result = ref(null);

async function calculate() {
  const payload = {...form};
  if (payload.goal === "gain") {
    delete payload.dayType;
  }
  const res = await calcNutrition(payload);
  if (res.code === 0) {
    result.value = res.data;
  } else {
    ElMessage.error(res.message);
  }
}
</script>

<style scoped>
.formula-hint {
  margin-top: 12px;
  font-size: 0.85rem;
  opacity: 0.65;
}
</style>
