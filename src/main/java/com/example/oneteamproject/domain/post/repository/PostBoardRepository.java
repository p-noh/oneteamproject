package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.board.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostBoardRepository extends JpaRepository<Board, Long> {
    Optional<Board> findByBoardName(String boardName);
}
