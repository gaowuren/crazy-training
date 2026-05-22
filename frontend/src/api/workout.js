import request from "../utils/request";

export function createWorkout(payload) {
    return request.post("/workout", payload);
}

export function getWorkoutDetail(id) {
    return request.get(`/workout/${id}`);
}

export function deleteWorkout(id) {
    return request.delete(`/workout/${id}`);
}

export function getWorkoutHistory() {
    return request.get("/workout/history");
}
