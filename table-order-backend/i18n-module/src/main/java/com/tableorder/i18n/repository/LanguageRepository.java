package com.tableorder.i18n.repository;

import com.tableorder.i18n.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 언어 데이터 접근 리포지토리.
 *
 * <p>활성 언어 목록 조회, 언어 코드별 조회, 기본 언어 조회 기능을 제공한다.</p>
 */
@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    /**
     * 활성화된 모든 언어를 조회한다.
     *
     * @return 활성 언어 목록
     */
    List<Language> findByIsActiveTrue();

    /**
     * 언어 코드로 활성 언어를 조회한다.
     *
     * @param code 언어 코드 (예: "ko", "en")
     * @return 해당 언어 (없으면 Optional.empty)
     */
    Optional<Language> findByCodeAndIsActiveTrue(String code);

    /**
     * 기본 언어를 조회한다.
     *
     * @return 기본 언어 (없으면 Optional.empty)
     */
    Optional<Language> findByIsDefaultTrue();
}
