import axios from "axios";
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "/api",
  timeout: 15000,
});
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("qf-token");
  if (token) config.headers.Authorization = "Bearer " + token;
  return config;
});
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response?.status === 401 &&
      !error.config?.url?.startsWith("/auth/login")
    ) {
      sessionStorage.removeItem("qf-token");
      window.dispatchEvent(new Event("qf-session-expired"));
    }
    return Promise.reject(error);
  },
);
export function apiError(error: unknown): {
  message: string;
  errors: Record<string, string>;
} {
  if (axios.isAxiosError(error))
    return {
      message:
        error.response?.data?.message ||
        (error.code === "ECONNABORTED"
          ? "A operação demorou. Confira a lista antes de tentar novamente."
          : "Não foi possível conectar. Verifique se o servidor está em execução."),
      errors: error.response?.data?.errors || {},
    };
  return { message: "Não foi possível concluir a operação.", errors: {} };
}
export function imageUrl(url: string) {
  const base = import.meta.env.VITE_API_URL;
  return base && url.startsWith("/uploads/")
    ? new URL(base, window.location.origin).origin + url
    : url;
}
