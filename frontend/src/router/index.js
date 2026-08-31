import {createRouter, createWebHistory} from "vue-router";
import HomeView from "../views/HomeView.vue";
import AddWorkoutView from "../views/AddWorkoutView.vue";
import HistoryView from "../views/HistoryView.vue";
import NutritionView from "../views/NutritionView.vue";
import FatLossView from "../views/FatLossView.vue";
import ExerciseManageView from "../views/ExerciseManageView.vue";
import StatsView from "../views/StatsView.vue";
import LoginView from "../views/LoginView.vue";
import RegisterView from "../views/RegisterView.vue";
import {getToken} from "../utils/request";

const routes = [
    {path: "/login", name: "login", component: LoginView, meta: {public: true}},
    {path: "/register", name: "register", component: RegisterView, meta: {public: true}},
    {path: "/", name: "home", component: HomeView},
    {path: "/add", name: "add", component: AddWorkoutView},
    {path: "/history", name: "history", component: HistoryView},
    {path: "/stats", name: "stats", component: StatsView},
    {path: "/exercises", name: "exercises", component: ExerciseManageView},
    {path: "/nutrition", name: "nutrition", component: NutritionView, meta: {public: true}},
    {path: "/fat-loss", name: "fat-loss", component: FatLossView, meta: {public: true}}
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

/** 未标 public 的路由需登录；营养相关页允许游客访问 */
router.beforeEach((to) => {
    if (to.meta.public) {
        return true;
    }
    if (!getToken()) {
        return {path: "/login", query: {redirect: to.fullPath}};
    }
    return true;
});

export default router;
