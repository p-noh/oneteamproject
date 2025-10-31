package com.example.oneteamproject.domain.board.service;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.board.mapper.BoardMapper;
import com.example.oneteamproject.domain.board.repository.BoardRepository;
<<<<<<< src/main/java/com/example/oneteamproject/domain/board/service/AdminBoardService.java
import com.example.oneteamproject.global.common.PagePayload;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
>>>>>>> src/main/java/com/example/oneteamproject/domain/board/service/AdminBoardService.java
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminBoardService {

    private final BoardRepository boardRepository;
    private final BoardMapper boardMapper;

    // 삭제 포함 전체 목록
    @Transactional(readOnly = true)
    public Page<BoardResponseDTO> getBoards(Pageable pageable) {
        Page<Board> page = boardRepository.findAll(pageable);
        return page.map(boardMapper::toDto);
    }

    /** 목록 조회 (삭제/활성 따로) */
    @Transactional(readOnly = true)
    public Page<BoardResponseDTO> findBoards(boolean onlyDeleted, Pageable pageable) {
        Page<Board> page = onlyDeleted
                ? boardRepository.findByDeletedAtIsNotNull(pageable)
                : boardRepository.findByDeletedAtIsNull(pageable);
        return page.map(boardMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<BoardResponseDTO> getBoardsForSelect() {
        return boardRepository.findByDeletedAtIsNull()
                .stream()
                .map(boardMapper::toDto)
                .toList();
    }

    /** 단건 조회 (삭제 포함) */
    @Transactional(readOnly = true)
    public BoardResponseDTO findBoardById(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시판을 찾을 수 없습니다."));
        return boardMapper.toDto(board);
    }

    /** 생성 */
    @Transactional
    public BoardResponseDTO createBoard(BoardRequestDTO dto) {
        if (boardRepository.existsByBoardNameAndDeletedAtIsNull(dto.getBoardName())) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 게시판 이름입니다.");
        }
        Board board = boardMapper.toEntity(dto);
        Board saved = boardRepository.save(board);
        return boardMapper.toDto(saved);
    }

    /** 수정 */
    @Transactional
    public BoardResponseDTO updateBoard(Long id, BoardRequestDTO dto) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "삭제되었거나 존재하지 않는 게시판입니다."));
        if (boardRepository.existsByBoardNameAndIdNotAndDeletedAtIsNull(dto.getBoardName(), id)) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 게시판 이름입니다.");
        }
        board.update(dto.getBoardName());
        return boardMapper.toDto(board);
    }

    /**  delete */
    @Transactional
    public void deleteBoard(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "삭제되었거나 존재하지 않는 게시판입니다."));
        if (board.getDeletedAt() == null) {
            board.delete();
        }
    }

    public Page<BoardResponseDTO> searchBoards(String keyword, Boolean onlyDeleted, Pageable pageable) {
        Page<Board> page;

        if (onlyDeleted == null) {
            // 전체 검색 (삭제 포함)
            page = boardRepository.findByBoardNameContainingIgnoreCase(keyword, pageable);
        } else if (onlyDeleted) {
            // 삭제된 게시판만
            page = boardRepository.findByBoardNameContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
        } else {
            // 활성 게시판만
            page = boardRepository.findByBoardNameContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
        }

        return page.map(boardMapper::toDto);
    }

}

