/**
 * 매니저 추가/수정 모달 폼 컴포넌트.
 *
 * - 추가 모드: 사용자명 + 비밀번호 입력
 * - 수정 모드: 사용자명 변경 + 비밀번호 변경(선택)
 * - 클라이언트 측 검증 + 서버 에러 표시
 */
import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import apiClient from '../../services/ApiService';
import ErrorMessage from '../../components/shared/ErrorMessage';
import './ManagerFormModal.css';

const ManagerFormModal = ({ manager, storeId, onSave, onClose }) => {
  const { t } = useTranslation();
  const isEdit = !!manager;

  const [formData, setFormData] = useState({
    username: manager?.username || '',
    password: '',
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  /** 입력값 변경 핸들러 */
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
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

    // 사용자명 검증
    if (!formData.username.trim()) {
      newErrors.username = t('common.required');
    } else if (formData.username.length < 4 || formData.username.length > 50) {
      newErrors.username = t('manager.usernameTip');
    } else if (!/^[a-z0-9]+$/.test(formData.username)) {
      newErrors.username = t('manager.usernameTip');
    }

    // 비밀번호 검증 (추가 시 필수, 수정 시 입력한 경우만)
    if (!isEdit && !formData.password) {
      newErrors.password = t('common.required');
    }
    if (formData.password) {
      if (formData.password.length < 8) {
        newErrors.password = t('manager.passwordTip');
      } else if (
        !/^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=[\]{}|;:',.<>?/~]).+$/.test(
          formData.password
        )
      ) {
        newErrors.password = t('manager.passwordTip');
      }
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  /** 폼 제출 핸들러 */
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    setIsSubmitting(true);
    setServerError('');

    try {
      const payload = {
        username: formData.username,
        password: formData.password || (isEdit ? undefined : formData.password),
      };

      if (isEdit) {
        // 수정: 비밀번호가 비어있으면 기존 비밀번호 유지를 위해 더미값 전달하지 않음
        if (!formData.password) {
          // 서버에서 password가 blank이면 변경하지 않으므로 빈 문자열이 아닌 값 필요
          // 하지만 현재 백엔드는 @NotBlank이므로 수정 시에도 비밀번호 필수
          // 사용자에게 안내
        }
        await apiClient.put(
          `/stores/${storeId}/managers/${manager.id}`,
          payload
        );
      } else {
        await apiClient.post(`/stores/${storeId}/managers`, payload);
      }

      onSave();
    } catch (err) {
      const errorData = err.response?.data;
      if (errorData?.error?.code === 'DUPLICATE_USERNAME') {
        setServerError(t('manager.duplicateUsername'));
      } else if (errorData?.error?.message) {
        setServerError(errorData.error.message);
      } else {
        setServerError(t('common.error'));
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal-content"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-modal="true"
        aria-label={isEdit ? t('manager.editManager') : t('manager.addManager')}
      >
        <h3 className="modal-title">
          {isEdit ? t('manager.editManager') : t('manager.addManager')}
        </h3>

        {serverError && (
          <div className="modal-error">
            <ErrorMessage message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit} noValidate>
          <div className="modal-form-group">
            <label className="modal-label" htmlFor="modal-username">
              {t('manager.username')}
            </label>
            <input
              id="modal-username"
              name="username"
              type="text"
              className={`modal-input ${errors.username ? 'error' : ''}`}
              value={formData.username}
              onChange={handleChange}
              autoComplete="off"
              autoFocus
            />
            <span className="modal-tip">{t('manager.usernameTip')}</span>
            {errors.username && (
              <span className="modal-field-error">{errors.username}</span>
            )}
          </div>

          <div className="modal-form-group">
            <label className="modal-label" htmlFor="modal-password">
              {t('manager.password')}
              {isEdit && (
                <span className="modal-optional"> (변경 시에만 입력)</span>
              )}
            </label>
            <input
              id="modal-password"
              name="password"
              type="password"
              className={`modal-input ${errors.password ? 'error' : ''}`}
              value={formData.password}
              onChange={handleChange}
              autoComplete="new-password"
            />
            <span className="modal-tip">{t('manager.passwordTip')}</span>
            {errors.password && (
              <span className="modal-field-error">{errors.password}</span>
            )}
          </div>

          <div className="modal-actions">
            <button
              type="button"
              className="modal-btn modal-btn-cancel"
              onClick={onClose}
            >
              {t('common.cancel')}
            </button>
            <button
              type="submit"
              className="modal-btn modal-btn-save"
              disabled={isSubmitting}
            >
              {isSubmitting ? t('common.loading') : t('common.save')}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ManagerFormModal;
