import request from "../utils/request";

export function getStatsOverview(range) {
    return request.get("/stats/overview", {params: {range}});
}

export function getStatsToday() {
    return request.get("/stats/today");
}
