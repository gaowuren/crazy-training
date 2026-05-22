import request from "../utils/request";

export function getBodyParts() {
    return request.get("/body-parts");
}
