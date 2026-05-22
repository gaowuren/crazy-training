import request from "../utils/request";

export function calcNutrition(params) {
    return request.get("/nutrition/calc", {params});
}
