import request from "../utils/request";

export function getWorkoutTemplates() {
    return request.get("/workout-templates");
}

export function getWorkoutTemplate(code) {
    return request.get(`/workout-templates/${code}`);
}
