package com.tableorder.store.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.store.dto.StoreDto;
import com.tableorder.store.entity.Store;
import com.tableorder.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 매장 관련 비즈니스 로직을 처리하는 서비스.
 *
 * <p>매장 조회 및 존재 여부 검증 기능을 제공한다.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;

    /**
     * 매장 ID로 활성 매장 정보를 조회한다.
     *
     * @param storeId 매장 ID
     * @return 매장 정보 DTO
     * @throws BusinessException 매장을 찾을 수 없는 경우 (STORE_NOT_FOUND)
     */
    public StoreDto getStoreById(Long storeId) {
        Store store = storeRepository.findByIdAndIsActiveTrue(storeId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
        return StoreDto.from(store);
    }

    /**
     * 매장 코드로 활성 매장 엔티티를 조회한다.
     *
     * <p>주로 인증 서비스에서 로그인 시 매장 검증에 사용된다.</p>
     *
     * @param storeCode 매장 고유 코드
     * @return 매장 엔티티
     * @throws BusinessException 매장을 찾을 수 없는 경우 (STORE_NOT_FOUND)
     */
    public Store getStoreByCode(String storeCode) {
        return storeRepository.findByStoreCodeAndIsActiveTrue(storeCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));
    }

    /**
     * 매장 ID의 존재 여부를 검증한다.
     *
     * @param storeId 매장 ID
     * @throws BusinessException 매장이 존재하지 않는 경우 (STORE_NOT_FOUND)
     */
    public void validateStoreExists(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException(ErrorCode.STORE_NOT_FOUND);
        }
    }
}
