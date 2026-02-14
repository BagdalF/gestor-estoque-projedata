import axios from "axios";
import type { AxiosInstance } from "axios";

const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Products API
export const productsAPI = {
  list: () => apiClient.get("/products"),
  getById: (id: number) => apiClient.get(`/products/${id}`),
  create: (data: any) => apiClient.post("/products", data),
  update: (id: number, data: any) => apiClient.put(`/products/${id}`, data),
  delete: (id: number) => apiClient.delete(`/products/${id}`),
};

// Product Components API
export const productComponentsAPI = {
  list: (productId: number) =>
    apiClient.get(`/products/${productId}/components`),
  create: (productId: number, data: any) =>
    apiClient.post(`/products/${productId}/components`, data),
  update: (productId: number, id: number, data: any) =>
    apiClient.put(`/products/${productId}/components/${id}`, data),
  delete: (productId: number, id: number) =>
    apiClient.delete(`/products/${productId}/components/${id}`),
};

// Raw Materials API
export const rawMaterialsAPI = {
  list: () => apiClient.get("/raw-materials"),
  getById: (id: number) => apiClient.get(`/raw-materials/${id}`),
  create: (data: any) => apiClient.post("/raw-materials", data),
  update: (id: number, data: any) =>
    apiClient.put(`/raw-materials/${id}`, data),
  delete: (id: number) => apiClient.delete(`/raw-materials/${id}`),
};

// Production API
export const productionAPI = {
  suggestions: () => apiClient.get("/production/suggestions"),
};

export default apiClient;
