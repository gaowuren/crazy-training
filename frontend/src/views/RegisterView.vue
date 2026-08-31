<template>
  <div class="auth-page">
    <div class="auth-card card">
      <h1>注册</h1>
      <el-form :model="form" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username"/>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="可选"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" autocomplete="new-password" show-password/>
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width:100%" @click="onSubmit">注册并登录</el-button>
      </el-form>
      <p class="switch">已有账号？<router-link to="/login">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {useRouter} from "vue-router";
import {ElMessage} from "element-plus";
import {register} from "../api/auth";
import {setAuth} from "../utils/request";

const router = useRouter();
const loading = ref(false);
const form = reactive({username: "", nickname: "", password: ""});

async function onSubmit() {
    if (!form.username || !form.password) {
        ElMessage.warning("请填写用户名和密码");
        return;
    }
    loading.value = true;
    try {
        const res = await register(form);
        if (res.code !== 0) {
            ElMessage.error(res.message || "注册失败");
            return;
        }
        setAuth(res.data.token, {
            userId: res.data.userId,
            username: res.data.username,
            nickname: res.data.nickname
        });
        ElMessage.success("注册成功");
        await router.replace("/");
    } catch (e) {
        ElMessage.error(e?.response?.data?.message || e.message || "注册失败");
    } finally {
        loading.value = false;
    }
}
</script>

<style scoped>
.auth-page {
  min-height: 70vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
.auth-card {
  width: min(420px, 100%);
  padding: 28px;
}
.auth-card h1 {
  margin: 0 0 20px;
  font-size: 1.6rem;
}
.switch {
  margin-top: 16px;
  text-align: center;
}
</style>
