import {createRouter, createWebHistory} from "vue-router";
import HomeView from "../views/HomeView.vue";
import AddWorkoutView from "../views/AddWorkoutView.vue";
import HistoryView from "../views/HistoryView.vue";
import NutritionView from "../views/NutritionView.vue";
import FatLossView from "../views/FatLossView.vue";
import ExerciseManageView from "../views/ExerciseManageView.vue";
import StatsView from "../views/StatsView.vue";

const routes = [
    {path: "/", name: "home", component: HomeView},
    {path: "/add", name: "add", component: AddWorkoutView},
    {path: "/history", name: "history", component: HistoryView},
    {path: "/stats", name: "stats", component: StatsView},
    {path: "/exercises", name: "exercises", component: ExerciseManageView},
    {path: "/nutrition", name: "nutrition", component: NutritionView},
    {path: "/fat-loss", name: "fat-loss", component: FatLossView}
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;
