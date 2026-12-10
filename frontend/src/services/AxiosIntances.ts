import axios from "axios";
import { getAccessToken } from "./tokenStore";

const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    "Content-Type": "application/json"
  },
  timeout: 10000
});

axiosInstance.interceptors.request.use(
  (config) => {
    const token = getAccessToken();
    
    if (token) {
      config.headers.set("Authorization", `Bearer ${token}`);
    }
    
    return config;
  },
  (error) => Promise.reject(error)
);

export default axiosInstance;
