package com.example.oneteamproject.domain.board.repository;

import com.example.oneteamproject.domain.board.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {
    //이름 중복 방지용
    boolean existsByBoardName(String boardName);
}