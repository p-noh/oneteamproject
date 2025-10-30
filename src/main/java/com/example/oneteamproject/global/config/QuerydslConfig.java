package com.example.oneteamproject.global.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * [학습용 설명]
 * @Configuration: 이 클래스가 Spring의 설정 파일임을 나타냅니다.
 * Spring은 애플리케이션 시작 시 이 클래스를 읽어 여기에 정의된 Bean들을 컨테이너에 등록합니다.
 *
 * @PersistenceContext: JPA의 EntityManager를 주입받기 위한 어노테이션입니다.
 * EntityManager는 영속성 컨텍스트를 관리하며, 모든 JPA 작업의 핵심입니다.
 *
 * @Bean: 이 메서드가 반환하는 객체(JPAQueryFactory)를 Spring의 Bean으로 등록하도록 지시합니다.
 * 이렇게 등록된 Bean은 다른 컴포넌트(@Component, @Service, @Repository 등)에서 의존성 주입(@Autowired, 생성자 주입 등)을 통해 사용할 수 있게 됩니다.
 */

/**
 * QueryDSL 사용에 필요한 JPAQueryFactory를 Bean으로 등록하는 설정 클래스
 */
@Configuration
public class QuerydslConfig {

    @PersistenceContext
    private EntityManager entityManager;

    @Bean
    public JPAQueryFactory jpaQueryFactory() {
        return new JPAQueryFactory(entityManager);
    }
}
