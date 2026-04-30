/**
 * 관리자 페이지 공통 레이아웃.
 * Header + 콘텐츠 영역으로 구성된다.
 */
import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from './Header';

const AdminLayout = () => {
  return (
    <div>
      <Header />
      <main style={{ padding: '24px', maxWidth: '1200px', margin: '0 auto' }}>
        <Outlet />
      </main>
    </div>
  );
};

export default AdminLayout;
