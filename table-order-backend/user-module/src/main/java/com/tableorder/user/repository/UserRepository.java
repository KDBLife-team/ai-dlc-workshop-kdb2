package com.tableorder.user.repository;

import com.tableorder.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByStoreIdAndUsernameAndIsActiveTrue(Long storeId, String username);

    List<User> findByStoreIdAndRoleAndIsActiveTrue(Long storeId, User.UserRole role);

    boolean existsByStoreIdAndUsername(Long storeId, String username);

    Optional<User> findByIdAndIsActiveTrue(Long id);
}
