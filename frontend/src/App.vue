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
    </header>
    <main class="main-content">
      <router-view/>
    </main>
  </div>
</template>

<script setup>
import {computed} from "vue";
import {useRoute} from "vue-router";

const route = useRoute();
const activePath = computed(() => route.path);
</script>
