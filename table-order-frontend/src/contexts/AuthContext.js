/**
 * 인증 상태 관리 Context.
 *
 * - 로그인/로그아웃 처리
 * - 토큰 및 사용자 정보 관리 (localStorage 연동)
 * - 앱 시작 시 저장된 토큰으로 인증 상태 복원
 * - ProtectedRoute와 함께 사용하여 인가 처리
 */
import React, { createContext, useContext, useState, useCallback, useEffect } from 'react';
import apiClient from '../services/ApiService';

const AuthContext = createContext(null);

/**
 * AuthContext를 사용하는 커스텀 훅.
 * @returns {{ user, isAuthenticated, isLoading, login, logout }}
 */
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth는 AuthProvider 내부에서 사용해야 합니다.');
  }
  return context;
};

/**
 * 인증 상태를 제공하는 Provider 컴포넌트.
 */
export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  /** 앱 시작 시 localStorage에서 인증 상태 복원 */
  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    const accessToken = localStorage.getItem('accessToken');

    if (storedUser && accessToken) {
      try {
        setUser(JSON.parse(storedUser));
      } catch {
        localStorage.removeItem('user');
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
      }
    }
    setIsLoading(false);
  }, []);

  /**
   * 관리자 로그인을 수행한다.
   *
   * @param {string} storeCode - 매장 코드
   * @param {string} username - 사용자명
   * @param {string} password - 비밀번호
   * @returns {Promise<Object>} 로그인 응답 데이터
   * @throws {Error} 인증 실패 시
   */
  const login = useCallback(async (storeCode, username, password) => {
    const response = await apiClient.post('/auth/admin/login', {
      storeCode,
      username,
      password,
    });

    const data = response.data.data;
    const userData = {
      username: data.username,
      role: data.role,
      storeId: data.storeId,
      storeName: data.storeName,
    };

    localStorage.setItem('accessToken', data.accessToken);
    localStorage.setItem('refreshToken', data.refreshToken);
    localStorage.setItem('user', JSON.stringify(userData));

    setUser(userData);
    return data;
  }, []);

  /**
   * 로그아웃을 수행한다.
   * 서버에 로그아웃 요청 후 로컬 상태를 초기화한다.
   */
  const logout = useCallback(async () => {
    try {
      await apiClient.post('/auth/admin/logout');
    } catch {
      // 로그아웃 API 실패해도 로컬 상태는 정리
    }

    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  const value = {
    user,
    isAuthenticated: !!user,
    isLoading,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
