package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostSearchCondition;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

import static com.example.oneteamproject.domain.post.entity.QPost.post;

@Slf4j
@Repository
@RequiredArgsConstructor
public class PostRepositoryCustomImpl implements PostRepositoryCustom{
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<PostMainDto> searchPosts(PostSearchCondition condition, Pageable pageable) {
        //trace > debug > info > warn > error
        log.debug("### condition: {}", condition);
        log.debug("### pageable: {}", pageable);

        OrderSpecifier<?> orderSpecifier = post.createdAt.desc();

        if ("rating".equals(condition.getSort())) {
            orderSpecifier = post.rating.desc();
        }

        List<PostMainDto> content = queryFactory
                .select(Projections.fields(PostMainDto.class,
                        post.id,
                        post.title,
                        post.user.nickName,
                        post.rating,
                        post.createdAt
                ))
                .from(post)
                .where(createSearchCondition(condition)) // 동적 WHERE 절
                .orderBy(orderSpecifier)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(post.count())
                .from(post)
                .where(createSearchCondition(condition))
                .fetchOne();

        return new PageImpl<>(content, pageable, total != null ? total : 0);
    }

    private BooleanBuilder createSearchCondition(PostSearchCondition condition) {
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(post.deletedAt.isNull());

        //게시판 선택 필터
        if (condition.getBoardId() != null) {
            builder.and(post.board.id.eq(condition.getBoardId()));
        }
        //키워드 검색
        if (StringUtils.hasText(condition.getKeyword())) {
            switch (condition.getSearchType()) {
                case "title":
                    builder.and(post.title.containsIgnoreCase(condition.getKeyword()));
                    break;
                case "nickName":
                    builder.and(post.user.nickName.containsIgnoreCase(condition.getKeyword()));
                    break;
                default:
                    // searchType이 없으면 전체 검색 또는 닉네임으로 검색
                    builder.and(post.user.nickName.containsIgnoreCase(condition.getKeyword()));
            }
        }
        if ("rating".equals(condition.getSearchType()) && StringUtils.hasText(condition.getRating())) {
            builder.and(post.rating.eq(Integer.parseInt(condition.getRating())));
        }
        // 이거 코치님이 적어주신 코드
        //BooleanBuilder builder = new BooleanBuilder();
        //
        //        if (StringUtils.hasText(condition.getKeyword())) {
        //            builder.and(
        //                    post.user.nickName.containsIgnoreCase(condition.getKeyword())
        //                    //.or(post.email.containsIgnoreCase(condition.getKeyword()))
        //            );
        //        }
/*
        if (condition.getRole() != null) {
            builder.and(user.role.eq(condition.getRole()));
        }

        LocalDate startDate = condition.getStartDate();
        LocalDate endDate = condition.getEndDate();
        if (startDate != null && endDate != null) {
            builder.and(user.createdAt.between(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay()));
        }
*/
        return builder;
    }
}
