import axios from "axios";

/** localStorage keys：登录 Token 与用户摘要 */
const TOKEN_KEY = "ct_token";
const USER_KEY = "ct_user";

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function getUser() {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
        return JSON.parse(raw);
    } catch {
        return null;
    }
}

export function setAuth(token, user) {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearAuth() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
}

/** 统一走网关 /api；请求自动带 Bearer，401 清登录态并跳转登录页 */
const request = axios.create({
    baseURL: import.meta.env.VITE_API_BASE || "http://localhost:8080/api",
    timeout: 10000
});

request.interceptors.request.use((config) => {
    const token = getToken();
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

request.interceptors.response.use(
    (response) => response.data,
    (error) => {
        if (error.response && error.response.status === 401) {
            clearAuth();
            if (window.location.pathname !== "/login" && window.location.pathname !== "/register") {
                window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname)}`;
            }
        }
        return Promise.reject(error);
    }
);

export default request;
