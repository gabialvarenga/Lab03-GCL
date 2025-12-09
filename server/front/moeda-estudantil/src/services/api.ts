import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

// Constantes de configuração
const TOKEN_EXPIRATION_THRESHOLD_MS = 5 * 60 * 1000; // 5 minutos em milissegundos
const JWT_PAYLOAD_INDEX = 1; // Índice do payload no token JWT (formato: header.payload.signature)

// Endpoints públicos que não requerem autenticação
const PUBLIC_ENDPOINTS = {
  AUTH_LOGIN: '/auth/login',
  AUTH_REFRESH: '/auth/refresh',
  STUDENTS: '/students',
  COMPANIES: '/companies',
  INSTITUTIONS: '/institutions'
} as const;

// Chaves do localStorage para melhor rastreabilidade
const STORAGE_KEYS = {
  TOKEN: 'token',
  USER_ROLE: 'userRole',
  USER_ID: 'userId',
  USER_EMAIL: 'userEmail'
} as const;

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Função para decodificar JWT e verificar tempo de expiração
const isTokenExpiringSoon = (token: string): boolean => {
  try {
    const payload = JSON.parse(atob(token.split('.')[JWT_PAYLOAD_INDEX]));
    const expirationTime = payload.exp * 1000; // Converter para ms
    const currentTime = Date.now();
    const timeUntilExpiration = expirationTime - currentTime;
    
    return timeUntilExpiration < TOKEN_EXPIRATION_THRESHOLD_MS;
  } catch {
    return false;
  }
};

/**
 * Remove todos os dados de autenticação do localStorage
 */
const clearAuthData = (): void => {
  localStorage.removeItem(STORAGE_KEYS.TOKEN);
  localStorage.removeItem(STORAGE_KEYS.USER_ROLE);
  localStorage.removeItem(STORAGE_KEYS.USER_ID);
  localStorage.removeItem(STORAGE_KEYS.USER_EMAIL);
};

/**
 * Verifica se o endpoint é público (não requer autenticação)
 */
const isPublicEndpoint = (url: string | undefined, method: string | undefined): boolean => {
  if (!url) return false;
  
  // Endpoints de autenticação
  if (url.includes(PUBLIC_ENDPOINTS.AUTH_LOGIN) || url.includes(PUBLIC_ENDPOINTS.AUTH_REFRESH)) {
    return true;
  }
  
  // Cadastro de novos alunos e empresas (apenas POST)
  if (method === 'post' && (url === PUBLIC_ENDPOINTS.STUDENTS || url === PUBLIC_ENDPOINTS.COMPANIES)) {
    return true;
  }
  
  // Consulta de instituições
  if (url.includes(PUBLIC_ENDPOINTS.INSTITUTIONS)) {
    return true;
  }
  
  return false;
};

// Função para renovar o token
const refreshToken = async (): Promise<string | null> => {
  try {
    const currentToken = localStorage.getItem(STORAGE_KEYS.TOKEN);
    if (!currentToken) {
      console.log('Nenhum token para renovar');
      return null;
    }

    const response = await axios.post(
      `${API_BASE_URL}${PUBLIC_ENDPOINTS.AUTH_REFRESH}`,
      {},
      {
        headers: {
          Authorization: `Bearer ${currentToken}`,
        },
      }
    );

    const newToken = response.data.token;
    localStorage.setItem(STORAGE_KEYS.TOKEN, newToken);
    console.log('✓ Token renovado automaticamente');
    return newToken;
  } catch (error) {
    console.error('Erro ao renovar token:', error);
    clearAuthData();
    return null;
  }
};

// Add token to requests if available
api.interceptors.request.use(
  async (config) => {
    // Não adiciona token para endpoints públicos
    if (isPublicEndpoint(config.url, config.method)) {
      return config;
    }

    const token = localStorage.getItem(STORAGE_KEYS.TOKEN);
    if (token) {
      // Verifica se o token está próximo de expirar
      if (isTokenExpiringSoon(token)) {
        console.log('⚠ Token expirando em breve, renovando...');
        const newToken = await refreshToken();
        if (newToken) {
          config.headers.Authorization = `Bearer ${newToken}`;
        } else {
          config.headers.Authorization = `Bearer ${token}`;
        }
      } else {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle response errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - clear token and redirect to login
      clearAuthData();
      globalThis.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
