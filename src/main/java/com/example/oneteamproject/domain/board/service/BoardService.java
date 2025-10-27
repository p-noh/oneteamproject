package com.example.oneteamproject.domain.board.service;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.board.mapper.BoardMapper;
import com.example.oneteamproject.domain.board.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor  // 의존성 주입을 위한 final 필드 생성자 자동 생성
public class BoardService {
    private final BoardRepository boardRepository;
    private final BoardMapper boardMapper;

    // CREATE
    @Transactional
    public BoardResponseDTO createBoard(BoardRequestDTO boardRequestDTO) {
        if(boardRepository.existsByBoardName(boardRequestDTO.getBoardName())) {
            throw new IllegalStateException("이미 존재하는 게시판 이름입니다.");
        }
        Board board = boardMapper.toEntity(boardRequestDTO);
        Board saved = boardRepository.save(board);
        return boardMapper.toDto(saved);
    }

    // READ(단건)
    public BoardResponseDTO getBoard(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시판이 존재하지 않습니다."));
        return boardMapper.toDto(board);
    }

    // READ(전체)
    public List<BoardResponseDTO> getAllBoards() {
        return boardRepository.findAll().stream()
                .map(boardMapper::toDto)
                .toList();
    }

    // UPDATE
    @Transactional
    public BoardResponseDTO updateBoard(Long id, BoardRequestDTO boardRequestDTO) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시판이 존재하지 않습니다."));
        if(boardRepository.existsByBoardNameAndIdNot(boardRequestDTO.getBoardName(), id)){
            throw new IllegalStateException("이미 존재하는 게시판 이름입니다.");
        }
        board.update(boardRequestDTO.getBoardName());
        return boardMapper.toDto(board);
    }

    // DELETE
    @Transactional
    public BoardResponseDTO deleteBoard(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 게시판이 존재하지 않습니다."));
        //board.deleteCascade();
        board.delete();
        return boardMapper.toDto(board);
    }
}
