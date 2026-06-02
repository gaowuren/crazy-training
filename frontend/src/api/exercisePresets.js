import request from "../utils/request";

export function getExercisePresets(bodyPartCode) {
    return request.get("/exercise-presets", {params: {bodyPartCode}});
}

export function createExercisePreset(payload) {
    return request.post("/exercise-presets", payload);
}

export function updateExercisePreset(id, payload) {
    return request.put(`/exercise-presets/${id}`, payload);
}

export function deleteExercisePreset(id) {
    return request.delete(`/exercise-presets/${id}`);
}
