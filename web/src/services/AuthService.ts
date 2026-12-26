import { api } from "@/lib/Api";
import type { LoginData, SignupData, TokenData } from "@/types/auth";
import type { ApiResponse } from "@/types/response";

export const AuthService = {
  signup: async (payload: SignupData) => {
    const { data } = await api.post<ApiResponse<TokenData>>("/api/v1/auth/signup", payload);
    return data.data;
  },
  login: async (credentials: LoginData) => {
    const { data } = await api.post<ApiResponse<TokenData>>("/api/v1/auth/login", credentials);
    return data.data;
  },
  refreshToken: async (refreshToken: string) => {
    const { data } = await api.post<ApiResponse<TokenData>>("/api/v1/auth/refresh", {
      refreshToken,
    });
    return data.data;
  },
  logout: async (refreshToken?: string) => {
    await api.post("/api/v1/auth/logout", refreshToken ? { refreshToken } : {});
  },
};
