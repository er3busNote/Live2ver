export interface ApiResponse<T = unknown> {
  success: boolean;
  code: string;
  message: string;
  data: T;
  timestamp: string;
}

export type ResponseData<T = unknown> = ApiResponse<T>;
