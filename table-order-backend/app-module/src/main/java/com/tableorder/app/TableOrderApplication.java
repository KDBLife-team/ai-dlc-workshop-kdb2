package com.tableorder.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 테이블 오더 서비스의 메인 애플리케이션 클래스.
 *
 * <p>모든 하위 모듈(auth, store, user, i18n, common)을 조립하여
 * 하나의 Spring Boot 애플리케이션으로 기동하는 부트스트랩 역할을 한다.</p>
 *
 * <ul>
 *   <li>{@code scanBasePackages} - com.tableorder 하위 전체 컴포넌트 스캔</li>
 *   <li>{@code EntityScan} - 모든 모듈의 JPA 엔티티 탐색</li>
 *   <li>{@code EnableJpaRepositories} - 모든 모듈의 JPA 리포지토리 활성화</li>
 *   <li>{@code EnableJpaAuditing} - 생성일/수정일 자동 감사(Auditing) 활성화</li>
 * </ul>
 */
@SpringBootApplication(scanBasePackages = "com.tableorder")
@EntityScan(basePackages = "com.tableorder")
@EnableJpaRepositories(basePackages = "com.tableorder")
@EnableJpaAuditing
public class TableOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(TableOrderApplication.class, args);
    }
}
