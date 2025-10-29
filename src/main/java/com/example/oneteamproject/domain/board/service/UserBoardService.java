package com.example.oneteamproject.domain.board.service;

import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.dto.BoardSummaryDTO;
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

    /** 활성 게시판 목록 */
    public PagePayload<BoardSummaryDTO> listActiveBoards(Pageable pageable) {
        Page<Board> page = boardRepository.findByDeletedAtIsNull(pageable);
        return PagePayload.from(page.map(boardMapper::toSummaryDto));
    }

    /** 활성 게시판 단건 */
    public BoardResponseDTO getActiveBoard(Long id) {
        Board b = boardRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않거나 비활성화된 게시판입니다."));
        return boardMapper.toDto(b);
    }

    // BoardService (유저용 서비스)에 전용 메서드 추가
    @Transactional(readOnly = true)
    public List<BoardSummaryDTO> listAllActiveBoards() {
        return boardRepository.findByDeletedAtIsNullOrderByBoardNameAsc()
                .stream()
                .map(boardMapper::toSummaryDto)
                .toList();
    }

    /** 해당 게시판의 게시글 목록 조회는 Post 쪽 레포 기준으로 별도 구현해 붙여라
     *  public PagePayload<PostListItemDTO> listBoardPosts(Long boardId, String keyword, Pageable pageable) { ... }
     */
}