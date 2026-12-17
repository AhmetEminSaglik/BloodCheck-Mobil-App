import axios from 'axios';
import ApiUrl from '../components/ApiURL/ApiURL';
import { clearSession, getToken } from '../auth/auth';

// Her istege Authorization: Bearer <token> basligini ekleyen axios istemcisi.
const apiClient = axios.create({ baseURL: ApiUrl.BASE_URL });

apiClient.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Suresi dolmus/gecersiz token: oturumu temizle, sayfa login'e yonlendirir.
    if (error.response && error.response.status === 401) {
      clearSession();
    }
    return Promise.reject(error);
  }
);

export default apiClient;
