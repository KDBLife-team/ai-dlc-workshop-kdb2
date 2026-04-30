/**
 * 대시보드 플레이스홀더 페이지.
 * 유닛4(주문 기능)에서 실제 대시보드로 교체될 예정.
 */
import React from 'react';
import { useAuth } from '../../contexts/AuthContext';

const DashboardPlaceholder = () => {
  const { user } = useAuth();

  return (
    <div style={{ textAlign: 'center', padding: '80px 24px' }}>
      <h2 style={{ fontSize: '24px', marginBottom: '16px', color: '#333' }}>
        대시보드
      </h2>
      <p style={{ fontSize: '16px', color: '#666', marginBottom: '8px' }}>
        {user?.storeName}에 오신 것을 환영합니다.
      </p>
      <p style={{ fontSize: '14px', color: '#999' }}>
        실시간 주문 모니터링 기능은 추후 업데이트 예정입니다.
      </p>
    </div>
  );
};

export default DashboardPlaceholder;
