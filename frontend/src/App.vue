<template>
  <div class="app-shell">
    <header class="top-nav card">
      <div class="brand">疯狂训练</div>
      <el-menu class="nav-menu" mode="horizontal" :default-active="activePath" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/add">新增训练</el-menu-item>
        <el-menu-item index="/history">历史记录</el-menu-item>
        <el-menu-item index="/stats">数据统计</el-menu-item>
        <el-menu-item index="/exercises">动作库</el-menu-item>
        <el-menu-item index="/nutrition">热量计算</el-menu-item>
        <el-menu-item index="/fat-loss">减脂菜单</el-menu-item>
      </el-menu>
      <div class="user-area">
        <template v-if="user">
          <span class="nickname">{{ user.nickname || user.username }}</span>
          <el-button link type="primary" @click="onLogout">退出</el-button>
        </template>
        <template v-else>
          <el-button link type="primary" @click="$router.push('/login')">登录</el-button>
        </template>
      </div>
    </header>
    <main class="main-content">
      <router-view/>
    </main>
  </div>
</template>

<script setup>
import {ref, watch} from "vue";
import {useRoute, useRouter} from "vue-router";
import {clearAuth, getUser} from "./utils/request";

const route = useRoute();
const router = useRouter();
const activePath = ref(route.path);
const user = ref(getUser());

watch(
    () => route.fullPath,
    () => {
        activePath.value = route.path;
        user.value = getUser();
    },
    {immediate: true}
);

function onLogout() {
    clearAuth();
    user.value = null;
    router.push("/login");
}
</script>

<style scoped>
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
  white-space: nowrap;
}
.nickname {
  opacity: 0.85;
  font-size: 0.9rem;
}
</style>
