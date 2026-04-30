package com.tableorder.i18n.repository;

import com.tableorder.i18n.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    List<Language> findByIsActiveTrue();

    Optional<Language> findByCodeAndIsActiveTrue(String code);

    Optional<Language> findByIsDefaultTrue();
}
