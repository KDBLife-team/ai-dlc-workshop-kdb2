/**
 * 애플리케이션 루트 컴포넌트.
 * 전체 라우팅 구조를 정의한다.
 */
import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import ProtectedRoute from './components/shared/ProtectedRoute';
import AdminLayout from './components/shared/AdminLayout';
import AdminLoginPage from './pages/admin/AdminLoginPage';
import ManagerAccountPage from './pages/admin/ManagerAccountPage';
import DashboardPlaceholder from './pages/admin/DashboardPlaceholder';

function App() {
  return (
    <Routes>
      {/* 관리자 로그인 (공개) */}
      <Route path="/admin/login" element={<AdminLoginPage />} />

      {/* 관리자 보호 영역 */}
      <Route element={<ProtectedRoute roles={['OWNER', 'MANAGER']} />}>
        <Route element={<AdminLayout />}>
          <Route path="/admin/dashboard" element={<DashboardPlaceholder />} />

          {/* 점주 전용 */}
          <Route element={<ProtectedRoute roles={['OWNER']} />}>
            <Route path="/admin/managers" element={<ManagerAccountPage />} />
          </Route>
        </Route>
      </Route>

      {/* 기본 리다이렉트 */}
      <Route path="/" element={<Navigate to="/admin/login" replace />} />
      <Route path="*" element={<Navigate to="/admin/login" replace />} />
    </Routes>
  );
}

export default App;
