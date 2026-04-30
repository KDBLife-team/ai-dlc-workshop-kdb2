/**
 * 로딩 스피너 컴포넌트.
 * 데이터 로딩 중 사용자에게 대기 상태를 알린다.
 */
import React from 'react';
import { useTranslation } from 'react-i18next';
import './LoadingSpinner.css';

const LoadingSpinner = ({ message }) => {
  const { t } = useTranslation();

  return (
    <div className="loading-spinner" role="status" aria-label={message || t('common.loading')}>
      <div className="spinner" />
      <p className="loading-text">{message || t('common.loading')}</p>
    </div>
  );
};

export default LoadingSpinner;
