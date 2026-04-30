/**
 * 매니저 계정 관리 페이지.
 *
 * US-A14: 매니저 계정 생성
 * US-A15: 매니저 계정 관리 (수정/삭제)
 *
 * - 매니저 목록 조회
 * - 매니저 추가 (모달 폼)
 * - 매니저 수정 (모달 폼)
 * - 매니저 삭제 (확인 다이얼로그)
 * - 점주(OWNER)만 접근 가능
 */
import React, { useState, useEffect, useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../contexts/AuthContext';
import apiClient from '../../services/ApiService';
import LoadingSpinner from '../../components/shared/LoadingSpinner';
import ErrorMessage from '../../components/shared/ErrorMessage';
import ConfirmDialog from '../../components/shared/ConfirmDialog';
import ManagerFormModal from './ManagerFormModal';
import './ManagerAccountPage.css';

const ManagerAccountPage = () => {
  const { t } = useTranslation();
  const { user } = useAuth();

  const [managers, setManagers] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  // 모달 상태
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingManager, setEditingManager] = useState(null);

  // 삭제 다이얼로그 상태
  const [deleteTarget, setDeleteTarget] = useState(null);

  /** 매니저 목록을 서버에서 조회한다. */
  const fetchManagers = useCallback(async () => {
    setIsLoading(true);
    setError('');
    try {
      const response = await apiClient.get(
        `/stores/${user.storeId}/managers`
      );
      setManagers(response.data.data || []);
    } catch (err) {
      setError(t('common.error'));
    } finally {
      setIsLoading(false);
    }
  }, [user.storeId, t]);

  useEffect(() => {
    fetchManagers();
  }, [fetchManagers]);

  /** 매니저 추가 모달 열기 */
  const handleAdd = () => {
    setEditingManager(null);
    setIsFormOpen(true);
  };

  /** 매니저 수정 모달 열기 */
  const handleEdit = (manager) => {
    setEditingManager(manager);
    setIsFormOpen(true);
  };

  /** 매니저 삭제 확인 다이얼로그 열기 */
  const handleDeleteClick = (manager) => {
    setDeleteTarget(manager);
  };

  /** 매니저 삭제 실행 */
  const handleDeleteConfirm = async () => {
    if (!deleteTarget) return;
    try {
      await apiClient.delete(
        `/stores/${user.storeId}/managers/${deleteTarget.id}`
      );
      setDeleteTarget(null);
      fetchManagers();
    } catch (err) {
      setError(t('common.error'));
      setDeleteTarget(null);
    }
  };

  /** 폼 저장 완료 콜백 */
  const handleFormSave = () => {
    setIsFormOpen(false);
    setEditingManager(null);
    fetchManagers();
  };

  /** 날짜 포맷 */
  const formatDate = (dateStr) => {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    });
  };

  return (
    <div className="manager-page">
      <div className="manager-header">
        <h2 className="manager-title">{t('manager.title')}</h2>
        <button className="manager-add-btn" onClick={handleAdd}>
          + {t('manager.addManager')}
        </button>
      </div>

      {error && <ErrorMessage message={error} onRetry={fetchManagers} />}

      {isLoading ? (
        <LoadingSpinner />
      ) : managers.length === 0 ? (
        <div className="manager-empty">
          <p>{t('manager.noManagers')}</p>
        </div>
      ) : (
        <div className="manager-table-wrapper">
          <table className="manager-table">
            <thead>
              <tr>
                <th>{t('manager.username')}</th>
                <th>{t('manager.role')}</th>
                <th>{t('manager.createdAt')}</th>
                <th style={{ width: '140px' }}></th>
              </tr>
            </thead>
            <tbody>
              {managers.map((manager) => (
                <tr key={manager.id}>
                  <td className="manager-username">{manager.username}</td>
                  <td>
                    <span className="role-badge">MANAGER</span>
                  </td>
                  <td className="manager-date">
                    {formatDate(manager.createdAt)}
                  </td>
                  <td className="manager-actions">
                    <button
                      className="action-btn edit-btn"
                      onClick={() => handleEdit(manager)}
                    >
                      {t('common.edit')}
                    </button>
                    <button
                      className="action-btn delete-btn"
                      onClick={() => handleDeleteClick(manager)}
                    >
                      {t('common.delete')}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* 매니저 추가/수정 모달 */}
      {isFormOpen && (
        <ManagerFormModal
          manager={editingManager}
          storeId={user.storeId}
          onSave={handleFormSave}
          onClose={() => {
            setIsFormOpen(false);
            setEditingManager(null);
          }}
        />
      )}

      {/* 삭제 확인 다이얼로그 */}
      <ConfirmDialog
        isOpen={!!deleteTarget}
        title={t('manager.deleteManager')}
        message={t('manager.confirmDelete')}
        onConfirm={handleDeleteConfirm}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
};

export default ManagerAccountPage;
