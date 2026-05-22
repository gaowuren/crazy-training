import request from "../utils/request";

export function getExercisePresets(bodyPartCode) {
    return request.get("/exercise-presets", {params: {bodyPartCode}});
}
