package com.example.oneteamproject.domain.board.service;

import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.board.mapper.BoardMapper;
import com.example.oneteamproject.domain.board.repository.BoardRepository;
import com.example.oneteamproject.global.common.PagePayload;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserBoardService {

    private final BoardRepository boardRepository;
    private final BoardMapper boardMapper;

    /**
     * 활성 게시판 목록
     */
    public PagePayload<BoardResponseDTO> listActiveBoards(Pageable pageable) {
        Page<Board> page = boardRepository.findByDeletedAtIsNull(pageable);
        return PagePayload.from(page.map(boardMapper::toDto));
    }

    // 게시판 검색 - 활성 게시판만
    public PagePayload<BoardResponseDTO> searchBoards(String keyword, Pageable pageable) {
        Page<Board> page = boardRepository
                .findByBoardNameContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
        return PagePayload.from(page.map(boardMapper::toDto));
    }

    /** 해당 게시판의 게시글 목록 조회는 Post 쪽 레포 기준으로 별도 구현해 붙여라
     *  public PagePayload<PostListItemDTO> listBoardPosts(Long boardId, String keyword, Pageable pageable) { ... }
     */
}
