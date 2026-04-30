/**
 * 관리자 페이지 상단 헤더/네비게이션 컴포넌트.
 * 매장명, 네비게이션 메뉴, 로그아웃 버튼을 표시한다.
 */
import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../contexts/AuthContext';
import './Header.css';

const Header = () => {
  const { t } = useTranslation();
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/admin/login');
  };

  return (
    <header className="header">
      <div className="header-left">
        <h1 className="header-title">{user?.storeName || t('common.appName')}</h1>
        <nav className="header-nav">
          <NavLink to="/admin/dashboard" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
            {t('nav.dashboard')}
          </NavLink>
          {user?.role === 'OWNER' && (
            <>
              <NavLink to="/admin/menus" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
                {t('nav.menus')}
              </NavLink>
              <NavLink to="/admin/managers" className={({ isActive }) => isActive ? 'nav-link active' : 'nav-link'}>
                {t('nav.managers')}
              </NavLink>
            </>
          )}
        </nav>
      </div>
      <div className="header-right">
        <span className="header-user">
          {user?.username} ({user?.role})
        </span>
        <button className="header-logout-btn" onClick={handleLogout}>
          {t('auth.logout')}
        </button>
      </div>
    </header>
  );
};

export default Header;
