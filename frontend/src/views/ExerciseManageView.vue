<template>
  <section class="card">
    <div class="page-header">
      <h2>动作库管理</h2>
      <el-button type="primary" @click="openCreate">新增动作</el-button>
    </div>
    <el-table :data="list" stripe>
      <el-table-column prop="bodyPartName" label="部位" width="120"/>
      <el-table-column prop="actionName" label="动作名称"/>
      <el-table-column prop="sort" label="排序" width="80"/>
      <el-table-column label="类型" width="100">
        <template #default="{row}">
          <el-tag :type="row.isBuiltin ? 'info' : 'success'">{{ row.isBuiltin ? '内置' : '自定义' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" plain :disabled="row.isBuiltin" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑动作' : '新增动作'" width="480px">
      <el-form label-position="top">
        <el-form-item v-if="!editingId" label="训练部位">
          <el-select v-model="form.bodyPartCode" placeholder="选择部位">
            <el-option v-for="part in bodyParts" :key="part.code" :label="part.name" :value="part.code"/>
          </el-select>
        </el-form-item>
        <el-form-item label="动作名称">
          <el-input v-model="form.actionName"/>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import {onMounted, reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {getBodyParts} from "../api/bodyParts";
import {createExercisePreset, deleteExercisePreset, getExercisePresets, updateExercisePreset} from "../api/exercisePresets";

const list = ref([]);
const bodyParts = ref([]);
const dialogVisible = ref(false);
const editingId = ref(null);
const form = reactive({
  bodyPartCode: "",
  actionName: "",
  sort: 99
});

async function loadData() {
  const res = await getExercisePresets();
  list.value = res.data || [];
}

function openCreate() {
  editingId.value = null;
  form.bodyPartCode = bodyParts.value[0]?.code || "";
  form.actionName = "";
  form.sort = 99;
  dialogVisible.value = true;
}

function openEdit(row) {
  editingId.value = row.id;
  form.bodyPartCode = row.bodyPartCode;
  form.actionName = row.actionName;
  form.sort = row.sort;
  dialogVisible.value = true;
}

async function save() {
  try {
    if (editingId.value) {
      const res = await updateExercisePreset(editingId.value, {actionName: form.actionName, sort: form.sort});
      if (res.code !== 0) throw new Error(res.message);
    } else {
      const res = await createExercisePreset(form);
      if (res.code !== 0) throw new Error(res.message);
    }
    ElMessage.success("保存成功");
    dialogVisible.value = false;
    await loadData();
  } catch (e) {
    ElMessage.error(e.message || "保存失败");
  }
}

async function remove(id) {
  await ElMessageBox.confirm("确认删除该动作吗？", "提示", {type: "warning"});
  const res = await deleteExercisePreset(id);
  if (res.code === 0) {
    ElMessage.success("已删除");
    await loadData();
  } else {
    ElMessage.error(res.message);
  }
}

onMounted(async () => {
  const partsRes = await getBodyParts();
  bodyParts.value = partsRes.data || [];
  await loadData();
});
</script>
