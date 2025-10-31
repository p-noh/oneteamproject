package com.example.oneteamproject.domain.board.repository;

import com.example.oneteamproject.domain.board.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    // 중복 검사용 (활성 게시판)
    boolean existsByBoardNameAndDeletedAtIsNull(String boardName);

    // 중복 검사용 (자기 자신 제외)
    boolean existsByBoardNameAndIdNotAndDeletedAtIsNull(String boardName, Long id);

    // 활성 게시판 목록
    Page<Board> findByDeletedAtIsNull(Pageable pageable);
    List<Board> findByDeletedAtIsNull();

    // 삭제된 게시판 목록
    Page<Board> findByDeletedAtIsNotNull(Pageable pageable);

    // 단건 조회용
    Optional<Board> findByIdAndDeletedAtIsNull(Long id);

    // 게시판명 검색
    Page<Board> findByBoardNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Board> findByBoardNameContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);

    Page<Board> findByBoardNameContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    List<Board> findByDeletedAtIsNullOrderByCreatedAtDesc();

}
