/**
 * 관리자 로그인 페이지.
 *
 * US-A01: 매장 식별자, 사용자명, 비밀번호로 로그인하여 관리 시스템에 접근한다.
 *
 * - 클라이언트 측 필수값 검증
 * - 서버 에러 메시지 표시 (인증 실패, 계정 잠금 등)
 * - 로그인 성공 시 대시보드로 이동
 * - 이미 로그인 상태이면 대시보드로 리다이렉트
 */
import React, { useState } from 'react';
import { useNavigate, Navigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../contexts/AuthContext';
import ErrorMessage from '../../components/shared/ErrorMessage';
import './AdminLoginPage.css';

const AdminLoginPage = () => {
  const { t } = useTranslation();
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    storeCode: '',
    username: '',
    password: '',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  // 이미 로그인 상태이면 대시보드로 리다이렉트
  if (isAuthenticated) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  /** 입력값 변경 핸들러 */
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    // 입력 시 해당 필드 에러 초기화
    if (errors[name]) {
      setErrors((prev) => ({ ...prev, [name]: '' }));
    }
    if (serverError) {
      setServerError('');
    }
  };

  /** 클라이언트 측 폼 검증 */
  const validate = () => {
    const newErrors = {};
    if (!formData.storeCode.trim()) {
      newErrors.storeCode = t('common.required');
    }
    if (!formData.username.trim()) {
      newErrors.username = t('common.required');
    }
    if (!formData.password.trim()) {
      newErrors.password = t('common.required');
    }
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  /** 로그인 폼 제출 핸들러 */
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    setIsSubmitting(true);
    setServerError('');

    try {
      await login(formData.storeCode, formData.username, formData.password);
      navigate('/admin/dashboard', { replace: true });
    } catch (error) {
      const errorData = error.response?.data;
      if (errorData?.error?.message) {
        setServerError(errorData.error.message);
      } else if (error.response?.status === 429) {
        setServerError(t('auth.accountLocked'));
      } else {
        setServerError(t('auth.loginFailed'));
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-header">
          <h1 className="login-title">{t('common.appName')}</h1>
          <p className="login-subtitle">{t('auth.login')}</p>
        </div>

        {serverError && (
          <div className="login-error">
            <ErrorMessage message={serverError} />
          </div>
        )}

        <form className="login-form" onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label className="form-label" htmlFor="storeCode">
              {t('auth.storeCode')}
            </label>
            <input
              id="storeCode"
              name="storeCode"
              type="text"
              className={`form-input ${errors.storeCode ? 'error' : ''}`}
              placeholder={t('auth.storeCodePlaceholder')}
              value={formData.storeCode}
              onChange={handleChange}
              autoComplete="off"
              autoFocus
            />
            {errors.storeCode && (
              <span className="field-error">{errors.storeCode}</span>
            )}
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="username">
              {t('auth.username')}
            </label>
            <input
              id="username"
              name="username"
              type="text"
              className={`form-input ${errors.username ? 'error' : ''}`}
              placeholder={t('auth.usernamePlaceholder')}
              value={formData.username}
              onChange={handleChange}
              autoComplete="username"
            />
            {errors.username && (
              <span className="field-error">{errors.username}</span>
            )}
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="password">
              {t('auth.password')}
            </label>
            <input
              id="password"
              name="password"
              type="password"
              className={`form-input ${errors.password ? 'error' : ''}`}
              placeholder={t('auth.passwordPlaceholder')}
              value={formData.password}
              onChange={handleChange}
              autoComplete="current-password"
            />
            {errors.password && (
              <span className="field-error">{errors.password}</span>
            )}
          </div>

          <button
            type="submit"
            className="login-btn"
            disabled={isSubmitting}
          >
            {isSubmitting ? t('common.loading') : t('auth.loginButton')}
          </button>
        </form>
      </div>
    </div>
  );
};

export default AdminLoginPage;
