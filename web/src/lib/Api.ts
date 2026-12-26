import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from "axios";
import type { ApiResponse } from "@/types/response";
import type { TokenData } from "@/types/auth";

class Api {
  private instance: AxiosInstance;
  private baseURL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:9080";

  constructor() {
    this.instance = axios.create({
      baseURL: this.baseURL,
      withCredentials: true,
      headers: { "Content-Type": "application/json" },
    });

    this.instance.interceptors.request.use(async (config) => {
      const value = localStorage.getItem("live2ver.tokens");
      if (value) {
        const tokens = JSON.parse(value) as Partial<TokenData>;
        if (tokens.accessToken) config.headers.Authorization = `Bearer ${tokens.accessToken}`;
      }
      return config;
    });

    this.instance.interceptors.response.use(
      (response: AxiosResponse) => response,
      async (error: { response?: { status?: number }; config?: InternalAxiosRequestConfig & { _retry?: boolean } }) => {
        const request = error.config;
        if (error.response?.status === 401 && request && !request._retry) {
          request._retry = true;
          const value = localStorage.getItem("live2ver.tokens");
          if (value) {
            try {
              const tokens = JSON.parse(value) as TokenData;
              const { data } = await axios.post<ApiResponse<TokenData>>(
                `${this.baseURL}/api/v1/auth/refresh`,
                { refreshToken: tokens.refreshToken },
              );
              localStorage.setItem("live2ver.tokens", JSON.stringify(data.data));
              request.headers.Authorization = `Bearer ${data.data.accessToken}`;
              return this.instance(request);
            } catch {
              localStorage.removeItem("live2ver.tokens");
              if (window.location.pathname.startsWith("/dashboard")) {
                window.location.assign(`/login?callbackUrl=${encodeURIComponent(window.location.pathname)}`);
              }
            }
          }
        }
        return Promise.reject(error);
      },
    );
  }

  get<T>(url: string, config?: AxiosRequestConfig) {
    return this.instance.get<T>(url, config);
  }

  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return this.instance.post<T>(url, data, config);
  }

  patch<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return this.instance.patch<T>(url, data, config);
  }

  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return this.instance.put<T>(url, data, config);
  }

  delete<T>(url: string, config?: AxiosRequestConfig) {
    return this.instance.delete<T>(url, config);
  }
}

export const api = new Api();
