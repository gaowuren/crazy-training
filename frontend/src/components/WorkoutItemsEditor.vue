<template>
  <div class="items-wrap">
    <div v-for="(item, index) in modelValue" :key="index" class="card item-card">
      <div class="item-header">
        <h4>训练项目 {{ index + 1 }}</h4>
        <el-button type="danger" plain size="small" @click="removeItem(index)">删除</el-button>
      </div>
      <el-form-item label="训练部位">
        <el-select v-model="item.bodyPartCode" placeholder="选择部位" @change="onBodyPartChange(index)">
          <el-option v-for="part in bodyParts" :key="part.code" :label="part.name" :value="part.code"/>
        </el-select>
      </el-form-item>
      <el-form-item label="动作名称">
        <el-select v-model="item.actionName" placeholder="选择动作">
          <el-option
              v-for="action in actionOptionsMap[item.bodyPartCode] || []"
              :key="action"
              :label="action"
              :value="action"
          />
        </el-select>
      </el-form-item>

      <h5>每组明细</h5>
      <div v-for="(set, setIdx) in item.setDetails" :key="setIdx" class="set-row">
        <span class="set-label">第 {{ setIdx + 1 }} 组</span>
        <el-input-number v-model="set.reps" :min="1" placeholder="次数"/>
        <el-input-number v-model="set.weight" :min="0" :step="2.5" placeholder="重量kg"/>
        <el-input-number v-model="set.restSeconds" :min="0" placeholder="休息秒"/>
        <el-button type="danger" plain @click="removeSet(index, setIdx)">删组</el-button>
      </div>
      <el-button plain @click="addSet(index)">+ 添加一组</el-button>
    </div>
    <el-button class="add-item-btn" @click="addItem">+ 添加训练项目</el-button>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: Array,
    required: true
  },
  bodyParts: {
    type: Array,
    default: () => []
  },
  actionOptionsMap: {
    type: Object,
    default: () => ({})
  }
});
const emit = defineEmits(["update:modelValue"]);

function addItem() {
  emit("update:modelValue", [
    ...props.modelValue,
    {
      bodyPartCode: props.bodyParts[0]?.code || "",
      actionName: (props.actionOptionsMap[props.bodyParts[0]?.code || ""] || [])[0] || "",
      setDetails: [
        {reps: 12, weight: 40, restSeconds: 90}
      ]
    }
  ]);
}

function removeItem(index) {
  const items = [...props.modelValue];
  items.splice(index, 1);
  emit("update:modelValue", items);
}

function addSet(itemIndex) {
  const items = [...props.modelValue];
  items[itemIndex].setDetails.push({reps: 10, weight: 40, restSeconds: 90});
  emit("update:modelValue", items);
}

function removeSet(itemIndex, setIndex) {
  const items = [...props.modelValue];
  if (items[itemIndex].setDetails.length <= 1) {
    return;
  }
  items[itemIndex].setDetails.splice(setIndex, 1);
  emit("update:modelValue", items);
}

function onBodyPartChange(index) {
  const items = [...props.modelValue];
  const actionList = props.actionOptionsMap[items[index].bodyPartCode] || [];
  items[index].actionName = actionList[0] || "";
  emit("update:modelValue", items);
}
</script>
