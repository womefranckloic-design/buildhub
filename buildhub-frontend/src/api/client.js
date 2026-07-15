import axios from "axios";

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
});

client.interceptors.request.use((config) => {
  const token = localStorage.getItem("buildhub_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem("buildhub_token");
      localStorage.removeItem("buildhub_user");
      if (!window.location.pathname.startsWith("/connexion")) {
        window.location.href = "/connexion";
      }
    }
    return Promise.reject(error);
  }
);

export default client;

export function extractErrorMessage(error) {
  return (
    error?.response?.data?.message ||
    error?.response?.data?.erreur ||
    "Une erreur est survenue. Merci de reessayer."
  );
}
