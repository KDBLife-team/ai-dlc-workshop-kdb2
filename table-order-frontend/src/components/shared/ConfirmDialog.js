/**
 * 확인/취소 다이얼로그 컴포넌트.
 * 삭제 등 위험한 작업 전 사용자 확인을 받을 때 사용한다.
 */
import React from 'react';
import { useTranslation } from 'react-i18next';
import './ConfirmDialog.css';

const ConfirmDialog = ({ isOpen, title, message, onConfirm, onCancel }) => {
  const { t } = useTranslation();

  if (!isOpen) return null;

  return (
    <div className="dialog-overlay" onClick={onCancel} role="dialog" aria-modal="true" aria-label={title}>
      <div className="dialog-content" onClick={(e) => e.stopPropagation()}>
        {title && <h3 className="dialog-title">{title}</h3>}
        <p className="dialog-message">{message}</p>
        <div className="dialog-actions">
          <button className="dialog-btn dialog-btn-cancel" onClick={onCancel}>
            {t('common.cancel')}
          </button>
          <button className="dialog-btn dialog-btn-confirm" onClick={onConfirm}>
            {t('common.confirm')}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ConfirmDialog;
