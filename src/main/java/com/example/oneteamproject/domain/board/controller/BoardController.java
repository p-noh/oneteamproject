package com.example.oneteamproject.domain.board.controller;

import com.example.oneteamproject.domain.board.dto.BoardRequestDTO;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.domain.board.service.BoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/boards")
public class BoardController {
    private final BoardService boardService;

    // 게시판 생성
    @PostMapping
    public ResponseEntity<BoardResponseDTO> createBoard(@RequestBody BoardRequestDTO boardRequestDTO) {
        BoardResponseDTO boardResponseDTO = boardService.createBoard(boardRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(boardResponseDTO);
    }

    // 게시판 조회(전체)
    @GetMapping
    public ResponseEntity<List<BoardResponseDTO>> getAllBoards() {
        List<BoardResponseDTO> boards = boardService.getAllBoards();
        return ResponseEntity.ok(boardService.getAllBoards());
    }

    // 게시판 조회(단건)
    @GetMapping("/{id}")
    public ResponseEntity<BoardResponseDTO> getBoard(@PathVariable Long id) {
        BoardResponseDTO boardResponseDTO = boardService.getBoard(id);
        return ResponseEntity.ok(boardService.getBoard(id));
    }

    // 게시판 수정
    @PatchMapping("/{id}")
    public ResponseEntity<BoardResponseDTO> updateBoard(@PathVariable Long id, @RequestBody BoardRequestDTO boardDTO) {
        BoardResponseDTO boardResponseDTO = boardService.updateBoard(id, boardDTO);
        return ResponseEntity.status(HttpStatus.OK).body(boardResponseDTO);
    }

    // 게시판 삭제(soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<BoardResponseDTO> deleteBoard(@PathVariable Long id) {
        BoardResponseDTO boardResponseDTO = boardService.deleteBoard(id);
        return ResponseEntity.status(HttpStatus.OK).body(boardResponseDTO);
    }
}
