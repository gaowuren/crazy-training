<template>
  <div class="auth-page">
    <div class="auth-card card">
      <h1>登录</h1>
      <p class="hint">演示账号：demo / demo123</p>
      <el-form :model="form" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username"/>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" autocomplete="current-password" show-password/>
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width:100%" @click="onSubmit">登录</el-button>
      </el-form>
      <p class="switch">还没有账号？<router-link to="/register">去注册</router-link></p>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {useRoute, useRouter} from "vue-router";
import {ElMessage} from "element-plus";
import {login} from "../api/auth";
import {setAuth} from "../utils/request";

const router = useRouter();
const route = useRoute();
const loading = ref(false);
const form = reactive({username: "demo", password: "demo123"});

async function onSubmit() {
    if (!form.username || !form.password) {
        ElMessage.warning("请输入用户名和密码");
        return;
    }
    loading.value = true;
    try {
        const res = await login(form);
        if (res.code !== 0) {
            ElMessage.error(res.message || "登录失败");
            return;
        }
        setAuth(res.data.token, {
            userId: res.data.userId,
            username: res.data.username,
            nickname: res.data.nickname
        });
        ElMessage.success("登录成功");
        const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "/";
        await router.replace(redirect || "/");
    } catch (e) {
        ElMessage.error(e?.response?.data?.message || e.message || "登录失败");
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
  margin: 0 0 8px;
  font-size: 1.6rem;
}
.hint {
  margin: 0 0 20px;
  opacity: 0.7;
  font-size: 0.9rem;
}
.switch {
  margin-top: 16px;
  text-align: center;
}
</style>
