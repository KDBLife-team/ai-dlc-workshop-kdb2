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

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserDto> getManagersByStore(Long storeId) {
        return userRepository.findByStoreIdAndRoleAndIsActiveTrue(storeId, User.UserRole.MANAGER)
                .stream()
                .map(UserDto::from)
                .toList();
    }

    @Transactional
    public UserDto createManager(Long storeId, CreateManagerRequest request) {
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

    @Transactional
    public UserDto updateManager(Long storeId, Long managerId, CreateManagerRequest request) {
        User manager = findManagerById(managerId, storeId);

        if (!manager.getUsername().equals(request.getUsername().toLowerCase())
                && userRepository.existsByStoreIdAndUsername(storeId, request.getUsername())) {
            throw new BusinessException(ErrorCode.DUPLICATE_USERNAME);
        }

        manager.setUsername(request.getUsername().toLowerCase());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            manager.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        log.info("Manager updated: storeId={}, managerId={}", storeId, managerId);
        return UserDto.from(manager);
    }

    @Transactional
    public void deleteManager(Long storeId, Long managerId) {
        User manager = findManagerById(managerId, storeId);
        manager.setIsActive(false);
        log.info("Manager deactivated: storeId={}, managerId={}", storeId, managerId);
    }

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
