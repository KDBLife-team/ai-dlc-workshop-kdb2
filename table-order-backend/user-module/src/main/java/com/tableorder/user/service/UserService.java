package com.tableorder.user.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.common.exception.ErrorCode;
import com.tableorder.user.dto.CreateManagerRequest;
import com.tableorder.user.dto.UserDto;
import com.tableorder.user.entity.User;
import com.tableorder.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 사용자(매니저) 관리 비즈니스 로직을 처리하는 서비스.
 *
 * <p>점주(OWNER)가 매니저(MANAGER)를 생성, 조회, 수정, 삭제(논리 삭제)하는 기능을 제공한다.
 * 점주 계정 자체는 수정/삭제할 수 없다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 특정 매장의 활성 매니저 목록을 조회한다.
     *
     * @param storeId 매장 ID
     * @return 매니저 목록 (MANAGER 역할만)
     */
    public List<UserDto> getManagersByStore(Long storeId) {
        return userRepository.findByStoreIdAndRoleAndIsActiveTrue(storeId, User.UserRole.MANAGER)
                .stream()
                .map(UserDto::from)
                .toList();
    }

    /**
     * 새로운 매니저를 생성한다.
     *
     * <p>사용자명은 소문자로 변환되어 저장되며, 비밀번호는 BCrypt로 해싱된다.</p>
     *
     * @param storeId 매장 ID
     * @param request 매니저 생성 요청 (username, password)
     * @return 생성된 매니저 정보
     * @throws BusinessException 사용자명이 이미 존재하는 경우 (DUPLICATE_USERNAME)
     */
    @Transactional
    public UserDto createManager(Long storeId, CreateManagerRequest request) {
        // 동일 매장 내 사용자명 중복 확인
        if (userRepository.existsByStoreIdAndUsername(storeId, request.getUsername())) {
            throw new BusinessException(ErrorCode.DUPLICATE_USERNAME);
        }

        User manager = User.builder()
                .storeId(storeId)
                .username(request.getUsername().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.UserRole.MANAGER)
                .isActive(true)
                .build();

        User saved = userRepository.save(manager);
        log.info("Manager created: storeId={}, username={}", storeId, saved.getUsername());
        return UserDto.from(saved);
    }

    /**
     * 매니저 정보를 수정한다.
     *
     * <p>사용자명 변경 시 중복 확인을 수행하며,
     * 비밀번호가 제공된 경우에만 비밀번호를 변경한다.</p>
     *
     * @param storeId   매장 ID
     * @param managerId 수정할 매니저 ID
     * @param request   수정 요청 (username, password)
     * @return 수정된 매니저 정보
     * @throws BusinessException 매니저 미존재, 권한 부족, 사용자명 중복 시
     */
    @Transactional
    public UserDto updateManager(Long storeId, Long managerId, CreateManagerRequest request) {
        User manager = findManagerById(managerId, storeId);

        // 사용자명 변경 시 중복 확인
        if (!manager.getUsername().equals(request.getUsername().toLowerCase())
                && userRepository.existsByStoreIdAndUsername(storeId, request.getUsername())) {
            throw new BusinessException(ErrorCode.DUPLICATE_USERNAME);
        }

        manager.setUsername(request.getUsername().toLowerCase());
        // 비밀번호가 제공된 경우에만 변경
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            manager.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        log.info("Manager updated: storeId={}, managerId={}", storeId, managerId);
        return UserDto.from(manager);
    }

    /**
     * 매니저를 논리 삭제(비활성화)한다.
     *
     * <p>실제 DB에서 삭제하지 않고 {@code isActive}를 false로 변경한다.</p>
     *
     * @param storeId   매장 ID
     * @param managerId 삭제할 매니저 ID
     * @throws BusinessException 매니저 미존재, 권한 부족 시
     */
    @Transactional
    public void deleteManager(Long storeId, Long managerId) {
        User manager = findManagerById(managerId, storeId);
        manager.setIsActive(false);
        log.info("Manager deactivated: storeId={}, managerId={}", storeId, managerId);
    }

    /**
     * 매니저 ID와 매장 ID로 매니저를 조회하고 권한을 검증한다.
     *
     * <p>검증 항목:</p>
     * <ul>
     *   <li>사용자 존재 및 활성 상태</li>
     *   <li>요청한 매장에 소속된 사용자인지</li>
     *   <li>점주(OWNER) 계정이 아닌지 (점주는 수정/삭제 불가)</li>
     * </ul>
     *
     * @param managerId 매니저 ID
     * @param storeId   매장 ID
     * @return 검증된 매니저 엔티티
     * @throws BusinessException 검증 실패 시
     */
    private User findManagerById(Long managerId, Long storeId) {
        User user = userRepository.findByIdAndIsActiveTrue(managerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.getStoreId().equals(storeId)) {
            throw new BusinessException(ErrorCode.STORE_ACCESS_DENIED);
        }

        if (user.isOwner()) {
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_OWNER);
        }

        return user;
    }
}
